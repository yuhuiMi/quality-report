package com.envision.qualityreport.aop;

import com.envision.qualityreport.entity.RespBean;
import com.envision.qualityreport.exception.NoNeedLogException;
import com.envision.qualityreport.exception.ParamCheckException;
import com.envision.qualityreport.exception.ReportException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import javax.servlet.http.HttpServletRequest;
import static com.envision.qualityreport.enums.RespCodeEnum.ILLEGAL_ARGUMENT;
import static com.envision.qualityreport.enums.RespCodeEnum.SYSTEM_EXCEPION;
import static com.envision.qualityreport.utils.EnvUtil.getI18NMessage;
import static com.envision.qualityreport.utils.EnvUtil.getRCEMessage;

/**
 * ExceptionHandleAdvice
 * 处理所有controller类产生的异常并返回统一格式
 *
 * @author yangkang
 * @date 2019/7/19
 */
@RestControllerAdvice
@Slf4j
public class ExceptionHandleAdvice {

    /**
     * 处理自定义异常
     * @param request
     * @param e
     * @return
     */
    @ExceptionHandler(value = ReportException.class)
    public Object handleReportException(HttpServletRequest request, ReportException e){
        String lang = request.getHeader("accept-language");
        if (!(e instanceof NoNeedLogException))
            log.error(getRCEMessage(e.getRespCodeEnum(), e.getPlaceHolders(), lang) + " : ", e);
        if (e instanceof ParamCheckException){
            e.setPlaceHolders(new String[]{getI18NMessage(((ParamCheckException) e).getExceptionKey(), lang)});
        }
        return new RespBean(e.getRespCodeEnum(), e, lang);
    }

    /**
     * 处理非法参数异常
     * @param request
     * @param e
     * @return
     */
    @ExceptionHandler(value = IllegalArgumentException.class)
    public Object handleIllegalArgException(HttpServletRequest request, Exception e){
        String lang = request.getHeader("accept-language");
        log.error("Illegal argument: ", e);
        return new RespBean(ILLEGAL_ARGUMENT, e, lang);
    }

    /**
     * 处理所有异常
     * @param request
     * @param e
     * @return
     */
    @ExceptionHandler(value = Exception.class)
    public Object handleException(HttpServletRequest request, Exception e){
        String lang = request.getHeader("accept-language");
        log.error("There's an exception: ", e);
        return new RespBean(SYSTEM_EXCEPION, e, lang);
    }
}
