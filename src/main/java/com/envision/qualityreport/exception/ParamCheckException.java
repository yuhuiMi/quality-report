package com.envision.qualityreport.exception;

import com.envision.qualityreport.enums.RespCodeEnum;
import lombok.Getter;

/**
 * ParamCheckException
 *
 * @author yangkang
 * @date 2019/9/30
 */
@Getter
public class ParamCheckException extends ReportException {
    private String exceptionKey;

    public ParamCheckException(RespCodeEnum respCodeEnum, String exceptionKey) {
        super(respCodeEnum);
        this.exceptionKey = exceptionKey;
    }
}
