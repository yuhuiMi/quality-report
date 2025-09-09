package com.envision.qualityreport.entity;

import lombok.Data;

import java.util.List;

/**
 * @author hao.luo
 * @date 2021-11-04
 */
@Data
public class DashboardQueryResp {
    private String regionName;
    private String regionAlias;
    private List<TotalDqIndex> data;
}
