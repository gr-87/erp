package com.erp.system.service;

import com.erp.system.domain.dto.PermissionDTO;
import com.erp.system.domain.vo.PermissionTreeVO;

import java.util.List;

/**
 * 权限服务接口
 */
public interface ISysPermissionService {

    /**
     * 获取权限树
     */
    List<PermissionTreeVO> getPermissionTree();

    /**
     * 新增权限
     */
    Long addPermission(PermissionDTO dto);

    /**
     * 修改权限
     */
    void updatePermission(Long id, PermissionDTO dto);

    /**
     * 删除权限
     */
    void deletePermission(Long id);
}
