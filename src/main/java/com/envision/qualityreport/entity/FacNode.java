package com.envision.qualityreport.entity;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author hao.luo
 * @date 2021-11-16
 */
@Data
public class FacNode {
    private String facAlias;
    private String facName;
    private String facType;
    private Double latitude;
    private Double longitude;
    private List<DevNode> dev;

    public FacNode() {
    }

    public FacNode(FacTreeNode facTreeNode) {
        this.facAlias = facTreeNode.getFacAlias();
        this.facName = facTreeNode.getFacName();
        this.facType = facTreeNode.getFacType();
        this.latitude = facTreeNode.getLatitude();
        this.longitude = facTreeNode.getLongitude();
        this.dev = new ArrayList<>();
    }
}
