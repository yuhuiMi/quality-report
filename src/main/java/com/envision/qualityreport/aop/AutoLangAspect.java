package com.envision.qualityreport.aop;

import com.envision.qualityreport.aop.annotation.AutoLang;
import com.envision.qualityreport.entity.RespBean;
import com.envision.qualityreport.entity.RespData;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
/**
 * AutoLangAspect
 * 之前每个普通方法都需要String lang = request.getHeader("accept-language")获得语言，这样代码冗余。改为自定义注解进行统一处理
 *
 * @author yangkang
 * @date 2019/9/23
 */
@Aspect
@Component
@Slf4j
@Order(1)   //越小越先执行，其中doAround先执行后结束
public class AutoLangAspect {

    /**
     * 要想统一解析浏览器请求语言，controller方法上要有AutoLang注解
     */
//    @Pointcut("execution(Object com.envision.qualityreport.controller.*.*(javax.servlet.http.HttpServletRequest, ..)) && args(request, ..)")
//    @Pointcut("execution(@com.envision.qualityreport.aop.annotation.AutoLang Object com.envision.qualityreport.controller.*.*(javax.servlet.http.HttpServletRequest, ..)) && args(request, ..) && @annotation(autoLangAnnotation)")
//    @Pointcut("execution(@com.envision.qualityreport.aop.annotation.AutoLang Object com.envision.qualityreport.controller.*.*(javax.servlet.http.HttpServletRequest, ..)) && args(request, ..)")
    @Pointcut("execution(@com.envision.qualityreport.aop.annotation.AutoLang Object com.envision.qualityreport.controller.*.*(..))")
    public void autoLang(){}

    @Around("autoLang()")
    public Object doAround(ProceedingJoinPoint pjp) throws Throwable {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String lang = request.getHeader("accept-language");
        Object result = pjp.proceed();
//        Object target = pjp.getTarget();
//        MethodSignature signature = (MethodSignature) pjp.getSignature();
//        Method method = signature.getMethod();
//        boolean annotationPresent = method.isAnnotationPresent(AutoLang.class);
//        if (annotationPresent && result instanceof RespData){
//            result = new RespBean(((RespData) result).getData(), lang);
//        }
        if (result instanceof RespData){
            result = new RespBean(((RespData) result).getData(), lang);
        }
        return result;
    }
}
