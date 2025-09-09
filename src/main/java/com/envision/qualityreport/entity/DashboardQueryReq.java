package com.envision.qualityreport.entity;

import lombok.Data;

import java.util.Set;

/**
 * @author hao.luo
 * @date 2021-11-04
 */
@Data
public class DashboardQueryReq {
    private String st;
    private String et;
    private Set<String> regionList;
    private String save_type;
}
