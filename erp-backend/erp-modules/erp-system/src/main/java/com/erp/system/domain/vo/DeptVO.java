package com.erp.system.domain.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 部门VO
 */
@Data
public class DeptVO {
    private Long id;
    private Long parentId;
    private String deptName;
    private String deptCode;
    private String leader;
    private String phone;
    private Integer sort;
    private Integer status;
    private LocalDateTime createTime;
}
