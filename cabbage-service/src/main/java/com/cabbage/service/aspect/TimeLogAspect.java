package com.cabbage.service.aspect;

import com.alibaba.fastjson2.JSON;
import com.cabbage.service.annotation.TimeLog;
import com.cabbage.service.request.Result;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Aspect
@Component
public class TimeLogAspect {

    private static final Logger callLog = LoggerFactory.getLogger("callLog");


    @Pointcut("@annotation(com.cabbage.service.annotation.TimeLog)")
    public void timeLogPointcut() {
    }

    @Around("timeLogPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();

        // 获取方法描述：优先用注解的value，为空则用 类名.方法名
        TimeLog timeLog = signature.getMethod().getAnnotation(TimeLog.class);
        String methodName = (timeLog != null && !timeLog.value().isEmpty())
                ? timeLog.value()
                : signature.getDeclaringType().getSimpleName() + "." + signature.getName();

        // 获取方法参数
        String[] paramNames = signature.getParameterNames();
        Object[] args = joinPoint.getArgs();

        List<String> params = Arrays.stream(args).map(JSON::toJSONString).collect(Collectors.toList());

        long startTime = System.currentTimeMillis();
        boolean success = false;
        String errorMsg = null;
        Object result = null;
        try {
            result = joinPoint.proceed();

            // 判断Result.code是否成功（code=0为成功）
            if (result instanceof Result<?> r) {
                success = r.getCode() >= 0;
                if (!success) {
                    errorMsg = "code=" + r.getCode() + ", message=" + r.getMessage();
                }
            } else {
                success = true;
            }

            return result;
        } catch (Throwable e) {
            errorMsg = ExceptionUtils.getRootCauseMessage(e);
            throw e;
        } finally {
            long cost = System.currentTimeMillis() - startTime;
            if (success) {
                callLog.info("method={},ok=1,ts={},req={},res={}", methodName, cost, params, JSON.toJSONString(result));
            } else {
                callLog.warn("method={},ok=0,ts={},req={},res={}", methodName, cost, params, errorMsg);
            }
        }
    }
}
