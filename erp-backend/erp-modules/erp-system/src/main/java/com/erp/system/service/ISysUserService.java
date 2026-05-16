package com.erp.system.service;

import com.erp.common.result.PageResult;
import com.erp.system.domain.dto.UserDTO;
import com.erp.system.domain.dto.UserProfileDTO;
import com.erp.system.domain.dto.UserQueryDTO;
import com.erp.system.domain.vo.UserProfileVO;
import com.erp.system.domain.vo.UserVO;

/**
 * 用户服务接口
 */
public interface ISysUserService {

    /**
     * 分页查询用户列表
     */
    PageResult<UserVO> queryPage(UserQueryDTO query);

    /**
     * 获取用户详情
     */
    UserVO getDetailById(Long id);

    /**
     * 新增用户
     */
    Long addUser(UserDTO userDTO);

    /**
     * 修改用户
     */
    void updateUser(Long id, UserDTO userDTO);

    /**
     * 删除用户
     */
    void deleteUser(Long id);

    /**
     * 重置密码
     */
    void resetPassword(Long id);

    /**
     * 修改用户状态
     */
    void updateStatus(Long id, Integer status);

    /**
     * 获取当前用户个人资料
     */
    UserProfileVO getCurrentUserProfile();

    /**
     * 更新当前用户个人资料
     */
    void updateCurrentUserProfile(UserProfileDTO profileDTO);

    /**
     * 更新当前用户头像
     */
    String updateCurrentUserAvatar(String avatarUrl);
}
