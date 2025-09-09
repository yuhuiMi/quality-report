package com.envision.qualityreport.aop;

import com.envision.qualityreport.entity.FileExportBean;
import com.envision.qualityreport.entity.RespBean;
import com.envision.qualityreport.exception.ReportException;
import com.envision.qualityreport.utils.FileIEUtil;
import lombok.extern.slf4j.Slf4j;
import org.aopalliance.intercept.Joinpoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import static com.envision.qualityreport.enums.RespCodeEnum.ILLEGAL_ARGUMENT;
import static com.envision.qualityreport.enums.RespCodeEnum.SYSTEM_EXCEPION;

/**
 * FileExportAspect
 *
 * @author yangkang
 * @date 2019/7/24
 */
@Aspect
@Component
@Slf4j
@Order(2)
public class FileExportAspect {

    /**
     * 针对返回对象为 FileExportBean 的方法,触发文件导出
     * 切入点为: 返回类型为 Object, 方法名 Download 结尾
     */
//    @Pointcut("execution(Object com.envision.qualityreport.controller.*.*Download(javax.servlet.http.HttpServletRequest, javax.servlet.http.HttpServletResponse, ..)) && args(request, response, ..)")
    @Pointcut("execution(Object com.envision.qualityreport.controller.*.*Download(..))")
    public void fileExport(){}

    @Around("fileExport()")
    public Object doAroud(ProceedingJoinPoint pjp) throws Throwable {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        HttpServletResponse response = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getResponse();
        String lang = request.getHeader("accept-language");
        Object result = pjp.proceed();
        if (result instanceof FileExportBean){
            FileIEUtil fileIEUtil = new FileIEUtil((FileExportBean) result, lang);
            fileIEUtil.exportFile(response);
        }
        return result;
    }
}
