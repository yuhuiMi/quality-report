package com.envision.qualityreport.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * FileExportBean
 *
 * @author yangkang
 * @date 2019/7/24
 */
@AllArgsConstructor
@Getter
public class FileExportBean {
    private String saveType;
    private String fileNameKey;
    private String targetDir;
}
