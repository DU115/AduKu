package com.unionbiz.admin.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.unionbiz.admin.modules.system.dto.SysMenuDTO;
import com.unionbiz.admin.modules.system.service.SysMenuService;
import com.unionbiz.admin.modules.system.vo.SysMenuVO;
import com.unionbiz.common.enums.ResultCodeEnum;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.system.entity.SysMenu;
import com.unionbiz.service.system.mapper.SysMenuMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单管理服务实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysMenuServiceImpl implements SysMenuService {

    private final SysMenuMapper sysMenuMapper;

    @Override
    public List<SysMenuVO> listMenus(String name, Integer status) {
        LambdaQueryWrapper<SysMenu> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), SysMenu::getName, name);
        wrapper.eq(status != null, SysMenu::getStatus, status);
        wrapper.eq(SysMenu::getDelFlag, 0);
        wrapper.orderByAsc(SysMenu::getSort);

        List<SysMenu> allMenus = sysMenuMapper.selectList(wrapper);
        List<SysMenuVO> voList = allMenus.stream().map(this::convertToVO).collect(Collectors.toList());
        return buildMenuTree(voList);
    }

    @Override
    public SysMenuVO getMenuById(Long id) {
        SysMenu menu = sysMenuMapper.selectById(id);
        if (menu == null || menu.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "菜单不存在");
        }
        return convertToVO(menu);
    }

    @Override
    public Long createMenu(SysMenuDTO dto) {
        SysMenu menu = new SysMenu();
        menu.setPid(dto.getPid() != null ? dto.getPid() : 0L);
        menu.setName(dto.getName());
        menu.setIcon(dto.getIcon());
        menu.setSort(dto.getSort() != null ? dto.getSort() : 0);
        menu.setPermission(dto.getPermission());
        menu.setComponent(dto.getComponent());
        menu.setType(dto.getType());
        menu.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        menu.setDelFlag(0);
        sysMenuMapper.insert(menu);

        log.info("创建菜单成功，菜单ID: {}, 菜单名称: {}", menu.getId(), menu.getName());
        return menu.getId();
    }

    @Override
    public void updateMenu(Long id, SysMenuDTO dto) {
        SysMenu menu = sysMenuMapper.selectById(id);
        if (menu == null || menu.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "菜单不存在");
        }

        menu.setPid(dto.getPid());
        menu.setName(dto.getName());
        menu.setIcon(dto.getIcon());
        menu.setSort(dto.getSort());
        menu.setPermission(dto.getPermission());
        menu.setComponent(dto.getComponent());
        menu.setType(dto.getType());
        menu.setStatus(dto.getStatus());
        sysMenuMapper.updateById(menu);
        log.info("更新菜单成功，菜单ID: {}", id);
    }

    @Override
    public void deleteMenu(Long id) {
        // 检查是否有子菜单
        long childCount = sysMenuMapper.selectCount(
                new LambdaQueryWrapper<SysMenu>().eq(SysMenu::getPid, id).eq(SysMenu::getDelFlag, 0));
        if (childCount > 0) {
            throw new BusinessException(ResultCodeEnum.OPERATION_FAILED, "该菜单下存在子菜单，无法删除");
        }

        SysMenu menu = sysMenuMapper.selectById(id);
        if (menu == null || menu.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "菜单不存在");
        }
        // 使用 deleteById 让 MyBatis-Plus @TableLogic 正确处理逻辑删除
        sysMenuMapper.deleteById(id);
        log.info("删除菜单成功，菜单ID: {}", id);
    }

    /**
     * 构建菜单树形结构
     */
    private List<SysMenuVO> buildMenuTree(List<SysMenuVO> allMenus) {
        List<SysMenuVO> tree = new ArrayList<>();
        for (SysMenuVO menu : allMenus) {
            if (menu.getPid() == null || menu.getPid() == 0) {
                tree.add(menu);
            }
        }
        for (SysMenuVO root : tree) {
            root.setChildren(findChildren(root.getId(), allMenus));
        }
        return tree;
    }

    private List<SysMenuVO> findChildren(Long parentId, List<SysMenuVO> allMenus) {
        List<SysMenuVO> children = allMenus.stream()
                .filter(m -> parentId.equals(m.getPid()))
                .collect(Collectors.toList());
        for (SysMenuVO child : children) {
            child.setChildren(findChildren(child.getId(), allMenus));
        }
        return children.isEmpty() ? null : children;
    }

    private SysMenuVO convertToVO(SysMenu menu) {
        return SysMenuVO.builder()
                .id(menu.getId())
                .pid(menu.getPid())
                .name(menu.getName())
                .icon(menu.getIcon())
                .sort(menu.getSort())
                .permission(menu.getPermission())
                .component(menu.getComponent())
                .type(menu.getType())
                .status(menu.getStatus())
                .createTime(menu.getCreateTime())
                .build();
    }
}
