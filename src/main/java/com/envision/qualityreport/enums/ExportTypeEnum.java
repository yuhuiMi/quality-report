package com.envision.qualityreport.enums;

import com.envision.qualityreport.entity.FileExportBean;
import com.envision.qualityreport.exception.ReportException;
import com.envision.qualityreport.utils.io.*;
import lombok.Getter;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

import static com.envision.qualityreport.enums.RespCodeEnum.NOTSUPPORT_EXPORTTYPE;

/**
 * ExportTypeEnum
 *
 * @author yangkang
 * @date 2019/9/30
 */
@Getter
public enum ExportTypeEnum {
    XLS(".xls", ExcelIE.class.getName()),
    XLSX(".xlsx", ExcelIE.class.getName()),
    CSV(".csv", CsvIE.class.getName()),
    TXT(".txt", TxtIE.class.getName()),
    TXT1(".log", TxtIE.class.getName()),
    SEVENZ(".7z", SevenZIE.class.getName()),
    GZ(".tar.gz", GZIE.class.getName()),
    TAR(".tar", TarIE.class.getName());

    private String suffix;
    private String className;

    ExportTypeEnum(String suffix, String className) {
        this.suffix = suffix;
        this.className = className;
    }

    public static FileIE geneFileIE(FileExportBean fileExportBean) throws ClassNotFoundException, NoSuchMethodException, IllegalAccessException, InvocationTargetException, InstantiationException {
        for (ExportTypeEnum oneEnum : ExportTypeEnum.values()){
            if (oneEnum.suffix.equals("." + fileExportBean.getSaveType())){
                Class clazz = Class.forName(oneEnum.className);
                Constructor constructor = clazz.getConstructor(fileExportBean.getClass());
                return (FileIE) constructor.newInstance(fileExportBean);
            }
        }
        throw new ReportException(NOTSUPPORT_EXPORTTYPE, new String[]{fileExportBean.getSaveType()});
    }

    public static FileIE geneFileIE(String suffix) throws ClassNotFoundException, IllegalAccessException, InstantiationException {
        for (ExportTypeEnum oneEnum : ExportTypeEnum.values()){
            if (oneEnum.suffix.equals(suffix)){
                Class clazz = Class.forName(oneEnum.className);
                return (FileIE) clazz.newInstance();
            }
        }
        throw new ReportException(NOTSUPPORT_EXPORTTYPE, new String[]{suffix.substring(1)});
    }
}
