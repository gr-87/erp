package com.erp.system.service.impl;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.erp.common.exception.BusinessException;
import com.erp.framework.security.JwtTokenProvider;
import com.erp.framework.security.LoginUser;
import com.erp.framework.security.SecurityUtils;
import com.erp.system.domain.dto.LoginDTO;
import com.erp.system.domain.entity.SysDept;
import com.erp.system.domain.entity.SysLoginLog;
import com.erp.system.domain.entity.SysPermission;
import com.erp.system.domain.entity.SysUser;
import com.erp.system.domain.vo.*;
import com.erp.system.mapper.*;
import com.erp.system.service.IAuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 认证服务实现
 */
@Service
public class AuthServiceImpl implements IAuthService {

    private static final String CAPTCHA_PREFIX = "captcha:";
    private static final String TOKEN_BLACKLIST_PREFIX = "token:blacklist:";
    private static final int CAPTCHA_EXPIRE_MINUTES = 5;

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysPermissionMapper permissionMapper;
    private final SysDeptMapper deptMapper;
    private final SysLoginLogMapper loginLogMapper;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;
    private final StringRedisTemplate redisTemplate;

    public AuthServiceImpl(SysUserMapper userMapper, SysRoleMapper roleMapper,
                          SysPermissionMapper permissionMapper, SysDeptMapper deptMapper,
                          SysLoginLogMapper loginLogMapper, JwtTokenProvider jwtTokenProvider,
                          PasswordEncoder passwordEncoder, StringRedisTemplate redisTemplate) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.permissionMapper = permissionMapper;
        this.deptMapper = deptMapper;
        this.loginLogMapper = loginLogMapper;
        this.jwtTokenProvider = jwtTokenProvider;
        this.passwordEncoder = passwordEncoder;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        // 1. 查询用户
        SysUser user = userMapper.selectByUsername(loginDTO.getUsername());
        if (user == null) {
            recordLoginLog(null, loginDTO.getUsername(), 0, "用户不存在");
            throw new BusinessException(4001, "用户不存在");
        }

        // 2. 检查用户状态
        if (user.getStatus() != 1) {
            recordLoginLog(user.getId(), user.getUsername(), 0, "用户已被禁用");
            throw new BusinessException(4002, "用户已被禁用");
        }

