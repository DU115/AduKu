package com.unionbiz.service.system.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.unionbiz.common.annotation.OperLog;
import com.unionbiz.service.system.entity.SysOperLog;
import com.unionbiz.service.system.mapper.SysOperLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

/**
 * 操作日志AOP切面
 * <p>拦截带有 @OperLog 注解的Controller方法，自动记录操作日志</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class LogAspect {

    private final SysOperLogMapper operLogMapper;
    private final ObjectMapper objectMapper;

    /**
     * 环绕通知：记录操作日志
     *
     * @param joinPoint 连接点
     * @return 方法执行结果
     * @throws Throwable 异常
     */
    @Around("@annotation(com.unionbiz.common.annotation.OperLog)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        // 获取方法信息
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        OperLog operLog = method.getAnnotation(OperLog.class);

        SysOperLog sysOperLog = new SysOperLog();
        sysOperLog.setModule(operLog.module());
        sysOperLog.setMethod(method.getDeclaringClass().getName() + "." + method.getName());

        // 获取请求信息
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes)
                    RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                sysOperLog.setRequestUrl(request.getRequestURI());
                sysOperLog.setRequestMethod(request.getMethod());
                sysOperLog.setOperatorIp(getClientIp(request));

                // 操作人信息由JwtFilter设置到request attribute中
                Object operatorId = request.getAttribute("operatorId");
                Object operatorName = request.getAttribute("operatorName");
                if (operatorId != null) {
                    sysOperLog.setOperatorId(Long.valueOf(operatorId.toString()));
                }
                if (operatorName != null) {
                    sysOperLog.setOperatorName(operatorName.toString());
                }
            }
        } catch (Exception e) {
            log.warn("获取请求信息失败", e);
        }

        // 记录请求参数
        try {
            Object[] args = joinPoint.getArgs();
            String params = objectMapper.writeValueAsString(args);
            sysOperLog.setRequestParams(params.length() > 2000 ? params.substring(0, 2000) : params);
        } catch (Exception e) {
            log.warn("序列化请求参数失败", e);
        }

        Object result = null;
        try {
            // 执行目标方法
            result = joinPoint.proceed();
            sysOperLog.setStatus(1); // 成功
        } catch (Throwable e) {
            sysOperLog.setStatus(0); // 失败
            sysOperLog.setErrorMsg(e.getMessage());
            throw e;
        } finally {
            // 计算耗时
            long costTime = System.currentTimeMillis() - startTime;
            sysOperLog.setCostTime(costTime);

            // 记录响应结果
            try {
                if (result != null) {
                    String resultStr = objectMapper.writeValueAsString(result);
                    sysOperLog.setResponseResult(resultStr.length() > 2000 ?
                            resultStr.substring(0, 2000) : resultStr);
                }
            } catch (Exception e) {
                log.warn("序列化响应结果失败", e);
            }

            // 异步保存日志（避免影响主业务性能）
            try {
                operLogMapper.insert(sysOperLog);
            } catch (Exception e) {
                log.error("保存操作日志失败", e);
            }
        }

        return result;
    }

    /**
     * 获取客户端真实IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.substring(0, ip.indexOf(",")).trim();
        }
        return ip;
    }
}