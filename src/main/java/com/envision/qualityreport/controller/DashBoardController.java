package com.envision.qualityreport.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.envision.qualityreport.aop.annotation.AutoLang;
import com.envision.qualityreport.entity.*;
import com.envision.qualityreport.service.DashboardService;
import com.envision.qualityreport.utils.ParamCheckUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.envision.qualityreport.utils.PageUtil.wrapPageBean;

/**
 * @author hao.luo
 * @date 2021-11-03
 */
@RestController
@RequestMapping("/dashboard")
public class DashBoardController {

    @Autowired
    private DashboardService dashboardService;

    @Value("${browserScadawebUrl:}")
    private String browserScadawebUrl;

    public Object regionList(String alias) {
        List<RegionNode> regions = dashboardService.getRegions(alias);
        return new RespData(regions);
    }

    @GetMapping("/regionTree")
    @AutoLang
    public Object tree(@RequestParam(value = "level", required = false, defaultValue = "dev") String level,
                       @RequestParam(value = "alias", required = false) String alias) {
        if ("region".equalsIgnoreCase(level)) {
            return regionList(alias);
        } else if ("fac".equalsIgnoreCase(level)) {
            List<RegionNode> regionNodes = dashboardService.regionFacList(alias);
            return new RespData(regionNodes);
        } else if ("dev".equalsIgnoreCase(level)) {
            List<RegionNode> devTree = dashboardService.getDevTree(alias);
            return new RespData(devTree);
        } else {
            throw new IllegalArgumentException("level is invalid.");
        }
    }

    @GetMapping("/config")
    @AutoLang
    public Object config() {
        String frontConfigStr = dashboardService.getFrontConfig();
        JSONObject frontConfig = JSON.parseObject(frontConfigStr);
        frontConfig.put("browserScadawebUrl", browserScadawebUrl);
        return new RespData(frontConfig);
    }

    @GetMapping("/view")
    @AutoLang
    public Object view(@RequestParam(value = "regionAlias" , required = false) String regionAlias) {
        DashboardResp dashboardData = dashboardService.getDashboardData(regionAlias);
        return new RespData(dashboardData);
    }

    @GetMapping("/signal")
    @AutoLang
    public Object signal(@RequestParam(value = "regionAlias" , required = false) String regionAlias) {
        SignalResp signalData = dashboardService.getSignalData(regionAlias);
        return new RespData(signalData);
    }

    @GetMapping("/dqTotal")
    @AutoLang
    public Object dqTotal(@RequestParam(value = "regionAlias" , required = false) String regionAlias) {
        DqTotalResp resp = dashboardService.getDqTotal(regionAlias);
        return new RespData(resp);
    }

    /**
     * 风场数据质量综合报表的查询与导出
     * @param params
     * @return
     */
    @PostMapping("/newReport")
    @AutoLang
    public Object newReportDownload(@RequestBody Map params){
        // 参数校验
        ParamCheckUtil.notEmpty(params.get("start_time"), "EXPHINT.START_TIME_NOTNULL");
        ParamCheckUtil.notEmpty(params.get("end_time"), "EXPHINT.END_TIME_NOTNULL");
        ParamCheckUtil.notEmpty(params.get("group_item"), "EXPHINT.GROUP_ITEM_NOTNULL");
        // 查询结果
        List<HashMap<String, Object>> resp = dashboardService.newReport(params);
        // 返回结果包装
        if (StringUtils.isEmpty(params.get("save_type"))){
            return new RespData(wrapPageBean(resp));
        }else {
            return new ExcelExportBean(params, resp, "FILENAME.NEW_REPORT_DATA");
        }
    }
}
