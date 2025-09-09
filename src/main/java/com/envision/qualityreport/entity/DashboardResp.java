package com.envision.qualityreport.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * @author hao.luo
 * @date 2021-11-03
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class DashboardResp extends TotalDqIndex {
    private List<RegionOrFacDq> detail = new ArrayList<>(32);
    private List<TotalDqIndex> trend;

    public DashboardResp(TotalDqIndex totalDq) {
        this.setTotalDq(totalDq.getTotalDq());
        this.setTotalIntegratedRate(totalDq.getTotalIntegratedRate());
        this.setTotalCorrectness(totalDq.getTotalCorrectness());
        this.setTotalValidity(totalDq.getTotalValidity());
    }

    public DashboardResp(List<TotalDqIndex> trendData) {
        this.trend = trendData;
    }

    @EqualsAndHashCode(callSuper = true)
    @Data
    public static class RegionOrFacDq extends TotalDqIndex {
        private String name;
        private String alias;
    }
}
