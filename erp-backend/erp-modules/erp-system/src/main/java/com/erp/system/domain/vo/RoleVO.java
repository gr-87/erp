package com.erp.system.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 角色VO
 */
@Data
public class RoleVO {
    
    private Long id;
    
    private String roleName;
    
    private String roleCode;
    
    private String description;
    
    private Integer sort;
    
    private Integer status;
    
    private LocalDateTime createTime;
    
    private List<Long> permissionIds;
}
