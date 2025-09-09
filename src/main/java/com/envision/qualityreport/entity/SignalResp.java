package com.envision.qualityreport.entity;

import lombok.Data;

/**
 * @author hao.luo
 * @date 2021-11-16
 */
@Data
public class SignalResp {
    private Long monitorSignalNum;
    private Long theoryCollSignalNum;
    private Long realCollSignalNum;
}
