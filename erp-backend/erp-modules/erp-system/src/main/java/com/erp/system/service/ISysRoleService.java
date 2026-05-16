package com.erp.system.service;

import com.erp.common.result.PageResult;
import com.erp.system.domain.dto.RoleDTO;
import com.erp.system.domain.entity.SysRole;

import java.util.List;

/**
 * 角色服务接口
 */
public interface ISysRoleService {

    /**
     * 分页查询角色列表
     */
    PageResult<SysRole> queryPage(Integer pageNum, Integer pageSize, String roleName, Integer status);

    /**
     * 获取所有启用的角色
     */
    List<SysRole> listAllEnabled();

    /**
     * 获取角色详情
     */
    SysRole getById(Long id);

    /**
     * 新增角色
     */
    Long addRole(RoleDTO roleDTO);

    /**
     * 修改角色
     */
    void updateRole(Long id, RoleDTO roleDTO);

    /**
     * 删除角色
     */
    void deleteRole(Long id);
}
