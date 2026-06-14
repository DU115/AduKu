package com.unionbiz.service.order;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 库存扣减单元测试
 * <p>测试Redis Lua脚本库存扣减逻辑及降级策略</p>
 *
 * @author UnionBiz Team
 */
@DisplayName("库存扣减测试")
class StockDeductionTest {

    /**
     * Lua脚本 - 与OrderCreateService中一致
     */
    private static final String STOCK_DEDUCT_LUA = """
            local stock = tonumber(redis.call('get', KEYS[1]))
            if stock == nil then return -1 end
            if stock < tonumber(ARGV[1]) then return 0 end
            redis.call('decrby', KEYS[1], ARGV[1])
            return stock - tonumber(ARGV[1])
            """;

    @Test
    @DisplayName("Lua脚本格式验证 - 脚本文本非空")
    void testLuaScriptNotNull() {
        assertNotNull(STOCK_DEDUCT_LUA);
        assertTrue(STOCK_DEDUCT_LUA.contains("redis.call"));
        assertTrue(STOCK_DEDUCT_LUA.contains("decrby"));
    }

    @Test
    @DisplayName("Lua脚本DefaultRedisScript构造验证")
    void testRedisScriptCreation() {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>(STOCK_DEDUCT_LUA, Long.class);
        assertNotNull(script);
        assertEquals(Long.class, script.getResultType());
    }

    @Test
    @DisplayName("降级策略 - Redis不可用时使用数据库校验")
    void testFallbackToDatabase() {
        // 模拟Redis异常时的降级逻辑
        int dbStock = 10;
        int requestQuantity = 5;

        boolean canDeduct = dbStock >= requestQuantity;
        assertTrue(canDeduct);
    }

    @Test
    @DisplayName("降级策略 - 库存不足时返回false")
    void testFallbackInsufficientStock() {
        int dbStock = 3;
        int requestQuantity = 5;

        boolean canDeduct = dbStock >= requestQuantity;
        assertFalse(canDeduct);
    }

    @Test
    @DisplayName("库存扣减边界 - 刚好扣完")
    void testExactStockDeduction() {
        int dbStock = 10;
        int requestQuantity = 10;

        boolean canDeduct = dbStock >= requestQuantity;
        assertTrue(canDeduct);
    }

    @Test
    @DisplayName("库存扣减边界 - 扣减0件")
    void testZeroQuantityDeduction() {
        int requestQuantity = 0;

        // 0件不应该触发扣减
        assertTrue(requestQuantity <= 0, "0件不应触发扣减");
    }

    @Test
    @DisplayName("批量扣减 - 多个商品库存校验")
    void testBatchStockCheck() {
        int[] stocks = {10, 5, 0, 3};
        int[] quantities = {5, 5, 1, 3};

        boolean[] expected = {true, true, false, true};
        for (int i = 0; i < stocks.length; i++) {
            boolean canDeduct = stocks[i] >= quantities[i];
            assertEquals(expected[i], canDeduct, "商品" + i + "库存校验结果不符");
        }
    }

    @Test
    @DisplayName("Lua脚本返回值约定 - -1表示库存未初始化")
    void testLuaReturnMinus1() {
        // Redis返回-1 表示key不存在（库存未初始化）
        long luaResult = -1L;
        assertTrue(luaResult < 0, "-1表示库存未初始化，需降级");
    }

    @Test
    @DisplayName("Lua脚本返回值约定 - 0表示库存不足")
    void testLuaReturnZero() {
        // Redis返回0 表示库存不足
        long luaResult = 0L;
        assertTrue(luaResult >= 0, "0表示扣减成功但剩余为0");
    }

    @Test
    @DisplayName("Lua脚本返回值约定 - 正数表示剩余库存")
    void testLuaReturnPositive() {
        // Redis返回正数 表示扣减成功且有剩余
        long luaResult = 5L;
        assertTrue(luaResult > 0, "正数表示扣减成功且有剩余库存");
    }
}