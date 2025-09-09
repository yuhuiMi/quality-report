package com.envision.qualityreport.entity;

import lombok.Data;

/**
 * @author hao.luo
 * @date 2021-11-03
 */
@Data
public class ErrData {
    private String occurTime;
    private String alias;
    private String name;
    private Long dataLossNum = 0L;
    private Long dataDeadNum = 0L;
    private Long integrityNum = 0L;
    private Long kwh2ErrNum = 0L;
    private Long apdErrNum = 0L;
    private Long stateErrNum = 0L;
    private Long correctTotal = 0L;
    private Long dataOverNum = 0L;

    public Long getIntegrityTotal() {
        return integrityNum + dataLossNum + dataDeadNum;
    }

    public Long getInCorrectTotal() {
        return kwh2ErrNum + apdErrNum + stateErrNum;
    }
}
