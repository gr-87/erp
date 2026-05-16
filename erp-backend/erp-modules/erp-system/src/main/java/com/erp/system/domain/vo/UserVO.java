package com.erp.system.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户VO
 */
@Data
public class UserVO {
    
    private Long id;
    
    private String username;
    
    private String nickname;
    
    private String phone;
    
    private String email;
    
    private String avatar;
    
    private Long deptId;
    
    private String deptName;
    
    private Integer status;
    
    private LocalDateTime createTime;
    
    private List<Long> roleIds;
    
    private List<String> roleNames;
}
