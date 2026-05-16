package com.erp.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.erp.common.exception.BusinessException;
import com.erp.common.result.PageResult;
import com.erp.system.domain.dto.UserDTO;
import com.erp.system.domain.dto.UserProfileDTO;
import com.erp.system.domain.dto.UserQueryDTO;
import com.erp.system.domain.entity.SysRole;
import com.erp.system.domain.entity.SysUser;
import com.erp.system.domain.entity.SysUserRole;
import com.erp.system.domain.vo.UserProfileVO;
import com.erp.system.domain.vo.UserVO;
import com.erp.framework.security.SecurityUtils;
import com.erp.system.mapper.SysDeptMapper;
import com.erp.system.mapper.SysRoleMapper;
import com.erp.system.mapper.SysUserMapper;
import com.erp.system.mapper.SysUserRoleMapper;
import com.erp.system.service.ISysUserService;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现
 */
@Service
public class SysUserServiceImpl implements ISysUserService {

    private static final String DEFAULT_PASSWORD = "123456";

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysDeptMapper deptMapper;
    private final PasswordEncoder passwordEncoder;

    public SysUserServiceImpl(SysUserMapper userMapper, SysRoleMapper roleMapper,
                              SysUserRoleMapper userRoleMapper, SysDeptMapper deptMapper,
                              PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.userRoleMapper = userRoleMapper;
        this.deptMapper = deptMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public PageResult<UserVO> queryPage(UserQueryDTO query) {
        Page<SysUser> page = new Page<>(query.getPageNum(), query.getPageSize());
        
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(query.getUsername()), SysUser::getUsername, query.getUsername())
               .eq(query.getDeptId() != null, SysUser::getDeptId, query.getDeptId())
               .eq(query.getStatus() != null, SysUser::getStatus, query.getStatus())
               .orderByDesc(SysUser::getCreateTime);
        
        Page<SysUser> result = userMapper.selectPage(page, wrapper);
        
        List<UserVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return PageResult.of(voList, result.getTotal(), query.getPageNum(), query.getPageSize());
    }

    @Override
    public UserVO getDetailById(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return convertToVO(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addUser(UserDTO userDTO) {
        // 校验用户名是否已存在
        SysUser existUser = userMapper.selectByUsername(userDTO.getUsername());
        if (existUser != null) {
            throw new BusinessException(400, "用户名已存在");
        }
        
        // 创建用户
        SysUser user = new SysUser();
        user.setUsername(userDTO.getUsername());
        user.setNickname(userDTO.getNickname());
        user.setPhone(userDTO.getPhone());
        user.setEmail(userDTO.getEmail());
        user.setAvatar(userDTO.getAvatar());
        user.setDeptId(userDTO.getDeptId());
        
        // 确保 status 有默认值
        user.setStatus(userDTO.getStatus() != null ? userDTO.getStatus() : 1);
        
        // 密码加密
        String password = StringUtils.hasText(userDTO.getPassword()) 
                ? userDTO.getPassword() : DEFAULT_PASSWORD;
        user.setPassword(passwordEncoder.encode(password));
        user.setFirstLogin(1);
        
        userMapper.insert(user);
        
        // 保存用户角色关联
        saveUserRoles(user.getId(), userDTO.getRoleIds());
        
        return user.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(Long id, UserDTO userDTO) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 更新用户信息（不更新用户名和密码）
        user.setNickname(userDTO.getNickname());
        user.setPhone(userDTO.getPhone());
        user.setEmail(userDTO.getEmail());
        user.setAvatar(userDTO.getAvatar());
        user.setDeptId(userDTO.getDeptId());
        // 确保 status 不为 null
        user.setStatus(userDTO.getStatus() != null ? userDTO.getStatus() : user.getStatus());
        
        userMapper.updateById(user);
        
        // 更新用户角色关联
        userRoleMapper.deleteByUserId(id);
        saveUserRoles(id, userDTO.getRoleIds());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 不允许删除超级管理员
        if ("admin".equalsIgnoreCase(user.getUsername())) {
            throw new BusinessException("不允许删除超级管理员");
        }
        
        // 删除用户角色关联
        userRoleMapper.deleteByUserId(id);
        
        // 物理删除用户
        userMapper.deleteById(id);
    }

    @Override
    public void resetPassword(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        user.setPassword(passwordEncoder.encode(DEFAULT_PASSWORD));
        user.setFirstLogin(1);
        userMapper.updateById(user);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 不允许禁用超级管理员
        if ("admin".equals(user.getUsername()) && status == 0) {
            throw new BusinessException("不允许禁用超级管理员");
        }
        
        user.setStatus(status);
        userMapper.updateById(user);
    }

    /**
     * 保存用户角色关联
     */
    private void saveUserRoles(Long userId, List<Long> roleIds) {
        if (!CollectionUtils.isEmpty(roleIds)) {
            for (Long roleId : roleIds) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(userId);
                userRole.setRoleId(roleId);
                userRoleMapper.insert(userRole);
            }
        }
    }

    /**
     * 转换为VO
     */
    private UserVO convertToVO(SysUser user) {
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        
        // 查询部门名称
        if (user.getDeptId() != null) {
            var dept = deptMapper.selectById(user.getDeptId());
            if (dept != null) {
                vo.setDeptName(dept.getDeptName());
            }
        }
        
        // 查询角色信息
        List<Long> roleIds = userRoleMapper.selectRoleIdsByUserId(user.getId());
        vo.setRoleIds(roleIds);
        
        if (!CollectionUtils.isEmpty(roleIds)) {
            List<SysRole> roles = roleMapper.selectRolesByUserId(user.getId());
            List<String> roleNames = roles.stream()
                    .map(SysRole::getRoleName)
                    .collect(Collectors.toList());
            vo.setRoleNames(roleNames);
        } else {
            vo.setRoleNames(new ArrayList<>());
        }
        
        return vo;
    }

    @Override
    public UserProfileVO getCurrentUserProfile() {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }
        
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        UserProfileVO vo = new UserProfileVO();
        BeanUtils.copyProperties(user, vo);
        
        // 查询部门名称
        if (user.getDeptId() != null) {
            var dept = deptMapper.selectById(user.getDeptId());
            if (dept != null) {
                vo.setDeptName(dept.getDeptName());
            }
        }
        
        // 查询角色列表
        List<SysRole> roles = roleMapper.selectRolesByUserId(userId);
        List<String> roleNames = roles.stream()
                .map(SysRole::getRoleName)
                .collect(Collectors.toList());
        vo.setRoles(roleNames);
        
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCurrentUserProfile(UserProfileDTO profileDTO) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }
        
        SysUser user = new SysUser();
        user.setId(userId);
        user.setNickname(profileDTO.getNickname());
        user.setPhone(profileDTO.getPhone());
        user.setEmail(profileDTO.getEmail());
        
        // 如果传了头像URL，也一并更新
        if (profileDTO.getAvatar() != null && !profileDTO.getAvatar().isEmpty()) {
            user.setAvatar(profileDTO.getAvatar());
        }
        
        userMapper.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String updateCurrentUserAvatar(String avatarUrl) {
        Long userId = SecurityUtils.getUserId();
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }
        
        // 获取旧头像URL
        SysUser oldUser = userMapper.selectById(userId);
        String oldAvatar = oldUser != null ? oldUser.getAvatar() : null;
        
        // 更新头像
        SysUser user = new SysUser();
        user.setId(userId);
        user.setAvatar(avatarUrl);
        userMapper.updateById(user);
        
        return oldAvatar;
    }
}
