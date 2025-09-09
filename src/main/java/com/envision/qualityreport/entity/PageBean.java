package com.envision.qualityreport.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

/**
 * PageBean
 *
 * @author yangkang
 * @date 2019/7/22
 */
@Getter
@AllArgsConstructor
public class PageBean {
    private long total;
    private int total_pages;
    private int current_page;
    private List rows;
}
