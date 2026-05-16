package com.erp.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import com.erp.system.domain.dto.RoleDTO;
import com.erp.system.domain.entity.SysRole;
import com.erp.system.domain.entity.SysRolePermission;
import com.erp.system.mapper.SysRoleMapper;
import com.erp.system.mapper.SysRolePermissionMapper;
import com.erp.system.mapper.SysUserRoleMapper;
import com.erp.system.service.ISysRoleService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 角色服务实现
 */
@Service
public class SysRoleServiceImpl implements ISysRoleService {

    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRolePermissionMapper rolePermissionMapper;

    public SysRoleServiceImpl(SysRoleMapper roleMapper, SysUserRoleMapper userRoleMapper,
                              SysRolePermissionMapper rolePermissionMapper) {
        this.roleMapper = roleMapper;
        this.userRoleMapper = userRoleMapper;
        this.rolePermissionMapper = rolePermissionMapper;
    }

    @Override
    public PageResult<SysRole> queryPage(Integer pageNum, Integer pageSize, String roleName, Integer status) {
        Page<SysRole> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(roleName), SysRole::getRoleName, roleName)
               .eq(status != null, SysRole::getStatus, status)
               .orderByAsc(SysRole::getSort);
        
        Page<SysRole> result = roleMapper.selectPage(page, wrapper);
        
        return PageResult.of(result.getRecords(), result.getTotal(), pageNum, pageSize);
    }

    @Override
    public List<SysRole> listAllEnabled() {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getStatus, 1)
               .orderByAsc(SysRole::getSort);
        return roleMapper.selectList(wrapper);
    }

    @Override
    public SysRole getById(Long id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        return role;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addRole(RoleDTO roleDTO) {
        // 校验角色编码是否已存在
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getRoleCode, roleDTO.getRoleCode());
        if (roleMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(400, "角色编码已存在");
        }
        
        // 创建角色
        SysRole role = new SysRole();
        BeanUtils.copyProperties(roleDTO, role);
        roleMapper.insert(role);
        
        // 保存角色权限关联
        saveRolePermissions(role.getId(), roleDTO.getPermissionIds());
        
        return role.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(Long id, RoleDTO roleDTO) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        
        // 校验角色编码是否已被其他角色使用
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getRoleCode, roleDTO.getRoleCode())
               .ne(SysRole::getId, id);
        if (roleMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(400, "角色编码已存在");
        }
        
        // 更新角色信息
        role.setRoleName(roleDTO.getRoleName());
        role.setRoleCode(roleDTO.getRoleCode());
        role.setDescription(roleDTO.getDescription());
        role.setSort(roleDTO.getSort());
        role.setStatus(roleDTO.getStatus());
        roleMapper.updateById(role);
        
        // 更新角色权限关联
        rolePermissionMapper.deleteByRoleId(id);
        saveRolePermissions(id, roleDTO.getPermissionIds());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        
        // 不允许删除超级管理员角色
        if ("admin".equalsIgnoreCase(role.getRoleCode())) {
            throw new BusinessException("不允许删除超级管理员角色");
        }
        
        // 检查是否有用户使用该角色
        int userCount = userRoleMapper.countByRoleId(id);
        if (userCount > 0) {
            throw new BusinessException("该角色已被用户使用，无法删除");
        }
        
        // 逻辑删除角色
        roleMapper.deleteById(id);
        
        // 删除角色权限关联
        rolePermissionMapper.deleteByRoleId(id);
    }

    /**
     * 保存角色权限关联
     */
    private void saveRolePermissions(Long roleId, List<Long> permissionIds) {
        if (!CollectionUtils.isEmpty(permissionIds)) {
            for (Long permissionId : permissionIds) {
                SysRolePermission rolePermission = new SysRolePermission();
                rolePermission.setRoleId(roleId);
                rolePermission.setPermissionId(permissionId);
                rolePermissionMapper.insert(rolePermission);
            }
        }
    }
}
