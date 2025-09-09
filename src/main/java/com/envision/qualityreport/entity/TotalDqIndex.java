package com.envision.qualityreport.entity;

import lombok.Data;

/**
 * @author hao.luo
 * @date 2021-11-03
 */
@Data
public class TotalDqIndex {
    private Double totalDq;
    private Double totalIntegratedRate;
    private Double totalCorrectness;
    private Double totalValidity;
    private String occurTime;
}
