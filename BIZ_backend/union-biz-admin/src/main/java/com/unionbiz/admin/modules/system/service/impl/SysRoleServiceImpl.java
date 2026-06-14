package com.unionbiz.admin.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.system.dto.SysRoleDTO;
import com.unionbiz.admin.modules.system.service.SysRoleService;
import com.unionbiz.admin.modules.system.vo.SysRoleVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.common.enums.ResultCodeEnum;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.system.entity.SysRole;
import com.unionbiz.service.system.entity.SysRoleMenu;
import com.unionbiz.service.system.mapper.SysRoleMapper;
import com.unionbiz.service.system.mapper.SysRoleMenuMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色管理服务实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl implements SysRoleService {

    private final SysRoleMapper sysRoleMapper;
    private final SysRoleMenuMapper sysRoleMenuMapper;

    @Override
    public R<List<SysRoleVO>> listRoles(PageParam pageParam, String name, Integer status) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), SysRole::getName, name);
        wrapper.eq(status != null, SysRole::getStatus, status);
        wrapper.eq(SysRole::getDelFlag, 0);
        wrapper.orderByAsc(SysRole::getId);

        Page<SysRole> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        Page<SysRole> result = sysRoleMapper.selectPage(page, wrapper);

        List<SysRoleVO> voList = result.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        return R.ok(voList);
    }

    @Override
    public SysRoleVO getRoleById(Long id) {
        SysRole role = sysRoleMapper.selectById(id);
        if (role == null || role.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "角色不存在");
        }
        return convertToVO(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createRole(SysRoleDTO dto) {
        // 检查角色标识是否重复
        long count = sysRoleMapper.selectCount(
                new LambdaQueryWrapper<SysRole>().eq(SysRole::getCode, dto.getCode()).eq(SysRole::getDelFlag, 0));
        if (count > 0) {
            throw new BusinessException(ResultCodeEnum.DATA_ALREADY_EXIST, "角色标识已存在");
        }

        SysRole role = new SysRole();
        role.setName(dto.getName());
        role.setCode(dto.getCode());
        role.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        role.setRemark(dto.getRemark());
        role.setDelFlag(0);
        sysRoleMapper.insert(role);

        // 保存角色菜单关联
        saveRoleMenus(role.getId(), dto.getMenuIds());
        log.info("创建角色成功，角色ID: {}, 角色名称: {}", role.getId(), role.getName());
        return role.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(Long id, SysRoleDTO dto) {
        SysRole role = sysRoleMapper.selectById(id);
        if (role == null || role.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "角色不存在");
        }

        role.setName(dto.getName());
        role.setCode(dto.getCode());
        role.setStatus(dto.getStatus());
        role.setRemark(dto.getRemark());
        sysRoleMapper.updateById(role);

        // 更新角色菜单关联
        sysRoleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, id));
        saveRoleMenus(id, dto.getMenuIds());
        log.info("更新角色成功，角色ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long id) {
        SysRole role = sysRoleMapper.selectById(id);
        if (role == null || role.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "角色不存在");
        }
        // 使用 deleteById 让 MyBatis-Plus @TableLogic 正确处理逻辑删除
        sysRoleMapper.deleteById(id);
        log.info("删除角色成功，角色ID: {}", id);
    }

    @Override
    public void updateRoleStatus(Long id, Integer status) {
        SysRole role = sysRoleMapper.selectById(id);
        if (role == null || role.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "角色不存在");
        }
        role.setStatus(status);
        sysRoleMapper.updateById(role);
        log.info("修改角色状态成功，角色ID: {}, 状态: {}", id, status);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignMenus(Long roleId, List<Long> menuIds) {
        // 校验角色是否存在
        SysRole role = sysRoleMapper.selectById(roleId);
        if (role == null || role.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "角色不存在");
        }

        // 删除原有角色菜单关联
        sysRoleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, roleId));

        // 批量插入新关联
        if (menuIds != null && !menuIds.isEmpty()) {
            for (Long menuId : menuIds) {
                SysRoleMenu roleMenu = new SysRoleMenu();
                roleMenu.setRoleId(roleId);
                roleMenu.setMenuId(menuId);
                sysRoleMenuMapper.insert(roleMenu);
            }
        }
        log.info("分配角色菜单权限成功，roleId: {}, menuCount: {}", roleId, menuIds != null ? menuIds.size() : 0);
    }

    /**
     * 保存角色菜单关联
     */
    private void saveRoleMenus(Long roleId, List<Long> menuIds) {
        if (menuIds != null && !menuIds.isEmpty()) {
            for (Long menuId : menuIds) {
                SysRoleMenu roleMenu = new SysRoleMenu();
                roleMenu.setRoleId(roleId);
                roleMenu.setMenuId(menuId);
                sysRoleMenuMapper.insert(roleMenu);
            }
        }
    }

    /**
     * 实体转VO
     */
    private SysRoleVO convertToVO(SysRole role) {
        SysRoleVO vo = SysRoleVO.builder()
                .id(role.getId())
                .name(role.getName())
                .code(role.getCode())
                .status(role.getStatus())
                .remark(role.getRemark())
                .createTime(role.getCreateTime())
                .build();

        // 查询角色关联的菜单ID
        List<SysRoleMenu> roleMenus = sysRoleMenuMapper.selectList(
                new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, role.getId()));
        vo.setMenuIds(roleMenus.stream().map(SysRoleMenu::getMenuId).collect(Collectors.toList()));
        return vo;
    }
}
