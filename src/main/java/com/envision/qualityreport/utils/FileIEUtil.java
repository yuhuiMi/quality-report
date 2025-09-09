package com.envision.qualityreport.utils;

import com.alibaba.excel.support.ExcelTypeEnum;
import com.envision.qualityreport.entity.FileExportBean;
import com.envision.qualityreport.enums.ConstantEnum;
import com.envision.qualityreport.enums.ExportTypeEnum;
import com.envision.qualityreport.exception.ReportException;
import com.envision.qualityreport.utils.io.CsvIE;
import com.envision.qualityreport.utils.io.ExcelIE;
import com.envision.qualityreport.utils.io.FileIE;
import com.envision.qualityreport.utils.io.TxtIE;
import lombok.Cleanup;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.net.URLEncoder;

import static com.envision.qualityreport.enums.RespCodeEnum.NOTSUPPORT_IMPORTTYPE;
import static com.envision.qualityreport.utils.EnvUtil.getI18NFileName;

/**
 * FileIEUtil
 * 文件导入import、导出export工具
 *
 * @author yangkang
 * @date 2019/7/23
 */
public class FileIEUtil {
    private FileIE fileIE;
    private String fileName;
    private String suffix;

    public FileIEUtil(FileExportBean fileExportBean, String lang) throws ClassNotFoundException, NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
        fileName = getI18NFileName(fileExportBean.getFileNameKey(), lang);
        fileIE = ExportTypeEnum.geneFileIE(fileExportBean);
        suffix = "." + fileExportBean.getSaveType();
    }

    public FileIEUtil(String suffix) throws IllegalAccessException, InstantiationException, ClassNotFoundException {
        fileIE = ExportTypeEnum.geneFileIE(suffix);
        this.suffix = suffix;
    }

    /**
     * 直接导出文件给浏览器
     * @param response
     * @throws IOException
     */
    public void exportFile(HttpServletResponse response) throws IOException {
        response.setHeader("Content-Disposition", "attachment; filename=\"" + URLEncoder.encode(fileName+ suffix,"UTF-8") + "\"; filename*=UTF-8''" + URLEncoder.encode(fileName+ suffix,"UTF-8"));
        response.setHeader("file_name", URLEncoder.encode(fileName + suffix, "UTF-8"));
        response.setContentType("multipart/form-data");
        response.setCharacterEncoding("utf-8");
        @Cleanup ServletOutputStream sos = response.getOutputStream();
        fileIE.exportFile(sos);
        sos.flush();
    }

    /**
     * 在磁盘空间生成临时文件
     */
    public void exportFile() throws IOException {
        fileIE.exportFile();
    }

    /**
     * 简单csv文件导入, 第一列为字段名
     * @param in
     * @param encoding
     * @return
     */
    public Object importFile(InputStream in, String encoding){
        return fileIE.importFile(in, encoding);
    }
}
