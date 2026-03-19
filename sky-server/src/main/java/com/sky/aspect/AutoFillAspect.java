package com.sky.aspect;

import com.sky.ano.AutoFill;
import com.sky.constant.AutoFillConstant;
import com.sky.context.BaseContext;
import com.sky.enumeration.OperationType;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDateTime;

@Slf4j
@Aspect
@Component
public class AutoFillAspect {

    @Pointcut("execution(* com.sky.mapper.*.*(..)) && @annotation(com.sky.ano.AutoFill)")
    public void autoFillPointCut(){};

    @Before("autoFillPointCut()")
    public void BeforeExecute(JoinPoint joinPoint) {
        log.info("公共字段填充执行了……");
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        AutoFill autoFill = signature.getMethod().getAnnotation(AutoFill.class);

        // 拿参
        Object[] args = joinPoint.getArgs();
        if(args == null || args.length == 0)return;

        Object arg = args[0];

        // 设置传入方法的实参
        LocalDateTime localDateTime = LocalDateTime.now();
        Long userId = BaseContext.getCurrentId();

        try {
            if (autoFill.value() == OperationType.INSERT) {

                Method setCreateTime = arg.getClass().getDeclaredMethod(AutoFillConstant.SET_CREATE_TIME, LocalDateTime.class);
                Method setCreateUser = arg.getClass().getMethod(AutoFillConstant.SET_CREATE_USER, Long.class);
                Method setUpdateTime = arg.getClass().getMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);
                Method setUpdateUser = arg.getClass().getMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);
                    setCreateTime.setAccessible(true);// 强行闯入
                setCreateTime.invoke(arg, localDateTime);
                setCreateUser.invoke(arg, userId);
                setUpdateTime.invoke(arg, localDateTime);
                setUpdateUser.invoke(arg, userId);
            } else if (autoFill.value() == OperationType.UPDATE) {
                Method setUpdateTime = arg.getClass().getMethod(AutoFillConstant.SET_UPDATE_TIME, LocalDateTime.class);
                Method setUpdateUser = arg.getClass().getMethod(AutoFillConstant.SET_UPDATE_USER, Long.class);

                setUpdateTime.invoke(arg, localDateTime);
                setUpdateUser.invoke(arg, userId);

            }
        } catch (Exception e) {
            throw new RuntimeException(e);


        }
    }
}
