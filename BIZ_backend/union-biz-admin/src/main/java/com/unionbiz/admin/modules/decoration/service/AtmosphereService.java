package com.unionbiz.admin.modules.decoration.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.decoration.dto.AtmosphereDTO;
import com.unionbiz.admin.modules.decoration.vo.AtmosphereVO;

import java.util.List;

/**
 * 活动氛围图管理服务接口
 *
 * @author UnionBiz Team
 */
public interface AtmosphereService {

    /**
     * 分页查询氛围图列表
     *
     * @param current 当前页
     * @param size    每页大小
     * @param type    活动类型（可选）
     * @param name    名称关键字（可选）
     * @param status  状态（可选）
     * @return 分页结果
     */
    Page<AtmosphereVO> listAtmospheres(long current, long size, String type, String name, Integer status);

    /**
     * 根据ID查询氛围图详情
     *
     * @param id 氛围图ID
     * @return 氛围图详情
     */
    AtmosphereVO getAtmosphereById(Long id);

    /**
     * 根据活动类型查询启用的氛围图列表
     *
     * @param type 活动类型
     * @return 氛围图列表
     */
    List<AtmosphereVO> listByType(String type);

    /**
     * 创建氛围图
     *
     * @param dto 氛围图信息
     * @return 氛围图ID
     */
    Long createAtmosphere(AtmosphereDTO dto);

    /**
     * 更新氛围图
     *
     * @param id  氛围图ID
     * @param dto 氛围图信息
     */
    void updateAtmosphere(Long id, AtmosphereDTO dto);

    /**
     * 删除氛围图
     *
     * @param id 氛围图ID
     */
    void deleteAtmosphere(Long id);

    /**
     * 更新氛围图状态
     *
     * @param id     氛围图ID
     * @param status 状态：0-禁用，1-启用
     */
    void updateStatus(Long id, Integer status);
}