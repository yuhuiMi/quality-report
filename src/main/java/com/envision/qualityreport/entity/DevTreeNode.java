package com.envision.qualityreport.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author hao.luo
 * @date 2021-11-16
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class DevTreeNode extends FacTreeNode{
    private String devName;
    private String devAlias;
}
