package com.unionbiz.admin.modules.maintenance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.maintenance.dto.ConfigCategoryDTO;
import com.unionbiz.admin.modules.maintenance.dto.ConfigGroupDTO;
import com.unionbiz.admin.modules.maintenance.dto.ExpressCompanyDTO;
import com.unionbiz.admin.modules.maintenance.dto.FormConfigDTO;
import com.unionbiz.admin.modules.maintenance.service.MaintenanceService;
import com.unionbiz.admin.modules.maintenance.vo.ConfigCategoryVO;
import com.unionbiz.admin.modules.maintenance.vo.ConfigGroupVO;
import com.unionbiz.admin.modules.maintenance.vo.ExpressCompanyVO;
import com.unionbiz.admin.modules.maintenance.vo.FormConfigVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.common.enums.ResultCodeEnum;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.system.entity.ConfigCategory;
import com.unionbiz.service.system.entity.ConfigGroup;
import com.unionbiz.service.system.entity.ExpressCompany;
import com.unionbiz.service.system.entity.FormConfig;
import com.unionbiz.service.system.mapper.ConfigCategoryMapper;
import com.unionbiz.service.system.mapper.ConfigGroupMapper;
import com.unionbiz.service.system.mapper.ExpressCompanyMapper;
import com.unionbiz.service.system.mapper.FormConfigMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 维护管理模块统一服务实现类
 * <p>包含：物流公司管理、配置分类管理、组合数据管理、表单配置管理</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MaintenanceServiceImpl implements MaintenanceService {

    private final ExpressCompanyMapper expressCompanyMapper;
    private final ConfigCategoryMapper configCategoryMapper;
    private final ConfigGroupMapper configGroupMapper;
    private final FormConfigMapper formConfigMapper;

    // ==================== 物流公司管理 ====================

    @Override
    public R<List<ExpressCompanyVO>> listExpressCompanies(PageParam pageParam, String name, Integer status) {
        LambdaQueryWrapper<ExpressCompany> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), ExpressCompany::getName, name);
        wrapper.eq(status != null, ExpressCompany::getStatus, status);
        wrapper.eq(ExpressCompany::getDelFlag, 0);
        wrapper.orderByAsc(ExpressCompany::getSort);
        wrapper.orderByDesc(ExpressCompany::getCreateTime);

        Page<ExpressCompany> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        Page<ExpressCompany> result = expressCompanyMapper.selectPage(page, wrapper);

        List<ExpressCompanyVO> voList = result.getRecords().stream()
                .map(this::convertExpressCompanyToVO)
                .collect(Collectors.toList());
        return R.ok(voList);
    }

    @Override
    public List<ExpressCompanyVO> listAllEnabledExpressCompanies() {
        List<ExpressCompany> list = expressCompanyMapper.selectList(
                new LambdaQueryWrapper<ExpressCompany>()
                        .eq(ExpressCompany::getStatus, 1)
                        .eq(ExpressCompany::getDelFlag, 0)
                        .orderByAsc(ExpressCompany::getSort));
        return list.stream().map(this::convertExpressCompanyToVO).collect(Collectors.toList());
    }

    @Override
    public ExpressCompanyVO getExpressCompanyById(Long id) {
        ExpressCompany entity = expressCompanyMapper.selectById(id);
        if (entity == null || entity.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "物流公司不存在");
        }
        return convertExpressCompanyToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createExpressCompany(ExpressCompanyDTO dto) {
        ExpressCompany entity = new ExpressCompany();
        entity.setName(dto.getName());
        entity.setCode(dto.getCode());
        entity.setLogo(dto.getLogo());
        entity.setUrl(dto.getUrl());
        entity.setSort(dto.getSort() != null ? dto.getSort() : 0);
        entity.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        expressCompanyMapper.insert(entity);

        log.info("创建物流公司成功，ID: {}, 名称: {}", entity.getId(), entity.getName());
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateExpressCompany(Long id, ExpressCompanyDTO dto) {
        ExpressCompany entity = expressCompanyMapper.selectById(id);
        if (entity == null || entity.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "物流公司不存在");
        }
        entity.setName(dto.getName());
        entity.setCode(dto.getCode());
        entity.setLogo(dto.getLogo());
        entity.setUrl(dto.getUrl());
        entity.setSort(dto.getSort());
        entity.setStatus(dto.getStatus());
        expressCompanyMapper.updateById(entity);
        log.info("更新物流公司成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteExpressCompany(Long id) {
        ExpressCompany entity = expressCompanyMapper.selectById(id);
        if (entity == null || entity.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "物流公司不存在");
        }
        // 使用 deleteById 让 MyBatis-Plus @TableLogic 正确处理逻辑删除
        expressCompanyMapper.deleteById(id);
        log.info("删除物流公司成功，ID: {}", id);
    }

    // ==================== 配置分类管理 ====================

    @Override
    public R<List<ConfigCategoryVO>> listConfigCategories(PageParam pageParam, String name, Integer status) {
        LambdaQueryWrapper<ConfigCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), ConfigCategory::getName, name);
        wrapper.eq(status != null, ConfigCategory::getStatus, status);
        wrapper.eq(ConfigCategory::getDelFlag, 0);
        wrapper.orderByAsc(ConfigCategory::getSort);
        wrapper.orderByDesc(ConfigCategory::getCreateTime);

        Page<ConfigCategory> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        Page<ConfigCategory> result = configCategoryMapper.selectPage(page, wrapper);

        List<ConfigCategoryVO> voList = result.getRecords().stream()
                .map(this::convertConfigCategoryToVO)
                .collect(Collectors.toList());
        return R.ok(voList);
    }

    @Override
    public List<ConfigCategoryVO> listAllConfigCategories() {
        List<ConfigCategory> list = configCategoryMapper.selectList(
                new LambdaQueryWrapper<ConfigCategory>()
                        .eq(ConfigCategory::getStatus, 1)
                        .eq(ConfigCategory::getDelFlag, 0)
                        .orderByAsc(ConfigCategory::getSort));
        return list.stream().map(this::convertConfigCategoryToVO).collect(Collectors.toList());
    }

    @Override
    public ConfigCategoryVO getConfigCategoryById(Long id) {
        ConfigCategory entity = configCategoryMapper.selectById(id);
        if (entity == null || entity.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "配置分类不存在");
        }
        return convertConfigCategoryToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createConfigCategory(ConfigCategoryDTO dto) {
        ConfigCategory entity = new ConfigCategory();
        entity.setName(dto.getName());
        entity.setType(dto.getType());
        entity.setDescription(dto.getDescription());
        entity.setSort(dto.getSort() != null ? dto.getSort() : 0);
        entity.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        configCategoryMapper.insert(entity);

        log.info("创建配置分类成功，ID: {}, 名称: {}", entity.getId(), entity.getName());
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateConfigCategory(Long id, ConfigCategoryDTO dto) {
        ConfigCategory entity = configCategoryMapper.selectById(id);
        if (entity == null || entity.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "配置分类不存在");
        }
        entity.setName(dto.getName());
        entity.setType(dto.getType());
        entity.setDescription(dto.getDescription());
        entity.setSort(dto.getSort());
        entity.setStatus(dto.getStatus());
        configCategoryMapper.updateById(entity);
        log.info("更新配置分类成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteConfigCategory(Long id) {
        ConfigCategory entity = configCategoryMapper.selectById(id);
        if (entity == null || entity.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "配置分类不存在");
        }
        // 检查是否有关联的组合数据
        long groupCount = configGroupMapper.selectCount(
                new LambdaQueryWrapper<ConfigGroup>()
                        .eq(ConfigGroup::getCategoryId, id)
                        .eq(ConfigGroup::getDelFlag, 0));
        if (groupCount > 0) {
            throw new BusinessException(ResultCodeEnum.OPERATION_FAILED, "该配置分类下存在组合数据，无法删除");
        }
        // 使用 deleteById 让 MyBatis-Plus @TableLogic 正确处理逻辑删除
        configCategoryMapper.deleteById(id);
        log.info("删除配置分类成功，ID: {}", id);
    }

    // ==================== 组合数据管理 ====================

    @Override
    public R<List<ConfigGroupVO>> listConfigGroups(PageParam pageParam, Long categoryId, String name, Integer status) {
        LambdaQueryWrapper<ConfigGroup> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(categoryId != null, ConfigGroup::getCategoryId, categoryId);
        wrapper.like(name != null && !name.isEmpty(), ConfigGroup::getName, name);
        wrapper.eq(status != null, ConfigGroup::getStatus, status);
        wrapper.eq(ConfigGroup::getDelFlag, 0);
        wrapper.orderByAsc(ConfigGroup::getSort);
        wrapper.orderByDesc(ConfigGroup::getCreateTime);

        Page<ConfigGroup> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        Page<ConfigGroup> result = configGroupMapper.selectPage(page, wrapper);

        List<ConfigGroupVO> voList = result.getRecords().stream()
                .map(this::convertConfigGroupToVO)
                .collect(Collectors.toList());
        return R.ok(voList);
    }

    @Override
    public ConfigGroupVO getConfigGroupByCode(String code) {
        ConfigGroup entity = configGroupMapper.selectOne(
                new LambdaQueryWrapper<ConfigGroup>()
                        .eq(ConfigGroup::getCode, code)
                        .eq(ConfigGroup::getDelFlag, 0));
        if (entity == null) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "组合数据不存在");
        }
        return convertConfigGroupToVO(entity);
    }

    @Override
    public ConfigGroupVO getConfigGroupById(Long id) {
        ConfigGroup entity = configGroupMapper.selectById(id);
        if (entity == null || entity.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "组合数据不存在");
        }
        return convertConfigGroupToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createConfigGroup(ConfigGroupDTO dto) {
        ConfigGroup entity = new ConfigGroup();
        entity.setCategoryId(dto.getCategoryId());
        entity.setName(dto.getName());
        entity.setCode(dto.getCode());
        entity.setContent(dto.getContent());
        entity.setSort(dto.getSort() != null ? dto.getSort() : 0);
        entity.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        configGroupMapper.insert(entity);

        log.info("创建组合数据成功，ID: {}, 名称: {}", entity.getId(), entity.getName());
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateConfigGroup(Long id, ConfigGroupDTO dto) {
        ConfigGroup entity = configGroupMapper.selectById(id);
        if (entity == null || entity.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "组合数据不存在");
        }
        entity.setCategoryId(dto.getCategoryId());
        entity.setName(dto.getName());
        entity.setCode(dto.getCode());
        entity.setContent(dto.getContent());
        entity.setSort(dto.getSort());
        entity.setStatus(dto.getStatus());
        configGroupMapper.updateById(entity);
        log.info("更新组合数据成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteConfigGroup(Long id) {
        ConfigGroup entity = configGroupMapper.selectById(id);
        if (entity == null || entity.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "组合数据不存在");
        }
        // 使用 deleteById 让 MyBatis-Plus @TableLogic 正确处理逻辑删除
        configGroupMapper.deleteById(id);
        log.info("删除组合数据成功，ID: {}", id);
    }

    // ==================== 表单配置管理 ====================

    @Override
    public R<List<FormConfigVO>> listFormConfigs(PageParam pageParam, String name, Integer status) {
        LambdaQueryWrapper<FormConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), FormConfig::getName, name);
        wrapper.eq(status != null, FormConfig::getStatus, status);
        wrapper.eq(FormConfig::getDelFlag, 0);
        wrapper.orderByDesc(FormConfig::getCreateTime);

        Page<FormConfig> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        Page<FormConfig> result = formConfigMapper.selectPage(page, wrapper);

        List<FormConfigVO> voList = result.getRecords().stream()
                .map(this::convertFormConfigToVO)
                .collect(Collectors.toList());
        return R.ok(voList);
    }

    @Override
    public FormConfigVO getFormConfigByCode(String code) {
        FormConfig entity = formConfigMapper.selectOne(
                new LambdaQueryWrapper<FormConfig>()
                        .eq(FormConfig::getCode, code)
                        .eq(FormConfig::getDelFlag, 0));
        if (entity == null) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "表单配置不存在");
        }
        return convertFormConfigToVO(entity);
    }

    @Override
    public FormConfigVO getFormConfigById(Long id) {
        FormConfig entity = formConfigMapper.selectById(id);
        if (entity == null || entity.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "表单配置不存在");
        }
        return convertFormConfigToVO(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createFormConfig(FormConfigDTO dto) {
        FormConfig entity = new FormConfig();
        entity.setName(dto.getName());
        entity.setCode(dto.getCode());
        entity.setFields(dto.getFields());
        entity.setDescription(dto.getDescription());
        entity.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        formConfigMapper.insert(entity);

        log.info("创建表单配置成功，ID: {}, 名称: {}", entity.getId(), entity.getName());
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFormConfig(Long id, FormConfigDTO dto) {
        FormConfig entity = formConfigMapper.selectById(id);
        if (entity == null || entity.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "表单配置不存在");
        }
        entity.setName(dto.getName());
        entity.setCode(dto.getCode());
        entity.setFields(dto.getFields());
        entity.setDescription(dto.getDescription());
        entity.setStatus(dto.getStatus());
        formConfigMapper.updateById(entity);
        log.info("更新表单配置成功，ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFormConfig(Long id) {
        FormConfig entity = formConfigMapper.selectById(id);
        if (entity == null || entity.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "表单配置不存在");
        }
        // 使用 deleteById 让 MyBatis-Plus @TableLogic 正确处理逻辑删除
        formConfigMapper.deleteById(id);
        log.info("删除表单配置成功，ID: {}", id);
    }

    // ==================== VO转换方法 ====================

    private ExpressCompanyVO convertExpressCompanyToVO(ExpressCompany entity) {
        return ExpressCompanyVO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .code(entity.getCode())
                .logo(entity.getLogo())
                .url(entity.getUrl())
                .sort(entity.getSort())
                .status(entity.getStatus())
                .createTime(entity.getCreateTime())
                .build();
    }

    private ConfigCategoryVO convertConfigCategoryToVO(ConfigCategory entity) {
        return ConfigCategoryVO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .type(entity.getType())
                .description(entity.getDescription())
                .sort(entity.getSort())
                .status(entity.getStatus())
                .createTime(entity.getCreateTime())
                .build();
    }

    private ConfigGroupVO convertConfigGroupToVO(ConfigGroup entity) {
        ConfigGroupVO vo = ConfigGroupVO.builder()
                .id(entity.getId())
                .categoryId(entity.getCategoryId())
                .name(entity.getName())
                .code(entity.getCode())
                .content(entity.getContent())
                .sort(entity.getSort())
                .status(entity.getStatus())
                .createTime(entity.getCreateTime())
                .build();

        // 查询配置分类名称
        if (entity.getCategoryId() != null) {
            ConfigCategory category = configCategoryMapper.selectById(entity.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getName());
            }
        }
        return vo;
    }

    private FormConfigVO convertFormConfigToVO(FormConfig entity) {
        return FormConfigVO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .code(entity.getCode())
                .fields(entity.getFields())
                .description(entity.getDescription())
                .status(entity.getStatus())
                .createTime(entity.getCreateTime())
                .build();
    }
}