package com.envision.qualityreport.utils;

import com.envision.qualityreport.exception.ParamCheckException;

import static com.envision.qualityreport.enums.RespCodeEnum.ILLEGAL_ARGUMENT;
import static com.envision.qualityreport.enums.RespCodeEnum.WRONG_IPV4_ADDRESS;

/**
 * ParamCheckUtil
 *
 * @author yangkang
 * @date 2019/9/30
 */
public class ParamCheckUtil {
    public static void notEmpty(Object o, String exceptionKey){
        if ((o == null) || (o instanceof String && "".equals(o)))
            throw new ParamCheckException(ILLEGAL_ARGUMENT, exceptionKey);
    }

    public static void notEmptyAnd(String exceptionKey, Object... o){
        for (Object each : o){
            if ((each != null)){
                if (each instanceof String && "".equals(each))
                    continue;
                return;
            }
        }
        throw new ParamCheckException(ILLEGAL_ARGUMENT, exceptionKey);
    }

    /**
     * IPv4地址正则校验(1~255).(0~255).(0~255).(0~255)
     * @param ipv4Address
     */
    public static void matchIPv4(String ipv4Address){
        notEmpty(ipv4Address, "EXPHINT.FAC_USCADAIP_NOTNULL");
        String ipv4Regex = "^(1\\d{2}|2[0-4]\\d|25[0-5]|[1-9]\\d|[1-9])\\."
                + "(1\\d{2}|2[0-4]\\d|25[0-5]|[1-9]\\d|\\d)\\."
                + "(1\\d{2}|2[0-4]\\d|25[0-5]|[1-9]\\d|\\d)\\."
                + "(1\\d{2}|2[0-4]\\d|25[0-5]|[1-9]\\d|\\d)$";
        if (!ipv4Address.matches(ipv4Regex))
            throw new ParamCheckException(WRONG_IPV4_ADDRESS, ipv4Address);
    }
}