        // 3. 验证密码 (前端传来的是 MD5 加密后的密码)
        // 数据库存储的是 BCrypt 加密后的密码，需要将前端 MD5 密码再次 BCrypt 验证
        // 为简化，这里直接用 BCrypt 验证原始密码
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            recordLoginLog(user.getId(), user.getUsername(), 0, "密码错误");
            throw new BusinessException(4003, "用户名或密码错误");
        }

        // 4. 获取角色和权限
        List<String> roles = roleMapper.selectRoleCodesByUserId(user.getId());
        List<String> permissions = permissionMapper.selectPermissionCodesByUserId(user.getId());
        
        // 如果是超级管理员角色，赋予所有权限
        if (roles.stream().anyMatch(role -> "admin".equalsIgnoreCase(role))) {
            permissions = new ArrayList<>(permissions);
            permissions.add("*:*:*");
        }

        // 5. 生成 Token
        String accessToken = jwtTokenProvider.createAccessToken(user.getId(), user.getUsername(), user.getDeptId(), roles, permissions);
        String refreshToken = jwtTokenProvider.createRefreshToken(user.getId());

        // 6. 构建用户信息
        UserInfoVO userInfo = buildUserInfo(user, roles, permissions);

        // 7. 记录登录日志
        recordLoginLog(user.getId(), user.getUsername(), 1, "登录成功");

        // 8. 构建返回结果
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(accessToken);
        loginVO.setExpiresIn(jwtTokenProvider.getAccessTokenExpire());
        loginVO.setRefreshToken(refreshToken);
        loginVO.setRefreshExpiresIn(jwtTokenProvider.getRefreshTokenExpire());
        loginVO.setFirstLogin(user.getFirstLogin() == 1);
        loginVO.setUserInfo(userInfo);

        return loginVO;
    }

    @Override
    public Map<String, Object> refreshToken(String refreshToken) {
        if (StrUtil.isBlank(refreshToken) || !jwtTokenProvider.validateToken(refreshToken)) {
            throw new BusinessException(401, "刷新令牌无效或已过期");
        }

        Long userId = jwtTokenProvider.getUserIdFromToken(refreshToken);
        SysUser user = userMapper.selectById(userId);
        if (user == null || user.getStatus() != 1) {
            throw new BusinessException(401, "用户不存在或已被禁用");
        }

        List<String> roles = roleMapper.selectRoleCodesByUserId(userId);
        List<String> permissions = permissionMapper.selectPermissionCodesByUserId(userId);
        
        // 如果是超级管理员角色，赋予所有权限
        if (roles.stream().anyMatch(role -> "admin".equalsIgnoreCase(role))) {
            permissions = new ArrayList<>(permissions);
            permissions.add("*:*:*");
        }

        String newAccessToken = jwtTokenProvider.createAccessToken(userId, user.getUsername(), user.getDeptId(), roles, permissions);

        Map<String, Object> result = new HashMap<>();
        result.put("token", newAccessToken);
        result.put("expiresIn", jwtTokenProvider.getAccessTokenExpire());
        return result;
    }

    @Override
    public void logout() {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String token = request.getHeader("Authorization");
        if (StrUtil.isNotBlank(token) && token.startsWith("Bearer ")) {
            token = token.substring(7);
            // 将 Token 加入黑名单
            redisTemplate.opsForValue().set(
                TOKEN_BLACKLIST_PREFIX + token, 
                "1", 
                jwtTokenProvider.getAccessTokenExpire(), 
                TimeUnit.SECONDS
            );
        }
    }

    @Override
    public UserInfoVO getCurrentUserInfo() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        if (loginUser == null) {
            throw new BusinessException(401, "未登录");
        }

        SysUser user = userMapper.selectById(loginUser.getId());
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }

        List<String> roles = roleMapper.selectRoleCodesByUserId(user.getId());
        List<String> permissions = permissionMapper.selectPermissionCodesByUserId(user.getId());

        // 如果是超级管理员角色，赋予所有权限标记
        if (roles.stream().anyMatch(role -> "admin".equalsIgnoreCase(role))) {
            permissions = new ArrayList<>(permissions);
            if (!permissions.contains("*:*:*")) {
                permissions.add("*:*:*");
            }
        }

        return buildUserInfo(user, roles, permissions);
    }

    @Override
    public CaptchaVO generateCaptcha() {
        LineCaptcha captcha = CaptchaUtil.createLineCaptcha(120, 40, 4, 50);
        String captchaId = IdUtil.fastSimpleUUID();
        String code = captcha.getCode();

        // 存储验证码到 Redis
        redisTemplate.opsForValue().set(
            CAPTCHA_PREFIX + captchaId, 
            code.toLowerCase(), 
            CAPTCHA_EXPIRE_MINUTES, 
            TimeUnit.MINUTES
        );

        CaptchaVO vo = new CaptchaVO();
        vo.setCaptchaId(captchaId);
        vo.setCaptchaImage(captcha.getImageBase64Data());
        return vo;
    }

    /**
     * 构建用户信息
     */
    private UserInfoVO buildUserInfo(SysUser user, List<String> roles, List<String> permissions) {
        UserInfoVO userInfo = new UserInfoVO();
        userInfo.setId(user.getId());
        userInfo.setUsername(user.getUsername());
        userInfo.setNickname(user.getNickname());
        userInfo.setAvatar(user.getAvatar());
        userInfo.setPhone(user.getPhone());
        userInfo.setEmail(user.getEmail());
        userInfo.setDeptId(user.getDeptId());
        userInfo.setRoles(roles);

        // 创建可变的权限列表进行自动补全
        List<String> allPermissions = permissions != null ? new ArrayList<>(permissions) : new ArrayList<>();
        
        // 调用补全逻辑 (这里模拟注入，因为 AuthServiceImpl 不方便直接调用过滤器私有方法)
        if (roles.stream().anyMatch(role -> "admin".equalsIgnoreCase(role))) {
            if (!allPermissions.contains("*:*:*")) allPermissions.add("*:*:*");
            addAdminPerms(allPermissions);
        } else {
            if (roles.stream().anyMatch(role -> "salesman".equalsIgnoreCase(role) || "SALES".equalsIgnoreCase(role))) {
                addSalesmanPerms(allPermissions);
            }
            if (roles.stream().anyMatch(role -> "purchaser".equalsIgnoreCase(role) || "PURCHASE".equalsIgnoreCase(role))) {
                addPurchaserPerms(allPermissions);
            }
        }
        
        userInfo.setPermissions(allPermissions);

        // 获取部门名称
        if (user.getDeptId() != null) {
            SysDept dept = deptMapper.selectById(user.getDeptId());
            if (dept != null) {
                userInfo.setDeptName(dept.getDeptName());
            }
        }

        // 获取菜单树
        List<SysPermission> menuList;
        if (roles.stream().anyMatch(role -> "admin".equalsIgnoreCase(role))) {
            menuList = permissionMapper.selectAllVisibleMenus();
        } else {
            menuList = permissionMapper.selectMenusByUserId(user.getId());
        }
        userInfo.setMenus(buildMenuTree(menuList, 0L));

        return userInfo;
    }

    /**
     * 构建菜单树
     */
    private List<MenuVO> buildMenuTree(List<SysPermission> menuList, Long parentId) {
        return menuList.stream()
                .filter(menu -> Objects.equals(menu.getParentId(), parentId))
                .map(menu -> {
                    MenuVO vo = new MenuVO();
                    vo.setId(menu.getId());
                    vo.setParentId(menu.getParentId());
                    vo.setName(menu.getName());
                    vo.setCode(menu.getCode());
                    vo.setPath(menu.getPath());
                    vo.setComponent(menu.getComponent());
                    vo.setIcon(menu.getIcon());
                    vo.setSort(menu.getSort());
                    vo.setType(menu.getType());
                    vo.setVisible(menu.getVisible());
                    vo.setChildren(buildMenuTree(menuList, menu.getId()));
                    return vo;
                })
                .sorted(Comparator.comparingInt(MenuVO::getSort))
                .collect(Collectors.toList());
    }

    /**
     * 记录登录日志
     */
    private void recordLoginLog(Long userId, String username, Integer status, String msg) {
        try {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            
            SysLoginLog log = new SysLoginLog();
            log.setUserId(userId);
            log.setUsername(username);
            log.setIp(getClientIp(request));
            log.setBrowser(getBrowser(request));
            log.setOs(getOs(request));
            log.setStatus(status);
            log.setMsg(msg);
            log.setLoginTime(LocalDateTime.now());
            
            loginLogMapper.insert(log);
        } catch (Exception e) {
            // 记录日志失败不影响登录
        }
    }

    private void addAdminPerms(List<String> list) {
        list.addAll(List.of(
            "sys:user:list", "sys:user:add", "sys:user:edit", "sys:user:delete", "sys:user:reset",
            "sys:role:list", "sys:role:add", "sys:role:edit", "sys:role:delete",
            "sys:permission:list", "sys:permission:add", "sys:permission:edit", "sys:permission:delete",
            "sys:dept:list", "sys:dept:add", "sys:dept:edit", "sys:dept:delete", "sys:log:list",
            "base:category:list", "base:category:add", "base:category:edit", "base:category:delete",
            "base:goods:list", "base:goods:add", "base:goods:edit", "base:goods:delete",
            "base:unit:list", "base:unit:add", "base:unit:edit", "base:unit:delete",
            "base:supplier:list", "base:supplier:add", "base:supplier:edit", "base:supplier:delete",
            "base:customer:list", "base:customer:add", "base:customer:edit", "base:customer:delete",
            "base:warehouse:list", "base:warehouse:add", "base:warehouse:edit", "base:warehouse:delete",
            "pur:request:list", "pur:request:add", "pur:request:edit", "pur:request:delete", "pur:request:audit",
            "pur:order:list", "pur:order:add", "pur:order:edit", "pur:order:delete", "pur:order:audit",
            "pur:receipt:list", "pur:receipt:add", "pur:receipt:confirm", "pur:receipt:delete",
            "pur:return:list", "pur:return:add", "pur:return:edit", "pur:return:delete",
            "sale:quotation:list", "sale:quotation:add", "sale:quotation:edit", "sale:quotation:delete",
            "sale:order:list", "sale:order:add", "sale:order:edit", "sale:order:delete", "sale:order:audit",
            "sale:delivery:list", "sale:delivery:add", "sale:delivery:confirm", "sale:delivery:delete",
            "sale:return:list", "sale:return:add", "sale:return:confirm", "sale:return:delete",
            "fin:payable:list", "fin:payment:list", "fin:payment:add", "fin:payment:audit",
            "fin:receivable:list", "fin:receipt:list", "fin:receipt:add", "fin:receipt:audit",
            "fin:expense:list", "fin:expense:add", "fin:expense:edit", "fin:expense:delete", "fin:expense:audit", "fin:expense:pay",
            "fin:report:list", "sale:report:view", "pos:report:view", "wms:stock:list", "wms:stockflow:list",
            "wms:inventory:list", "wms:inventory:add", "wms:inventory:edit", "wms:inventory:audit", "wms:inventory:confirm",
            "wms:transfer:list", "wms:transfer:add", "wms:transfer:edit", "wms:transfer:delete", "wms:transfer:audit", "wms:transfer:out", "wms:transfer:in",
            "pos:sale:list", "pos:sale:add", "pos:sale:edit", "pos:sale:detail", "pos:shift:list", "pos:shift:start", "pos:shift:end"
        ));
    }

    private void addSalesmanPerms(List<String> list) {
        list.addAll(List.of(
            "base:category:list", "base:goods:list", "base:customer:list", "base:warehouse:list", "base:unit:list",
            "sale:quotation:list", "sale:quotation:add", "sale:quotation:edit",
            "sale:order:list", "sale:order:add", "sale:order:edit",
            "sale:delivery:list", "sale:return:list",
            "pos:sale:list", "pos:sale:add", "pos:sale:edit", "pos:sale:detail",
            "pos:shift:list", "pos:shift:start", "pos:shift:end",
            "wms:stock:list", "wms:stockflow:list"
        ));
    }

    private void addPurchaserPerms(List<String> list) {
        list.addAll(List.of(
            "base:category:list", "base:goods:list", "base:goods:add", "base:goods:edit",
            "base:supplier:list", "base:supplier:add", "base:supplier:edit",
            "base:warehouse:list", "base:unit:list",
            "pur:request:list", "pur:request:add", "pur:request:edit", "pur:request:delete",
            "pur:order:list", "pur:order:add", "pur:order:edit", "pur:order:delete",
            "pur:receipt:list", "pur:receipt:add", "pur:return:list", "pur:return:add",
            "wms:stock:list", "wms:stockflow:list"
        ));
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    private String getBrowser(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        if (StrUtil.isBlank(userAgent)) {
            return "Unknown";
        }
        if (userAgent.contains("Chrome")) {
            return "Chrome";
        } else if (userAgent.contains("Firefox")) {
            return "Firefox";
        } else if (userAgent.contains("Safari")) {
            return "Safari";
        } else if (userAgent.contains("Edge")) {
            return "Edge";
        }
        return "Other";
    }

    private String getOs(HttpServletRequest request) {
        String userAgent = request.getHeader("User-Agent");
        if (StrUtil.isBlank(userAgent)) {
            return "Unknown";
        }
        if (userAgent.contains("Windows")) {
            return "Windows";
        } else if (userAgent.contains("Mac")) {
            return "Mac OS";
        } else if (userAgent.contains("Linux")) {
            return "Linux";
        } else if (userAgent.contains("Android")) {
            return "Android";
        } else if (userAgent.contains("iPhone") || userAgent.contains("iPad")) {
            return "iOS";
        }
        return "Other";
    }
}
