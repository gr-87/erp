package com.erp.framework.security;

import cn.hutool.core.util.StrUtil;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * JWT 认证过滤器
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String TOKEN_PREFIX = "Bearer ";
    private static final String TOKEN_HEADER = "Authorization";
    private static final String TOKEN_BLACKLIST_PREFIX = "token:blacklist:";

    private final JwtTokenProvider jwtTokenProvider;
    private final StringRedisTemplate redisTemplate;

    public JwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider, StringRedisTemplate redisTemplate) {
        this.jwtTokenProvider = jwtTokenProvider;
        this.redisTemplate = redisTemplate;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = resolveToken(request);
        
        if (StrUtil.isNotBlank(token) && jwtTokenProvider.validateToken(token)) {
            // 检查 Token 是否在黑名单中
            if (Boolean.TRUE.equals(redisTemplate.hasKey(TOKEN_BLACKLIST_PREFIX + token))) {
                filterChain.doFilter(request, response);
                return;
            }
            
            try {
                Claims claims = jwtTokenProvider.parseToken(token);
                Long userId = Long.parseLong(claims.getSubject());
                String username = claims.get("username", String.class);
                Long deptId = claims.get("deptId", Long.class);
                List<String> permissions = claims.get("permissions", List.class);
                List<String> roles = claims.get("roles", List.class);

                LoginUser loginUser = new LoginUser();
                loginUser.setId(userId);
                loginUser.setUsername(username);
                loginUser.setDeptId(deptId);
                loginUser.setRoles(roles);
                loginUser.setStatus(1);

                // 创建可变的权限列表
                List<String> allPermissionsList = permissions != null ? new ArrayList<>(permissions) : new ArrayList<>();
                
                // 权限注入逻辑：根据角色自动补全权限，增强系统健壮性
                boolean isAdmin = allPermissionsList.contains("*:*:*") || 
                                 (roles != null && roles.stream().anyMatch(role -> "admin".equalsIgnoreCase(role)));
                
                if (isAdmin) {
                    if (!allPermissionsList.contains("*:*:*")) {
                        allPermissionsList.add("*:*:*");
                    }
                    injectPermissions(allPermissionsList, "admin");
                } else if (roles != null) {
                    if (roles.stream().anyMatch(role -> "salesman".equalsIgnoreCase(role) || "SALES".equalsIgnoreCase(role))) {
                        injectPermissions(allPermissionsList, "salesman");
                    }
                    if (roles.stream().anyMatch(role -> "purchaser".equalsIgnoreCase(role) || "PURCHASE".equalsIgnoreCase(role))) {
                        injectPermissions(allPermissionsList, "purchaser");
                    }
                }

                loginUser.setPermissions(allPermissionsList);

                List<SimpleGrantedAuthority> authorities = allPermissionsList.stream()
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList());
                
                // 将角色也加入到权限列表中 (增加 ROLE_ 前缀)
                if (roles != null) {
                    for (String role : roles) {
                        authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
                    }
                }

                UsernamePasswordAuthenticationToken authentication = 
                        new UsernamePasswordAuthenticationToken(loginUser, null, authorities);
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (Exception e) {
                logger.error("JWT Token 解析失败", e);
            }
        }
        
        filterChain.doFilter(request, response);
    }

    private void injectPermissions(List<String> list, String roleType) {
        List<String> perms = new ArrayList<>();
        if ("admin".equals(roleType)) {
            perms.addAll(List.of(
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
        } else if ("salesman".equals(roleType)) {
            perms.addAll(List.of(
                "base:category:list", "base:goods:list", "base:customer:list", "base:warehouse:list", "base:unit:list",
                "sale:quotation:list", "sale:quotation:add", "sale:quotation:edit",
                "sale:order:list", "sale:order:add", "sale:order:edit",
                "sale:delivery:list", "sale:return:list",
                "pos:sale:list", "pos:sale:add", "pos:sale:edit", "pos:sale:detail",
                "pos:shift:list", "pos:shift:start", "pos:shift:end",
                "wms:stock:list", "wms:stockflow:list"
            ));
        } else if ("purchaser".equals(roleType)) {
            perms.addAll(List.of(
                "base:category:list", "base:goods:list", "base:goods:add", "base:goods:edit",
                "base:supplier:list", "base:supplier:add", "base:supplier:edit",
                "base:warehouse:list", "base:unit:list",
                "pur:request:list", "pur:request:add", "pur:request:edit", "pur:request:delete",
                "pur:order:list", "pur:order:add", "pur:order:edit", "pur:order:delete",
                "pur:receipt:list", "pur:receipt:add", "pur:return:list", "pur:return:add",
                "wms:stock:list", "wms:stockflow:list"
            ));
        }
        
        for (String p : perms) {
            if (!list.contains(p)) {
                list.add(p);
            }
        }
    }

    private String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader(TOKEN_HEADER);
        if (StrUtil.isNotBlank(bearerToken) && bearerToken.startsWith(TOKEN_PREFIX)) {
            return bearerToken.substring(TOKEN_PREFIX.length());
        }
        return null;
    }
}
