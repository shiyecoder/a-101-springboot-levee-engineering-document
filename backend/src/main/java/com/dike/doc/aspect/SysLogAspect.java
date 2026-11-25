package com.dike.doc.aspect;

import com.dike.doc.entity.SysLog;
import com.dike.doc.service.SysLogService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * 系统操作日志AOP切面
 * 拦截Controller层的登录和写操作（POST/PUT/DELETE），记录到sys_log表
 */
@Aspect
@Component
public class SysLogAspect {

    @Autowired
    private SysLogService sysLogService;

    private static final Map<String, String> OPERATION_MAP = new HashMap<>();

    static {
        OPERATION_MAP.put("POST /api/auth/login", "用户登录");
        OPERATION_MAP.put("POST /api/auth/register", "用户注册");
        OPERATION_MAP.put("POST /api/document", "新增文档");
        OPERATION_MAP.put("PUT /api/document", "修改文档");
        OPERATION_MAP.put("DELETE /api/document", "删除文档");
        OPERATION_MAP.put("POST /api/project", "新增工程");
        OPERATION_MAP.put("PUT /api/project", "修改工程");
        OPERATION_MAP.put("DELETE /api/project", "删除工程");
        OPERATION_MAP.put("POST /api/category", "新增分类");
        OPERATION_MAP.put("PUT /api/category", "修改分类");
        OPERATION_MAP.put("DELETE /api/category", "删除分类");
        OPERATION_MAP.put("POST /api/audit/audit", "审核文档");
        OPERATION_MAP.put("POST /api/system/user", "新增用户");
        OPERATION_MAP.put("PUT /api/system/user", "修改用户");
        OPERATION_MAP.put("DELETE /api/system/user", "删除用户");
        OPERATION_MAP.put("PUT /api/system/user/resetPassword", "重置密码");
        OPERATION_MAP.put("POST /api/system/role", "新增角色");
        OPERATION_MAP.put("PUT /api/system/role", "修改角色");
        OPERATION_MAP.put("DELETE /api/system/role", "删除角色");
        OPERATION_MAP.put("POST /api/system/role/assignMenus", "分配菜单权限");
        OPERATION_MAP.put("POST /api/system/menu", "新增菜单");
        OPERATION_MAP.put("PUT /api/system/menu", "修改菜单");
        OPERATION_MAP.put("DELETE /api/system/menu", "删除菜单");
        OPERATION_MAP.put("PUT /api/profile/update", "修改个人信息");
        OPERATION_MAP.put("PUT /api/profile/password", "修改密码");
        OPERATION_MAP.put("PUT /api/profile/avatar", "修改头像");
    }

    @Pointcut("execution(* com.dike.doc.controller..*(..))")
    public void controllerPointcut() {}

    @Around("controllerPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();

        try {
            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes == null) return result;

            HttpServletRequest request = attributes.getRequest();
            String httpMethod = request.getMethod();
            String uri = request.getRequestURI();

            if ("GET".equalsIgnoreCase(httpMethod)) return result;

            String operationKey = httpMethod + " " + uri.replaceAll("/\\d+$", "");
            String operation = OPERATION_MAP.get(operationKey);
            if (operation == null) return result;

            SysLog sysLog = new SysLog();
            Long userId = (Long) request.getAttribute("userId");
            String username = (String) request.getAttribute("username");
            sysLog.setUserId(userId);
            sysLog.setUsername(username != null ? username : "anonymous");
            sysLog.setOperation(operation);
            sysLog.setMethod(httpMethod + " " + uri);
            sysLog.setIp(getIpAddress(request));
            sysLog.setCreateTime(new Date());

            try {
                String queryString = request.getQueryString();
                if (queryString != null && !queryString.isEmpty()) {
                    sysLog.setParams(queryString.length() > 500 ? queryString.substring(0, 500) : queryString);
                }
            } catch (Exception ignored) {}

            sysLogService.add(sysLog);
        } catch (Exception e) {
            // 日志记录不应影响正常业务
        }

        return result;
    }

    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
