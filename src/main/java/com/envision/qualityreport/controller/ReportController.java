package com.envision.qualityreport.controller;

import com.alibaba.fastjson.JSON;
import com.envision.qualityreport.aop.annotation.AutoLang;
import com.envision.qualityreport.entity.ExcelExportBean;
import com.envision.qualityreport.entity.FileExportBean;
import com.envision.qualityreport.entity.RespBean;
import com.envision.qualityreport.entity.RespData;
import com.envision.qualityreport.service.CsvImportService;
import com.envision.qualityreport.service.ReportService;
import com.envision.qualityreport.utils.ParamCheckUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static com.envision.qualityreport.utils.EnvUtil.getI18NMessage;
import static com.envision.qualityreport.utils.PageUtil.wrapPageBean;

/**
 * ReportController
 *
 * @author yangkang
 * @date 2019/7/18
 */
//@RestController
@Slf4j
public class ReportController {

//    @Autowired
    private ReportService reportService;

//    @Autowired
    private CsvImportService csvImportService;

    /**
     * 获取风机与场站的树形结构
     * @return
     * @throws Exception
     */
//    @GetMapping("/facAndWtgTree")
//    @AutoLang
    public Object getFacAndWtgTree(){
        List<HashMap<String, Object>> facAndWtgTree = reportService.getFacAndWtgTree();
        return new RespData(facAndWtgTree);
    }

    /**
     * 风场数据质量综合报表的查询与导出
     * @param params
     * @return
     */
//    @PostMapping("/dqComplexQuery")
//    @AutoLang
    public Object dqComplexDownload(@RequestBody Map params){
        // 参数校验
        ParamCheckUtil.notEmpty(params.get("start_time"), "EXPHINT.START_TIME_NOTNULL");
        ParamCheckUtil.notEmpty(params.get("end_time"), "EXPHINT.END_TIME_NOTNULL");
        ParamCheckUtil.notEmpty(params.get("group_item"), "EXPHINT.GROUP_ITEM_NOTNULL");
        // 查询结果
        List<HashMap<String, Object>> dqComplexList = reportService.qryDqComplex(params);
        // 返回结果包装
        if (StringUtils.isEmpty(params.get("save_type"))){
            return new RespData(wrapPageBean(dqComplexList));
        }else {
            return new ExcelExportBean(params, dqComplexList, "FILENAME.DATAQUALITY_COMPLEX");
        }
    }

    /**
     * 风机型号维度对比报表查询与导出
     * @param params
     * @return
     */
//    @PostMapping("/wtgModelCompaQuery")
//    @AutoLang
    public Object wtgModelCompaDownload(@RequestBody Map params){
        // 参数校验
        ParamCheckUtil.notEmpty(params.get("start_time"), "EXPHINT.START_TIME_NOTNULL");
        ParamCheckUtil.notEmpty(params.get("end_time"), "EXPHINT.END_TIME_NOTNULL");
        // 查询结果
        List<HashMap<String, Object>> wtgModelCompaList = reportService.qryWtgModelCompa(params);
        // 返回结果包装
        if (StringUtils.isEmpty(params.get("save_type"))){
            return new RespData(wrapPageBean(wtgModelCompaList));
        }else {
            return new ExcelExportBean(params, wtgModelCompaList, "FILENAME.WTGMODEL_DIMENSION");
        }
    }

    /**
     * 风机厂家维度对比报表查询与导出
     * @param params
     * @return
     */
//    @PostMapping("/wtgManuCompaQuery")
//    @AutoLang
    public Object wtgManuCompaDownload(@RequestBody Map params){
        // 参数校验
        ParamCheckUtil.notEmpty(params.get("start_time"), "EXPHINT.START_TIME_NOTNULL");
        ParamCheckUtil.notEmpty(params.get("end_time"), "EXPHINT.END_TIME_NOTNULL");
        // 查询结果
        List<HashMap<String, Object>> wtgManuCompaList = reportService.qryWtgManuCompa(params);
        // 返回结果包装
        if (StringUtils.isEmpty(params.get("save_type"))){
            return new RespData(wrapPageBean(wtgManuCompaList));
        }else {
            return new ExcelExportBean(params, wtgManuCompaList, "FILENAME.WTGMANU_DIMENSION");
        }
    }

    /**
     * 风场维度对比报表查询与导出
     * @param params
     * @param request
     * @return
     */
//    @PostMapping("/facCompaQuery")
//    @AutoLang
    public Object facCompaDownload(@RequestBody Map params){
        // 参数校验
        ParamCheckUtil.notEmpty(params.get("start_time"), "EXPHINT.START_TIME_NOTNULL");
        ParamCheckUtil.notEmpty(params.get("end_time"), "EXPHINT.END_TIME_NOTNULL");
        String saveType = (String) params.get("save_type");
        if (!StringUtils.isEmpty(saveType)) {
            ParamCheckUtil.notEmpty(params.get("field_cols"), "EXPHINT.FIELD_COLS_NOTNULL");
            ParamCheckUtil.notEmpty(params.get("header_cols"), "EXPHINT.HEADER_COLS_NOTNULL");
        }
        // 查询结果
        List<HashMap<String, Object>> facCompaList = reportService.qryFacCompa(params);
        // 返回结果包装
        if (StringUtils.isEmpty(saveType)){
            return new RespData(wrapPageBean(facCompaList));
        }else {
            return new ExcelExportBean(params, facCompaList, "FILENAME.FAC_DIMENSION");
        }
    }

    /**
     * 风场数据质量综合报表以风机与日为聚合项时的详情查询
     * @param wtgAlias
     * @param dateTime
     */
////    @GetMapping("/wtgDailyMinuteData")    后面又改成直接读数据库里的聚合数据了~_~
//    @AutoLang
    public Object wtgDailyMinuteData(@RequestParam("wtg_alias") String wtgAlias, @RequestParam("date_time") String dateTime) throws IOException, ParseException {
        //时间格式校验
        SimpleDateFormat dateFormatCheck = new SimpleDateFormat("yyyy-MM-dd");
        dateFormatCheck.setLenient(false);
        dateTime = dateFormatCheck.format(dateFormatCheck.parse(dateTime));
        byte[] filteredDataBytes = csvImportService.qualityDataByFD(wtgAlias.split("\\.")[0], dateTime);
        if (filteredDataBytes != null) {
            return new RespData(JSON.parseObject(new String(filteredDataBytes, "UTF-8")).get(wtgAlias));
        }else {
            return new RespData(null);
        }
    }

    /**
     * 风场数据质量综合报表以风机与日为聚合项时的详情查询
     * @param wtgAlias
     * @param dateTime
     */
//    @GetMapping("/wtgDailyMinuteData")
//    @AutoLang
    public Object wtgDailyMinuteDataRe(@RequestParam("wtg_alias") String wtgAlias, @RequestParam("date_time") String dateTime) throws ParseException {
        //时间格式校验
        SimpleDateFormat dateFormatCheck = new SimpleDateFormat("yyyy-MM-dd");
        dateFormatCheck.setLenient(false);
        dateTime = dateFormatCheck.format(dateFormatCheck.parse(dateTime));
        HashMap<String, String> param = new HashMap<>();
        param.put("wtgAlias", wtgAlias);
        param.put("dateTime", dateTime);
        // 因为数据库中 SYSTEM_ERR 的 DEVICE_ALIAS 是风场别名，所以要单独处理一下
        param.put("facAlias", wtgAlias.split("\\.")[0]);
        HashMap<String, List<HashMap<String, String>>> qualityDataAggr = reportService.qualityDataByWD(param);
        return new RespData(qualityDataAggr);
    }
}
