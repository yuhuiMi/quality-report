package com.envision.qualityreport.entity;

import com.envision.qualityreport.enums.RespCodeEnum;
import com.envision.qualityreport.exception.ReportException;
import lombok.AllArgsConstructor;
import lombok.Getter;

import static com.envision.qualityreport.enums.RespCodeEnum.SUCCESS;
import static com.envision.qualityreport.utils.EnvUtil.getRCEMessage;

/**
 * RespBean
 *
 * @author yangkang
 * @date 2019/7/19
 */
@AllArgsConstructor
@Getter
public class RespBean <T> {
    private String code;
    private String message;
    private T data;

    // 成功返回（取服务器语言）
    public RespBean(T dataList){
        this(dataList, null);
    }

    // 成功返回
    public RespBean(T dataList, String lang){
        this(SUCCESS.getCode()
                , getRCEMessage(SUCCESS, null, lang)
                , dataList);
    }

    // 失败返回（取服务器语言）
    public RespBean(RespCodeEnum respCodeEnum, Throwable e){
        this(respCodeEnum, e, null);
    }

    // 失败返回
    public RespBean(RespCodeEnum respCodeEnum, Throwable e, String lang){
        this(respCodeEnum.getCode()
                , getRCEMessage(respCodeEnum, e instanceof ReportException ? ((ReportException) e).getPlaceHolders() : new String[]{e.getMessage()}, lang)
                , null);
    }
}
