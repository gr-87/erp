package com.erp.system.domain.dto;

import lombok.Data;

/**
 * 用户查询DTO
 */
@Data
public class UserQueryDTO {
    
    private Integer pageNum = 1;
    
    private Integer pageSize = 10;
    
    private String username;
    
    private Long deptId;
    
    private Integer status;
}
