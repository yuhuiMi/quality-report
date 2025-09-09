package com.envision.qualityreport.controller;

import com.envision.qualityreport.aop.annotation.AutoLang;
import com.envision.qualityreport.entity.RespData;
import com.envision.qualityreport.service.IPConfigService;
import com.envision.qualityreport.utils.ParamCheckUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * IPConfigController
 *
 * @author yangkang
 * @date 2019/11/14
 */
//@RestController
//@RequestMapping("/IPConfig")
public class IPConfigController {

//    @Autowired
    private IPConfigService ipConfigService;

    /**
     * IP配置-节点信息查询
     * @return
     */
//    @AutoLang
//    @GetMapping("/nodeInfoQuery")
    public Object nodeInfoQuery(){
        List<Map<String, Object>> nodeInfoList = ipConfigService.nodeInfoQuery();
        return new RespData(nodeInfoList);
    }

    /**
     * IP配置-修改节点信息
     * @param params
     * @return
     */
//    @AutoLang
//    @PostMapping("/nodeInfoUpdate")
    public Object nodeInfoUpdate(@RequestBody Map params){
        //参数非空及格式校验
        ParamCheckUtil.notEmpty(params.get("fac_alias"), "EXPHINT.FAC_ALIAS_NOTNULL");
        ParamCheckUtil.notEmpty(params.get("node_name"), "EXPHINT.NODE_NAME_NOTNULL");
        ParamCheckUtil.matchIPv4((String) params.get("fac_uscada_ip"));
        ipConfigService.nodeInfoUpdate(params);
        return new RespData(null);
    }

    /**
     * IP配置-删除集控节点信息
     * @param facAlias
     * @return
     */
//    @AutoLang
//    @GetMapping("/nodeInfoDelete")
    public Object nodeInfoDelete(@RequestParam("fac_alias") String facAlias){
        //参数非空及格式校验
        ParamCheckUtil.notEmpty(facAlias, "EXPHINT.FAC_ALIAS_NOTNULL");
        ipConfigService.nodeInfoDelete(facAlias);
        return new RespData(null);
    }

    /**
     * IP配置-新增集控节点
     * @param params
     * @return
     */
//    @AutoLang
//    @PostMapping("/nodeInfoInsert")
    public Object nodeInfoInsert(@RequestBody Map params){
        //参数非空及格式校验
        ParamCheckUtil.notEmpty(params.get("node_name"), "EXPHINT.NODE_NAME_NOTNULL");
        ParamCheckUtil.matchIPv4((String) params.get("fac_uscada_ip"));
        ipConfigService.nodeInfoInsert(params);
        return new RespData(null);
    }
}
