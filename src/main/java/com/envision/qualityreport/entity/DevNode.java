package com.envision.qualityreport.entity;

import lombok.Data;

/**
 * @author hao.luo
 * @date 2021-11-16
 */
@Data
public class DevNode {
    private String devName;
    private String devAlias;

    public DevNode() {
    }

    public DevNode(String devAlias, String devName) {
        this.devAlias = devAlias;
        this.devName = devName;
    }
}
