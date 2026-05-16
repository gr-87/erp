package com.erp.framework.aspect;

import com.erp.framework.annotation.OperationLog;
import com.erp.framework.security.LoginUser;
import com.erp.framework.security.SecurityUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * 操作日志切面
 */
@Aspect
@Component
public class OperationLogAspect {

    private static final Logger log = LoggerFactory.getLogger(OperationLogAspect.class);

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    @Around("@annotation(com.erp.framework.annotation.OperationLog)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = null;
        Throwable throwable = null;
        
        try {
            result = point.proceed();
            return result;
        } catch (Throwable e) {
            throwable = e;
            throw e;
        } finally {
            try {
                saveLog(point, startTime, throwable);
            } catch (Exception e) {
                log.error("保存操作日志失败", e);
            }
        }
    }

    private void saveLog(ProceedingJoinPoint point, long startTime, Throwable throwable) {
        try {
            MethodSignature signature = (MethodSignature) point.getSignature();
            Method method = signature.getMethod();
            OperationLog annotation = method.getAnnotation(OperationLog.class);
            
            if (annotation == null) {
                return;
            }

            // 获取请求信息
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            HttpServletRequest request = attributes != null ? attributes.getRequest() : null;

            // 获取当前用户
            Long userId = null;
            String username = null;
            try {
                LoginUser loginUser = SecurityUtils.getLoginUser();
                if (loginUser != null) {
                    userId = loginUser.getId();
                    username = loginUser.getUsername();
                }
            } catch (Exception ignored) {
            }

            // 构建日志对象 - 使用反射调用日志服务避免循环依赖
            Object logService = applicationContext.getBean("sysLogServiceImpl");
            Object logEntity = Class.forName("com.erp.system.domain.entity.SysOperationLog").getDeclaredConstructor().newInstance();
            
            // 设置日志属性
            setField(logEntity, "userId", userId);
            setField(logEntity, "username", username);
            setField(logEntity, "module", annotation.module());
            setField(logEntity, "operation", annotation.operation());
            setField(logEntity, "method", point.getSignature().getDeclaringTypeName() + "." + method.getName());
            
            // 请求参数
            try {
                Object[] args = point.getArgs();
                if (args != null && args.length > 0) {
                    String params = objectMapper.writeValueAsString(args);
                    if (params.length() > 2000) {
                        params = params.substring(0, 2000);
                    }
                    setField(logEntity, "params", params);
                }
            } catch (Exception ignored) {
            }
            
            // IP地址
            if (request != null) {
                setField(logEntity, "ip", getIpAddress(request));
            }
            
            // 操作状态
            setField(logEntity, "status", throwable == null ? 1 : 0);
            
            // 错误信息
            if (throwable != null) {
                String errorMsg = throwable.getMessage();
                if (errorMsg != null && errorMsg.length() > 2000) {
                    errorMsg = errorMsg.substring(0, 2000);
                }
                setField(logEntity, "errorMsg", errorMsg);
            }
            
            setField(logEntity, "operationTime", LocalDateTime.now());

            // 异步保存日志
            Method saveMethod = logService.getClass().getMethod("saveOperationLog", logEntity.getClass());
            saveMethod.invoke(logService, logEntity);
            
        } catch (Exception e) {
            log.error("记录操作日志异常", e);
        }
    }

    private void setField(Object obj, String fieldName, Object value) {
        try {
            Method setter = obj.getClass().getMethod("set" + capitalize(fieldName), value != null ? value.getClass() : Object.class);
            setter.invoke(obj, value);
        } catch (Exception e) {
            // 尝试基本类型
            try {
                if (value instanceof Integer) {
                    Method setter = obj.getClass().getMethod("set" + capitalize(fieldName), Integer.class);
                    setter.invoke(obj, value);
                } else if (value instanceof Long) {
                    Method setter = obj.getClass().getMethod("set" + capitalize(fieldName), Long.class);
                    setter.invoke(obj, value);
                }
            } catch (Exception ignored) {
            }
        }
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return Character.toUpperCase(str.charAt(0)) + str.substring(1);
    }

    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理时取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
