package com.erp.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.erp.common.exception.BusinessException;
import com.erp.system.domain.dto.DeptDTO;
import com.erp.system.domain.entity.SysDept;
import com.erp.system.domain.entity.SysUser;
import com.erp.system.domain.vo.DeptTreeVO;
import com.erp.system.domain.vo.DeptVO;
import com.erp.system.mapper.SysDeptMapper;
import com.erp.system.mapper.SysUserMapper;
import com.erp.system.service.ISysDeptService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 部门服务实现
 */
@Service
public class SysDeptServiceImpl implements ISysDeptService {

    private final SysDeptMapper deptMapper;
    private final SysUserMapper userMapper;

    public SysDeptServiceImpl(SysDeptMapper deptMapper, SysUserMapper userMapper) {
        this.deptMapper = deptMapper;
        this.userMapper = userMapper;
    }

    @Override
    public List<DeptVO> listAll() {
        LambdaQueryWrapper<SysDept> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDept::getStatus, 1)
               .orderByAsc(SysDept::getSort);
        
        List<SysDept> deptList = deptMapper.selectList(wrapper);
        
        return deptList.stream().map(dept -> {
            DeptVO vo = new DeptVO();
            BeanUtils.copyProperties(dept, vo);
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<DeptTreeVO> getDeptTree() {
        LambdaQueryWrapper<SysDept> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(SysDept::getSort);
        List<SysDept> depts = deptMapper.selectList(wrapper);
        
        return buildTree(depts);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addDept(DeptDTO dto) {
        // 校验部门编码是否已存在
        if (StringUtils.hasText(dto.getDeptCode())) {
            LambdaQueryWrapper<SysDept> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysDept::getDeptCode, dto.getDeptCode());
            if (deptMapper.selectCount(wrapper) > 0) {
                throw new BusinessException(400, "部门编码已存在");
            }
        }

        SysDept dept = new SysDept();
        BeanUtils.copyProperties(dto, dept);
        
        // 如果没有指定排序值，自动计算（同级部门最大排序+1）
        if (dto.getSort() == null || dto.getSort() == 0) {
            Integer maxSort = getMaxSortByParentId(dto.getParentId());
            dept.setSort(maxSort + 1);
        }
        
        deptMapper.insert(dept);
        
        return dept.getId();
    }

    /**
     * 获取同级部门的最大排序值
     */
    private Integer getMaxSortByParentId(Long parentId) {
        LambdaQueryWrapper<SysDept> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDept::getParentId, parentId != null ? parentId : 0)
               .orderByDesc(SysDept::getSort)
               .last("LIMIT 1");
        SysDept dept = deptMapper.selectOne(wrapper);
        return dept != null ? dept.getSort() : 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDept(Long id, DeptDTO dto) {
        SysDept dept = deptMapper.selectById(id);
        if (dept == null) {
            throw new BusinessException("部门不存在");
        }

        // 校验部门编码是否已被其他部门使用
        if (StringUtils.hasText(dto.getDeptCode())) {
            LambdaQueryWrapper<SysDept> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysDept::getDeptCode, dto.getDeptCode())
                   .ne(SysDept::getId, id);
            if (deptMapper.selectCount(wrapper) > 0) {
                throw new BusinessException(400, "部门编码已存在");
            }
        }

        BeanUtils.copyProperties(dto, dept);
        dept.setId(id);
        deptMapper.updateById(dept);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDept(Long id) {
        SysDept dept = deptMapper.selectById(id);
        if (dept == null) {
            throw new BusinessException("部门不存在");
        }

        // 检查是否有子部门
        LambdaQueryWrapper<SysDept> childWrapper = new LambdaQueryWrapper<>();
        childWrapper.eq(SysDept::getParentId, id);
        if (deptMapper.selectCount(childWrapper) > 0) {
            throw new BusinessException("存在子部门，无法删除");
        }

        // 检查是否有用户归属该部门
        LambdaQueryWrapper<SysUser> userWrapper = new LambdaQueryWrapper<>();
        userWrapper.eq(SysUser::getDeptId, id);
        if (userMapper.selectCount(userWrapper) > 0) {
            throw new BusinessException("该部门下存在用户，无法删除");
        }

        // 逻辑删除部门
        deptMapper.deleteById(id);
    }

    /**
     * 构建部门树
     */
    private List<DeptTreeVO> buildTree(List<SysDept> depts) {
        List<DeptTreeVO> voList = depts.stream().map(d -> {
            DeptTreeVO vo = new DeptTreeVO();
            BeanUtils.copyProperties(d, vo);
            return vo;
        }).collect(Collectors.toList());

        Map<Long, List<DeptTreeVO>> parentMap = voList.stream()
                .collect(Collectors.groupingBy(DeptTreeVO::getParentId));

        voList.forEach(vo -> vo.setChildren(parentMap.get(vo.getId())));

        return voList.stream()
                .filter(vo -> vo.getParentId() == null || vo.getParentId() == 0)
                .collect(Collectors.toList());
    }
}
