package com.envision.qualityreport.entity;

import lombok.Data;

/**
 * @author hao.luo
 * @date 2021-11-16
 */
@Data
public class FacTreeNode {
    private String regionName;
    private String regionAlias;
    private String provinces;
    private Float regLatitude;
    private Float regLongitude;
    private String facAlias;
    private String facName;
    private String facType;
    private Double latitude;
    private Double longitude;
}
