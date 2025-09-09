package com.envision.qualityreport.utils;

import com.envision.qualityreport.enums.RespCodeEnum;
import com.envision.scada.DBLogin;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.Locale;

/**
 * EnvUtil
 *
 * @author yangkang
 * @date 2019/7/19
 */
@Component
@Slf4j
public class EnvUtil {

    private static MessageSource messageSource;

    @Autowired
    public void setMessageSource(MessageSource messageSource) {
        EnvUtil.messageSource = messageSource;
    }

    private static Locale servLocale;

    @PostConstruct
    public void setServLocale() {
        String lang = System.getenv("SYS_LANG");
        if ("Simplified Chinese".equals(lang))
            servLocale = Locale.SIMPLIFIED_CHINESE;
        else
            servLocale = Locale.getDefault() != null ? Locale.getDefault() : Locale.ROOT;
    }

    /**
     * 通过USCADA服务实时获取对应数据库用户的密码
     * @param userName
     * @return
     */
    public String getDatabasePW(String userName){
        String appStr = "os:" + userName;
        String encStr = uscadaEncrypt(appStr);
        String uscadaServer = System.getenv("USCADA_SERVER");
        uscadaServer = StringUtils.isEmpty(uscadaServer) ? System.getenv("DB_HOST") : uscadaServer;
        Class<DBLogin> dbLoginClass = DBLogin.class;
        String decPW = null;
        try {
            Method getCipherPassword = dbLoginClass.getDeclaredMethod("getCipherPassword", new Class[]{String.class, String.class});
            getCipherPassword.setAccessible(true);
            String encPW = (String) getCipherPassword.invoke(dbLoginClass, new String[]{uscadaServer, encStr});
            decPW = uscadaDecrypt(encPW);
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            log.error(getI18NMessage("EXPHINT.GET_USCADA_PASSWORD", null), e);
        }
        return decPW == null ? userName : decPW;
    }

    /**
     * UCADA加密
     * @param oriStr
     * @return
     */
    public String uscadaEncrypt(String oriStr){
        String key = "ZFhOallXUmhNakUw";
        String encStr = null;
        try {
            Class<?> uscadaCipher = Class.forName("com.envision.scada.Cipher");
            Method encrypt = uscadaCipher.getDeclaredMethod("encrypt", new Class[]{String.class, String.class});
            encrypt.setAccessible(true);
            encStr = (String) encrypt.invoke(uscadaCipher, new String[]{key, oriStr});
        } catch (ClassNotFoundException | NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            log.error(getI18NMessage("EXPHINT.USCADA_ENCRYPT", null), e);
        }
        return encStr;
    }

    /**
     * UCADA解密
     * @param encStr
     * @return
     */
    public String uscadaDecrypt(String encStr){
        String key = "ZFhOallXUmhNakUw";
        String decStr = null;
        try {
            Class<?> uscadaCipher = Class.forName("com.envision.scada.Cipher");
            Method decrypt = uscadaCipher.getDeclaredMethod("decrypt", new Class[]{String.class, String.class});
            decrypt.setAccessible(true);
            decStr = (String) decrypt.invoke(uscadaCipher, new String[]{key, encStr});
        } catch (ClassNotFoundException | NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
            log.error(getI18NMessage("EXPHINT.USCADA_DECRYPT", null), e);
        }
        return decStr;
    }

    /**
     * 获取 RespCodeEnum 在该 Locale 环境下的 message
     * @param respCodeEnum
     * @param placeHolders
     * @param lang
     * @return
     */
    public static String getRCEMessage(RespCodeEnum respCodeEnum, Object[] placeHolders, String lang){
        Locale locale;
        if (lang != null && lang.indexOf("zh-CN") != -1)
            locale = Locale.SIMPLIFIED_CHINESE;
        else
            locale = servLocale;
        return messageSource.getMessage("RESP."+ respCodeEnum.name()
                , placeHolders
                , respCodeEnum.name().replace("_", " ")
                , locale);
    }

    /**
     * 获取国际化的文件名
     * @param key
     * @param lang
     * @return
     */
    public static String getI18NFileName(String key, String lang){
        Locale locale;
        if (lang != null && lang.indexOf("zh-CN") != -1)
            locale = Locale.SIMPLIFIED_CHINESE;
        else
            locale = servLocale;
        return messageSource.getMessage(key
                , new DateTime().toString("yyyyMMddHHmmss").split(";")
                , key
                , locale);
    }

    /**
     * 获取在该 Locale 环境下的国际化提示
     * @param key
     * @param lang
     * @return
     */
    public static String getI18NMessage(String key, String lang){
        Locale locale;
        if (lang != null && lang.indexOf("zh-CN") != -1)
            locale = Locale.SIMPLIFIED_CHINESE;
        else
            locale = servLocale;
        return messageSource.getMessage(key
                , null
                , key
                , locale);
    }

    /**
     * 获取随机大写字母
     * @return
     */
    public static char getRandUpper(){
        return (char)(Math.random() * 26 + 'A');
    }

    /**
     * 获取任意位数（最多9位）随机数字
     * @param digit
     * @return
     */
    public static int getRandNum(int digit){
        Assert.isTrue(digit > 0 && digit < 10, "Parameter digit must be geater than 0 and less than 10");
        return (int)(Math.random() * Math.pow(10, digit));
    }

    public static Double setPrecision(Double value, int bit) {
        BigDecimal bd = new BigDecimal(value);
        return bd.setScale(bit, BigDecimal.ROUND_HALF_UP).doubleValue();
    }
}
