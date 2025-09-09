package com.envision.qualityreport.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * RespData
 * 之前每个方法返回RespBean一直需要手动传lang参数，这样代码冗余。改为返回RespData并用自定义注解进行统一处理
 *
 * @author yangkang
 * @date 2019/9/23
 */
@AllArgsConstructor
@Getter
public class RespData <T> {
    private T data;
}
