package com.envision.qualityreport.aop.annotation;

import java.lang.annotation.*;

/**
 * AutoLang
 * 标记需要自动解析浏览器请求的语言
 *
 * @author yangkang
 * @date 2019/9/23
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface AutoLang {
}
