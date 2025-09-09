package com.envision.qualityreport.enums;

import lombok.Getter;

/**
 * ConstantEnum
 *
 * @author yangkang
 * @date 2019/7/22
 */
@Getter
public enum ConstantEnum {
    DEFAULT_PAGE_SIZE("15");

    private String value;

    ConstantEnum(String value) {
        this.value = value;
    }
}
