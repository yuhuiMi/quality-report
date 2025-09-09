package com.envision.qualityreport.entity;

import com.envision.qualityreport.enums.ExportTypeEnum;
import lombok.Getter;

import java.io.File;
import java.util.HashSet;

/**
 * SevenZExportBean
 *
 * @author yangkang
 * @date 2019/9/29
 */
@Getter
public class SevenZExportBean extends FileExportBean {
    private HashSet<File> includeFiles;

    /**
     * 构造器一
     *
     * @param saveType
     * @param fileNameKey
     * @param includeFiles
     */
    public SevenZExportBean(String saveType, String fileNameKey, HashSet<File> includeFiles) {
        super(saveType, fileNameKey, null);
        this.includeFiles = includeFiles;
    }

    /**
     * 构造器二
     *
     * @param fileNameKey
     * @param includeFiles
     * @param targetDir
     */
    public SevenZExportBean(String fileNameKey, HashSet<File> includeFiles, String targetDir) {
        super(ExportTypeEnum.SEVENZ.getSuffix().substring(1), fileNameKey, targetDir);
        this.includeFiles = includeFiles;
    }
}
