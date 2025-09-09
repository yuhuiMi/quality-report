package com.envision.qualityreport.controller;

import com.envision.qualityreport.entity.RespData;
import com.envision.qualityreport.service.DataCompareService;
import com.envision.qualityreport.utils.ParamCheckUtil;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * DataCompareController
 *
 * @author yangkang
 * @date 2019/11/15
 */
//@RestController
//@RequestMapping("/dataCompare")
public class DataCompareController {

//    @Autowired
    private DataCompareService dataCompareService;

    /**
     * 查询间隔树（按风场和升压站分类）。 改了：按场站类型分类
     * @return
     */
//    @AutoLang
//    @GetMapping("/bayInfoTree")
    public Object bayInfoTree(){
        Map<String, Object> totalTree = dataCompareService.bayInfoTree();
        return new RespData(totalTree);
    }

    /**
     * 根据间隔别名查询测点（按遥测、遥信、电度分类）
     * @param bayAlias
     * @return
     */
//    @AutoLang
//    @GetMapping("/observePointTree")
    public Object observePointTree(@RequestParam("bay_alias") String bayAlias){
        //参数非空及格式校验
        ParamCheckUtil.notEmpty(bayAlias, "EXPHINT.BAY_ALIAS_NOTNULL");
        Map<String, Object> totalTree = dataCompareService.observePointTree(bayAlias);
        return new RespData(totalTree);
    }

//    @AutoLang
//    @GetMapping("/realtimeDataNConfig")
    public Object realtimeDataNConfig(@RequestParam("point_alias") String pointAlias) throws Throwable {
        //参数非空及格式校验
        ParamCheckUtil.notEmpty(pointAlias, "EXPHINT.POINT_ALIAS_NOTNULL");
        List<Map<String, Object>> dataList = dataCompareService.realtimeDataNConfig(pointAlias);
        return new RespData(dataList);
    }

//    @AutoLang
//    @GetMapping("/historyData")
    public Object historyData(@RequestParam("point_alias") String pointAlias, @RequestParam("date") String date) throws Throwable {
        //参数非空及格式校验
        ParamCheckUtil.notEmpty(pointAlias, "EXPHINT.POINT_ALIAS_NOTNULL");
        ParamCheckUtil.notEmpty(date, "EXPHINT.DATE_NOTNULL");
        List<Map<String, Object>> dataList = dataCompareService.historyData(pointAlias, date);
        return new RespData<>(dataList);
    }
}
