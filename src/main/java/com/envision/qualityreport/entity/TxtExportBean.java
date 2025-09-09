package com.envision.qualityreport.entity;

import lombok.Getter;

/**
 * TxtExportBean
 *
 * @author yangkang
 * @date 2019/9/29
 */
@Getter
public class TxtExportBean extends FileExportBean {
    private String txt;

    /**
     * 文本数据类
     *
     * @param saveType
     * @param fileNameKey
     * @param txt
     */
    public TxtExportBean(String saveType, String fileNameKey, String txt) {
        super(saveType, fileNameKey, null);
        this.txt = txt;
    }
}
