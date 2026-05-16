package com.erp.system.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 用户新增/修改DTO
 */
@Data
public class UserDTO {
    
    @NotBlank(message = "用户名不能为空")
    @Size(min = 2, max = 50, message = "用户名长度必须在2-50之间")
    private String username;
    
    @Size(min = 6, max = 100, message = "密码长度必须在6-100之间")
    private String password;
    
    private String nickname;
    
    private String phone;
    
    private String email;
    
    private String avatar;
    
    private Long deptId;
    
    private Integer status = 1;
    
    private List<Long> roleIds;
}
