package com.erp.system.service;

import com.erp.system.domain.dto.DeptDTO;
import com.erp.system.domain.vo.DeptTreeVO;
import com.erp.system.domain.vo.DeptVO;

import java.util.List;

/**
 * 部门服务接口
 */
public interface ISysDeptService {
    
    /**
     * 获取所有部门列表
     */
    List<DeptVO> listAll();

    /**
     * 获取部门树
     */
    List<DeptTreeVO> getDeptTree();

    /**
     * 新增部门
     */
    Long addDept(DeptDTO dto);

    /**
     * 修改部门
     */
    void updateDept(Long id, DeptDTO dto);

    /**
     * 删除部门
     */
    void deleteDept(Long id);
}
