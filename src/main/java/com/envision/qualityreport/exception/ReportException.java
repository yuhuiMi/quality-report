package com.envision.qualityreport.exception;

import com.envision.qualityreport.enums.RespCodeEnum;
import lombok.Getter;
import lombok.Setter;

/**
 * ReportException
 *
 * @author yangkang
 * @date 2019/7/19
 */
@Getter
@Setter
public class ReportException extends RuntimeException{
    private RespCodeEnum respCodeEnum;
    private Object[] placeHolders;

    public ReportException(RespCodeEnum respCodeEnum) {
        super(respCodeEnum.name());
        this.respCodeEnum = respCodeEnum;
    }

    public ReportException(RespCodeEnum respCodeEnum, Object[] placeHolders) {
        super(respCodeEnum.name());
        this.respCodeEnum = respCodeEnum;
        this.placeHolders = placeHolders;
    }
}
