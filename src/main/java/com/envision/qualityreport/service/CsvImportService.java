package com.envision.qualityreport.service;

import com.alibaba.fastjson.JSON;
import com.envision.qualityreport.enums.ConstantEnum;
import com.envision.qualityreport.enums.ExportTypeEnum;
import com.envision.qualityreport.exception.ReportException;
import com.envision.qualityreport.utils.FileIEUtil;
import com.envision.qualityreport.utils.ParamCheckUtil;
import lombok.Cleanup;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

import java.io.*;
import java.util.*;

import static com.envision.qualityreport.enums.RespCodeEnum.IMPORTCSV_COLNOTEXISTS;
import static com.envision.qualityreport.enums.RespCodeEnum.IMPORTCSV_FILENOTEXISTS;
import static com.envision.qualityreport.utils.EnvUtil.getI18NMessage;

/**
 * CsvImportService
 *
 * @author yangkang
 * @date 2019/8/19
 */
//@Service
@Slf4j
//@CacheConfig(cacheNames = {"qualityDataCache"})
public class CsvImportService {
    private FileIEUtil fileIEUtil = new FileIEUtil(ExportTypeEnum.CSV.getSuffix());
    private final String userHome = System.getenv("HOME");  //本地WINDOWS环境开发需要手动配置一下该环境变量(具体路径值可以自己定义)
    private final String qualityDataPath = "/DataQuality/dataAnalysis/AnalysisData/WTG-";
    private final String fileNamePart1= "Sample_WTG";
    private final String fileNameSep= "_";
    private final String dirSep= "/";

    public CsvImportService() throws IllegalAccessException, ClassNotFoundException, InstantiationException {
    }

    /**
     * 返回解析csv文件得到的JSON对象字符串的字节数组
     * 解析字段为 "OCCUR_TIME", "BAY_ALIAS", "DEVICE_ERR", "KWH2_ERR", "APPPRODUCTION_ERR", "STATE_ERR", "SYSTEM_ERR"
     * @param facAlias
     * @param dateTime
     * @return
     * @throws IOException
     */
    @Cacheable(value = "qualityDataCache", key = "#facAlias + '@' + #dateTime")
    public byte[] qualityDataByFD(String facAlias, String dateTime) throws IOException {
        long start = new Date().getTime();
        //根据需要的列来筛选解析
        String[] queryCols = {"OCCUR_TIME", "BAY_ALIAS", "DEVICE_ERR", "KWH2_ERR", "APPPRODUCTION_ERR", "STATE_ERR", "SYSTEM_ERR"};
        HashMap<String, Integer> colNamesMap = new HashMap<>();
        for (String oneQueryCol : queryCols){
            colNamesMap.put(oneQueryCol, -1);
        }
        List<String[]> dataRows = getRowsFromCsv(facAlias, dateTime, colNamesMap);
        if (!CollectionUtils.isEmpty(dataRows)) {
            HashMap<String, HashMap<String, ArrayList<String>>> filteredData = new HashMap<>();
            for (String[] eachRow : dataRows){
                //去掉日期, 只保留时间: "2019-08-15 00:13:00" -> "00:13"
                String occurTime = eachRow[colNamesMap.get("OCCUR_TIME")].substring(11, 16);
                if (filteredData.containsKey(eachRow[colNamesMap.get("BAY_ALIAS")])){
                    HashMap<String, ArrayList<String>> oneWtgData = filteredData.get(eachRow[colNamesMap.get("BAY_ALIAS")]);
                    if ("1".equals(eachRow[colNamesMap.get("DEVICE_ERR")]))
                        oneWtgData.get("DEVICE_ERR").add(occurTime);
                    if ("1".equals(eachRow[colNamesMap.get("KWH2_ERR")]))
                        oneWtgData.get("KWH2_ERR").add(occurTime);
                    if ("1".equals(eachRow[colNamesMap.get("APPPRODUCTION_ERR")]))
                        oneWtgData.get("APPPRODUCTION_ERR").add(occurTime);
                    if ("1".equals(eachRow[colNamesMap.get("STATE_ERR")]))
                        oneWtgData.get("STATE_ERR").add(occurTime);
                    if ("1".equals(eachRow[colNamesMap.get("SYSTEM_ERR")]))
                        oneWtgData.get("SYSTEM_ERR").add(occurTime);
                }else {
                    HashMap<String, ArrayList<String>> oneWtgData = new HashMap<>();
                    oneWtgData.put("DEVICE_ERR", new ArrayList<String>());
                    oneWtgData.put("KWH2_ERR", new ArrayList<String>());
                    oneWtgData.put("APPPRODUCTION_ERR", new ArrayList<String>());
                    oneWtgData.put("STATE_ERR", new ArrayList<String>());
                    oneWtgData.put("SYSTEM_ERR", new ArrayList<String>());
                    if ("1".equals(eachRow[colNamesMap.get("DEVICE_ERR")]))
                        oneWtgData.get("DEVICE_ERR").add(occurTime);
                    if ("1".equals(eachRow[colNamesMap.get("KWH2_ERR")]))
                        oneWtgData.get("KWH2_ERR").add(occurTime);
                    if ("1".equals(eachRow[colNamesMap.get("APPPRODUCTION_ERR")]))
                        oneWtgData.get("APPPRODUCTION_ERR").add(occurTime);
                    if ("1".equals(eachRow[colNamesMap.get("STATE_ERR")]))
                        oneWtgData.get("STATE_ERR").add(occurTime);
                    if ("1".equals(eachRow[colNamesMap.get("SYSTEM_ERR")]))
                        oneWtgData.get("SYSTEM_ERR").add(occurTime);
                    filteredData.put(eachRow[colNamesMap.get("BAY_ALIAS")], oneWtgData);
                }
            }
            if (!CollectionUtils.isEmpty(filteredData))
                return JSON.toJSONString(filteredData).getBytes("UTF-8");
        }
        return null;
    }

    /**
     * 根据场站别名与日期找到csv文件, 并解析返回数据行记录
     * @param facAlias
     * @param dateTime
     * @param colNamesMap
     * @return
     * @throws IOException
     */
    private List<String[]> getRowsFromCsv(String facAlias, String dateTime, HashMap<String, Integer> colNamesMap) throws IOException {
        ParamCheckUtil.notEmpty(userHome, "QDHINT.USER_HOME_NOTNULL");
        String fileName = fileNamePart1 + fileNameSep + facAlias + fileNameSep + dateTime + ExportTypeEnum.CSV.getSuffix();
        String dirPath = userHome + qualityDataPath + facAlias + dirSep + fileName;
        File file = new File(dirPath);
        if (!file.exists() || !file.isFile())
            throw new ReportException(IMPORTCSV_FILENOTEXISTS, new String[]{fileName});
        @Cleanup FileInputStream fis = new FileInputStream(file);
        @Cleanup BufferedInputStream bis = new BufferedInputStream(fis);
        List<String[]> allRows = (List<String[]>) fileIEUtil.importFile(bis, "UTF-8");
        if (!CollectionUtils.isEmpty(allRows)) {
            //第一行为字段名称
            final String[] colNames = allRows.remove(0);
            for (int i = 0; i < colNames.length; i++){
                if (colNamesMap.containsKey(colNames[i])) {
                    colNamesMap.put(colNames[i], i);
                }
            }
            for (String checkColExist : colNamesMap.keySet()){
                if (colNamesMap.get(checkColExist) == -1)
                    throw new ReportException(IMPORTCSV_COLNOTEXISTS, new String[]{fileName, checkColExist});
            }
        }
        return allRows;
    }
}
