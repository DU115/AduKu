package com.unionbiz.admin.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.system.dto.SysAdminDTO;
import com.unionbiz.admin.modules.system.service.SysAdminService;
import com.unionbiz.admin.modules.system.vo.SysAdminVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.common.enums.ResultCodeEnum;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.common.utils.SecurityUtils;
import com.unionbiz.service.system.entity.SysAdmin;
import com.unionbiz.service.system.entity.SysRole;
import com.unionbiz.service.system.mapper.SysAdminMapper;
import com.unionbiz.service.system.mapper.SysRoleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 管理员管理服务实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysAdminServiceImpl implements SysAdminService {

    private final SysAdminMapper sysAdminMapper;
    private final SysRoleMapper sysRoleMapper;

    @Override
    public R<List<SysAdminVO>> listAdmins(PageParam pageParam, String username, Integer status) {
        LambdaQueryWrapper<SysAdmin> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(username != null && !username.isEmpty(), SysAdmin::getUsername, username);
        wrapper.eq(status != null, SysAdmin::getStatus, status);
        wrapper.eq(SysAdmin::getDelFlag, 0);
        wrapper.orderByAsc(SysAdmin::getId);

        Page<SysAdmin> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        Page<SysAdmin> result = sysAdminMapper.selectPage(page, wrapper);

        List<SysAdminVO> voList = result.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        return R.ok(voList);
    }

    @Override
    public SysAdminVO getAdminById(Long id) {
        SysAdmin admin = sysAdminMapper.selectById(id);
        if (admin == null || admin.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "管理员不存在");
        }
        return convertToVO(admin);
    }

    @Override
    public Long createAdmin(SysAdminDTO dto) {
        // 检查用户名是否重复
        long count = sysAdminMapper.selectCount(
                new LambdaQueryWrapper<SysAdmin>().eq(SysAdmin::getUsername, dto.getUsername()).eq(SysAdmin::getDelFlag, 0));
        if (count > 0) {
            throw new BusinessException(ResultCodeEnum.USER_ALREADY_EXISTS);
        }

        SysAdmin admin = new SysAdmin();
        admin.setUsername(dto.getUsername());
        admin.setPassword(SecurityUtils.encryptPassword(dto.getPassword()));
        admin.setRealName(dto.getRealName());
        admin.setPhone(dto.getPhone());
        admin.setAvatar(dto.getAvatar());
        admin.setRoleId(dto.getRoleId());
        admin.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        admin.setIsSms(dto.getIsSms() != null ? dto.getIsSms() : 0);
        admin.setDelFlag(0);
        sysAdminMapper.insert(admin);

        log.info("创建管理员成功，管理员ID: {}, 用户名: {}", admin.getId(), admin.getUsername());
        return admin.getId();
    }

    @Override
    public void updateAdmin(Long id, SysAdminDTO dto) {
        SysAdmin admin = sysAdminMapper.selectById(id);
        if (admin == null || admin.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "管理员不存在");
        }

        admin.setRealName(dto.getRealName());
        admin.setPhone(dto.getPhone());
        admin.setAvatar(dto.getAvatar());
        admin.setRoleId(dto.getRoleId());
        admin.setStatus(dto.getStatus());
        admin.setIsSms(dto.getIsSms());
        sysAdminMapper.updateById(admin);
        log.info("更新管理员成功，管理员ID: {}", id);
    }

    @Override
    public void deleteAdmin(Long id) {
        SysAdmin admin = sysAdminMapper.selectById(id);
        if (admin == null || admin.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "管理员不存在");
        }
        // 使用 deleteById 让 MyBatis-Plus @TableLogic 正确处理逻辑删除
        sysAdminMapper.deleteById(id);
        log.info("删除管理员成功，管理员ID: {}", id);
    }

    @Override
    public void updateAdminStatus(Long id, Integer status) {
        SysAdmin admin = sysAdminMapper.selectById(id);
        if (admin == null || admin.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "管理员不存在");
        }
        admin.setStatus(status);
        sysAdminMapper.updateById(admin);
        log.info("修改管理员状态成功，管理员ID: {}, 状态: {}", id, status);
    }

    @Override
    public void resetPassword(Long id, String password) {
        SysAdmin admin = sysAdminMapper.selectById(id);
        if (admin == null || admin.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "管理员不存在");
        }
        admin.setPassword(SecurityUtils.encryptPassword(password));
        sysAdminMapper.updateById(admin);
        log.info("重置管理员密码成功，管理员ID: {}", id);
    }

    private SysAdminVO convertToVO(SysAdmin admin) {
        SysAdminVO vo = SysAdminVO.builder()
                .id(admin.getId())
                .username(admin.getUsername())
                .realName(admin.getRealName())
                .phone(admin.getPhone())
                .avatar(admin.getAvatar())
                .roleId(admin.getRoleId())
                .status(admin.getStatus())
                .lastLoginTime(admin.getLastLoginTime())
                .lastLoginIp(admin.getLastLoginIp())
                .createTime(admin.getCreateTime())
                .build();

        // 查询角色名称
        if (admin.getRoleId() != null) {
            SysRole role = sysRoleMapper.selectById(admin.getRoleId());
            if (role != null) {
                vo.setRoleName(role.getName());
            }
        }
        return vo;
    }
}
