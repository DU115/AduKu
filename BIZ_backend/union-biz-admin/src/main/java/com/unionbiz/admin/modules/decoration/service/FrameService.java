package com.unionbiz.admin.modules.decoration.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.decoration.dto.FrameDTO;
import com.unionbiz.admin.modules.decoration.vo.FrameVO;

import java.util.List;

/**
 * 活动边框管理服务接口
 *
 * @author UnionBiz Team
 */
public interface FrameService {

    /**
     * 分页查询边框列表
     *
     * @param current 当前页
     * @param size    每页大小
     * @param type    活动类型（可选）
     * @param name    名称关键字（可选）
     * @param status  状态（可选）
     * @return 分页结果
     */
    Page<FrameVO> listFrames(long current, long size, String type, String name, Integer status);

    /**
     * 根据ID查询边框详情
     *
     * @param id 边框ID
     * @return 边框详情
     */
    FrameVO getFrameById(Long id);

    /**
     * 根据活动类型查询启用的边框列表
     *
     * @param type 活动类型
     * @return 边框列表
     */
    List<FrameVO> listByType(String type);

    /**
     * 创建边框
     *
     * @param dto 边框信息
     * @return 边框ID
     */
    Long createFrame(FrameDTO dto);

    /**
     * 更新边框
     *
     * @param id  边框ID
     * @param dto 边框信息
     */
    void updateFrame(Long id, FrameDTO dto);

    /**
     * 删除边框
     *
     * @param id 边框ID
     */
    void deleteFrame(Long id);

    /**
     * 更新边框状态
     *
     * @param id     边框ID
     * @param status 状态：0-禁用，1-启用
     */
    void updateStatus(Long id, Integer status);
}