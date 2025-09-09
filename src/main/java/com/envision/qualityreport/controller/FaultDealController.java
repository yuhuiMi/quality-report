package com.envision.qualityreport.controller;

import com.envision.qualityreport.aop.annotation.AutoLang;
import com.envision.qualityreport.entity.*;
import com.envision.qualityreport.enums.ExportTypeEnum;
import com.envision.qualityreport.exception.ReportException;
import com.envision.qualityreport.service.FaultDealService;
import com.envision.qualityreport.utils.ParamCheckUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.text.ParseException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import static com.envision.qualityreport.enums.RespCodeEnum.ILLEGAL_ARGUMENT;
import static com.envision.qualityreport.enums.RespCodeEnum.COMPRESS_LOGFILE_NOTEXIST;
import static com.envision.qualityreport.utils.PageUtil.wrapPageBean;

/**
 * FaultDealController
 *
 * @author yangkang
 * @date 2019/9/11
 */
//@RestController
@Slf4j
public class FaultDealController {

//    @Autowired
    private FaultDealService faultDealService;

    /**
     * 根据选择的时间段及风机（可无）查询故障详情及定位
     * @param params
     * @return
     */
//    @PostMapping("/questionReasonQuery")
//    @AutoLang
    public Object questionReasonQuery(@RequestBody Map params){
        //参数非空校验
        ParamCheckUtil.notEmpty(params.get("start_time"), "EXPHINT.START_TIME_NOTNULL");
        ParamCheckUtil.notEmpty(params.get("end_time"), "EXPHINT.END_TIME_NOTNULL");
        //因为数据库中 SYSTEM_ERR 的 DEVICE_ALIAS 是风场别名，所以要单独处理一下
        addFacsByWtgs(params);
        //查询结果
        List<HashMap<String, Object>> questionReasonList = faultDealService.questionReasonQuery(params);
        //返回结果包装
        return new RespData(wrapPageBean(questionReasonList));
    }

    /**
     * 统计所选时间段及风机（可无）的故障已解决数, 给前台计算问题闭环率
     * @param params
     * @return
     */
//    @PostMapping("/questionSolutedCount")
//    @AutoLang
    public Object questionSolutedCount(@RequestBody Map params){
        //参数非空校验
        ParamCheckUtil.notEmpty(params.get("start_time"), "EXPHINT.START_TIME_NOTNULL");
        ParamCheckUtil.notEmpty(params.get("end_time"), "EXPHINT.END_TIME_NOTNULL");
        //因为数据库中 SYSTEM_ERR 的 DEVICE_ALIAS 是风场别名，所以要单独处理一下
        addFacsByWtgs(params);
        //查询结果
        HashMap<String, Object> questionSolutedCount = faultDealService.questionSolutedCount(params);
        return new RespData(questionSolutedCount);
    }

    /**
     * 查询问题详细描述
     *
     * @param questionId
     * @return
     */
//    @GetMapping("/questionDetailQuery")
//    @AutoLang
    public Object questionDetailQuery(@RequestParam("question_id") Long questionId){
        ParamCheckUtil.notEmpty(questionId, "EXPHINT.QUESTION_ID_NOTNULL");
        HashMap<String, Object> questionDetail = faultDealService.questionDetailQuery(questionId);
        return new RespData(questionDetail);
    }

    /**
     * 查询当前问题的解决方案
     * @param solutionId
     * @return
     */
//    @GetMapping("/questionSolutionQuery")
//    @AutoLang
    public Object questionSolutionQuery(@RequestParam("solution_id") Long solutionId){
        ParamCheckUtil.notEmpty(solutionId, "EXPHINT.QUESTION_ID_NOTNULL");
        HashMap<String, Object> questionSolution = faultDealService.questionSolutionQuery(solutionId);
        return new RespData(questionSolution);
    }
    /**
     * 查询所有的故障描述
     * @return
     */
//    @GetMapping("/faultCodeQuery")
//    @AutoLang
    public Object faultCodeQuery(){
        List<HashMap<String, Object>> faultCodeList = faultDealService.faultCodeQuery();
        return new RespData(faultCodeList);
    }

    /**
     * 根据故障描述和问题类型查询相关解决方案
     * @param params
     * @return
     */
//    @PostMapping("/questionExSolutionQuery")
//    @AutoLang
    public Object questionExSolutionQuery(@RequestBody Map params){
        //参数非空校验
        ParamCheckUtil.notEmpty(params.get("err_type"), "EXPHINT.ERR_TYPE_NOTNULL");
        ParamCheckUtil.notEmpty(params.get("fc_id"), "EXPHINT.FC_ID_NOTNULL");
        List<HashMap<String, Object>> questionExSolutionList = faultDealService.questionExSolutionQuery(params);
        return new RespData(wrapPageBean(questionExSolutionList));
    }

