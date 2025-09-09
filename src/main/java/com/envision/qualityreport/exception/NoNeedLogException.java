package com.envision.qualityreport.exception;

import com.envision.qualityreport.enums.RespCodeEnum;

/**
 * NoNeedLogException
 *
 * @author yangkang
 * @date 2019/10/12
 */
public class NoNeedLogException extends ReportException {
    public NoNeedLogException(RespCodeEnum respCodeEnum) {
        super(respCodeEnum);
    }
}
