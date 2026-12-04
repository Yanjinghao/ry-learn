package com.sky.aspect;

import com.sky.annotation.AutoFill;
import com.sky.constant.AutoFillConstant;
import com.sky.context.BaseContext;
import com.sky.enumeration.OperationType;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

// 切面，用于自动填充公共字段

@Aspect
@Component
@Slf4j
public class AutoFillAspect {

    @Pointcut("execution(* com.sky.mapper.*.*(..)) && @annotation(autoFill)")
    public void autoFillPointCut(AutoFill autoFill) {
    }

    @Before("autoFillPointCut(autoFill)")
    public void autoFill(JoinPoint joinPoint, AutoFill autoFill) {
        Object entity = joinPoint.getArgs()[0];
        LocalDateTime now = LocalDateTime.now();
        Long currentId = BaseContext.getCurrentId();

        if (autoFill.value() == OperationType.INSERT) {
            invoke(entity, AutoFillConstant.SET_CREATE_TIME, LocalDateTime.class, now);
            invoke(entity, AutoFillConstant.SET_CREATE_USER, Long.class, currentId);
        }
        invoke(entity, AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class, now);
        invoke(entity, AutoFillConstant.SET_UPDATE_USER, Long.class, currentId);
    }

    private void invoke(Object entity, String methodName, Class<?> paramType, Object value) {
        try {
            Method method = entity.getClass().getDeclaredMethod(methodName, paramType);
            method.invoke(entity, value);
        } catch (Exception e) {
            log.warn("公共字段填充跳过：{}", methodName);
        }
    }
}