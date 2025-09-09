package com.envision.qualityreport.entity;

import com.envision.qualityreport.enums.ExportTypeEnum;
import lombok.Getter;

import java.io.File;
import java.util.HashSet;

/**
 * GZExportBean
 *
 * @author yangkang
 * @date 2019/10/16
 */
@Getter
public class GZExportBean extends FileExportBean {
    private HashSet<File> includeFiles;

    public GZExportBean(String fileNameKey, HashSet<File> includeFiles, String targetDir) {
        super(ExportTypeEnum.GZ.getSuffix().substring(1), fileNameKey, targetDir);
        this.includeFiles = includeFiles;
    }
}