    /**
     * 问题闭环处理
     * @param params
     * @return
     */
//    @PostMapping("/questionSolutionSubmit")
//    @AutoLang
    public Object questionSolutionSubmit(@RequestBody Map params){
        //参数非空及格式校验
        ParamCheckUtil.notEmpty(params.get("err_type"), "EXPHINT.ERR_TYPE_NOTNULL");
        ParamCheckUtil.notEmpty(params.get("fault_node"), "EXPHINT.FAULT_NODE_NOTNULL");
        ParamCheckUtil.notEmpty(params.get("fc_id"), "EXPHINT.FC_ID_NOTNULL");
        Object questionId = params.get("question_id");
        ParamCheckUtil.notEmpty(questionId, "EXPHINT.QUESTION_ID_NOTNULL");
        if(!(questionId instanceof Integer) && !(questionId instanceof Long))
            throw new ReportException(ILLEGAL_ARGUMENT, new String[]{"question_id"});
        Object solutionId = params.get("solution_id");
        ParamCheckUtil.notEmptyAnd("EXPHINT.SOLUTION_ID_DESC_NOTNULL", solutionId, params.get("solution_desc"));
        if (!StringUtils.isEmpty(solutionId) && !(solutionId instanceof Integer) && !(solutionId instanceof Long))
            throw new ReportException(ILLEGAL_ARGUMENT, new String[]{"solution_id"});
        //闭环处理
        faultDealService.questionSolutionSubmit(params);
        return new RespData(null);
    }

    /**
     * 问题闭环清空，将已解决的问题改成未解决
     * @param questionId
     * @return
     */
//    @AutoLang
//    @GetMapping("/questionUnsolute")
    public Object questionUnsolute(@RequestParam("question_id") Long questionId){
        ParamCheckUtil.notEmpty(questionId, "EXPHINT.QUESTION_ID_NOTNULL");
        faultDealService.questionUnsolute(questionId);
        return new RespData(null);
    }

    /**
     * 下载故障日志压缩包
     * @param questionId
     * @return
     */
//    @GetMapping("/questionLogDownload")   因为日志文件太大，改为离线异步压缩
    public Object questionLogDownload(@RequestParam("question_id") Long questionId) throws ParseException {
        ParamCheckUtil.notEmpty(questionId, "EXPHINT.QUESTION_ID_NOTNULL");
        HashSet<File> includeFiles = new HashSet<>();
        String fileName = faultDealService.questionLogDownload(questionId, includeFiles);
        if (includeFiles.size() > 0){
            return new SevenZExportBean(ExportTypeEnum.SEVENZ.getSuffix().substring(1),
                    fileName,
                    includeFiles);
        }
        throw new ReportException(COMPRESS_LOGFILE_NOTEXIST);
    }

    /**
     * 下载故障日志压缩包（异步离线压缩，前端轮询，压缩成功则返回包名）
     * @param questionId
     * @return
     */
//    @GetMapping("/questionLogCompress")
//    @AutoLang
    public Object questionLogCompress(@RequestParam("question_id") Long questionId) throws ParseException {
        ParamCheckUtil.notEmpty(questionId, "EXPHINT.QUESTION_ID_NOTNULL");
        String fileName = faultDealService.questionLogCompress(questionId);
        //后端转发静态文件路径以供下载时，不能自动获取文件名，所以改为直接返回文件名
//        return new ModelAndView("/download/gz/" + fileName + ExportTypeEnum.GZ.getSuffix());
        HashMap<String, String> result = new HashMap<>();
        result.put("archive_name", fileName + ExportTypeEnum.GZ.getSuffix());
        return new RespData(result);
    }

    /**
     * 根据参数集合内的风机列表字符串参数添加风场列表字符串参数
     * "'F01.T1_L1.WTG024','F02.T2_L2.WTG025'" -> "'F01','F02'"
     * @param params
     */
    public static void addFacsByWtgs(Map params) {
        String wtgAliasStr = (String) params.get("wtg_alias");
        if (!StringUtils.isEmpty(wtgAliasStr)){
            String[] wtgAliasArr = wtgAliasStr.split(",");
            HashSet<String> facAliasSet = new HashSet<>();
            String facAliasQuote;
            for (String wtgAliasQuote : wtgAliasArr){
                facAliasQuote = wtgAliasQuote.split("\\.")[0] + "'";
                facAliasSet.add(facAliasQuote);
            }
            params.put("fac_alias", StringUtils.collectionToCommaDelimitedString(facAliasSet));
        }
    }

    /**
     * 创建新的解决方案
     * @param params
     * @return
     */
//    @PostMapping("/questionSolutionCreate")
//    @AutoLang
    public Object questionSolutionCreate(@RequestBody Map params){
        //参数非空及格式校验
        ParamCheckUtil.notEmpty(params.get("err_type"), "EXPHINT.ERR_TYPE_NOTNULL");
        ParamCheckUtil.notEmpty(params.get("fc_id"), "EXPHINT.FC_ID_NOTNULL");
        ParamCheckUtil.notEmpty(params.get("solution_desc"), "EXPHINT.SOLUTION_DESC_NOTNULL");
        ParamCheckUtil.notEmpty(params.get("creator_name"), "EXPHINT.CREATOR_NAME_NOTNULL");
        faultDealService.questionSolutionCreate(params);
        return new RespData(null);
    }
}
