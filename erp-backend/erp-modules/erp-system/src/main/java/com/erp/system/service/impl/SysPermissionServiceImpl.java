package com.erp.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.erp.common.exception.BusinessException;
import com.erp.system.domain.dto.PermissionDTO;
import com.erp.system.domain.entity.SysPermission;
import com.erp.system.domain.entity.SysRolePermission;
import com.erp.system.domain.vo.PermissionTreeVO;
import com.erp.system.mapper.SysPermissionMapper;
import com.erp.system.mapper.SysRolePermissionMapper;
import com.erp.system.service.ISysPermissionService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 权限服务实现
 */
@Service
public class SysPermissionServiceImpl implements ISysPermissionService {

    private final SysPermissionMapper permissionMapper;
    private final SysRolePermissionMapper rolePermissionMapper;

    public SysPermissionServiceImpl(SysPermissionMapper permissionMapper,
                                     SysRolePermissionMapper rolePermissionMapper) {
        this.permissionMapper = permissionMapper;
        this.rolePermissionMapper = rolePermissionMapper;
    }

    @Override
    public List<PermissionTreeVO> getPermissionTree() {
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(SysPermission::getSort);
        List<SysPermission> permissions = permissionMapper.selectList(wrapper);
        
        return buildTree(permissions);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addPermission(PermissionDTO dto) {
        // 校验权限编码是否已存在
        if (StringUtils.hasText(dto.getCode())) {
            LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysPermission::getCode, dto.getCode());
            if (permissionMapper.selectCount(wrapper) > 0) {
                throw new BusinessException(400, "权限编码已存在");
            }
        }

        SysPermission permission = new SysPermission();
        BeanUtils.copyProperties(dto, permission);
        
        // 如果没有指定排序值，自动计算（同级权限最大排序+1）
        if (dto.getSort() == null || dto.getSort() == 0) {
            Integer maxSort = getMaxSortByParentId(dto.getParentId());
            permission.setSort(maxSort + 1);
        }
        
        permissionMapper.insert(permission);
        
        return permission.getId();
    }

    /**
     * 获取同级权限的最大排序值
     */
    private Integer getMaxSortByParentId(Long parentId) {
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPermission::getParentId, parentId != null ? parentId : 0)
               .orderByDesc(SysPermission::getSort)
               .last("LIMIT 1");
        SysPermission permission = permissionMapper.selectOne(wrapper);
        return permission != null ? permission.getSort() : 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePermission(Long id, PermissionDTO dto) {
        SysPermission permission = permissionMapper.selectById(id);
        if (permission == null) {
            throw new BusinessException("权限不存在");
        }

        // 校验权限编码是否已被其他权限使用
        if (StringUtils.hasText(dto.getCode())) {
            LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysPermission::getCode, dto.getCode())
                   .ne(SysPermission::getId, id);
            if (permissionMapper.selectCount(wrapper) > 0) {
                throw new BusinessException(400, "权限编码已存在");
            }
        }

        BeanUtils.copyProperties(dto, permission);
        permission.setId(id);
        permissionMapper.updateById(permission);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePermission(Long id) {
        SysPermission permission = permissionMapper.selectById(id);
        if (permission == null) {
            throw new BusinessException("权限不存在");
        }

        // 检查是否有子节点
        LambdaQueryWrapper<SysPermission> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(SysPermission::getParentId, id);
        if (permissionMapper.selectCount(childWrapper) > 0) {
            throw new BusinessException("存在子权限，无法删除");
        }

        // 删除权限
        permissionMapper.deleteById(id);

        // 删除角色权限关联
        LambdaQueryWrapper<SysRolePermission> rpWrapper = new LambdaQueryWrapper<>();
        rpWrapper.eq(SysRolePermission::getPermissionId, id);
        rolePermissionMapper.delete(rpWrapper);
    }

    /**
     * 构建权限树
     */
    private List<PermissionTreeVO> buildTree(List<SysPermission> permissions) {
        List<PermissionTreeVO> voList = permissions.stream().map(p -> {
            PermissionTreeVO vo = new PermissionTreeVO();
            BeanUtils.copyProperties(p, vo);
            return vo;
        }).collect(Collectors.toList());

        Map<Long, List<PermissionTreeVO>> parentMap = voList.stream()
                .collect(Collectors.groupingBy(PermissionTreeVO::getParentId));

        voList.forEach(vo -> {
            List<PermissionTreeVO> children = parentMap.get(vo.getId());
            vo.setChildren(children != null && !children.isEmpty() ? children : null);
        });

        return voList.stream()
                .filter(vo -> vo.getParentId() == null || vo.getParentId() == 0)
                .collect(Collectors.toList());
    }
}
