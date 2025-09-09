package com.envision.qualityreport.entity;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author hao.luo
 * @date 2021-11-03
 */
@Data
public class RegionNode {
    private String regionName;
    private String regionAlias;
    private Float latitude;
    private Float longitude;
    private String provinces;
    private List<FacNode> sites;

    public RegionNode() {
    }

    public RegionNode(FacTreeNode facTreeNode) {
        this.regionAlias = facTreeNode.getRegionAlias();
        this.regionName = facTreeNode.getRegionName();
        this.latitude = facTreeNode.getRegLatitude();
        this.longitude = facTreeNode.getRegLongitude();
        this.provinces = facTreeNode.getProvinces();
        this.sites = new ArrayList<>();
        sites.add(new FacNode(facTreeNode));
    }
}
