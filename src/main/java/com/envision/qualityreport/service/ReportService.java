package com.envision.qualityreport.service;

import com.envision.qualityreport.config.DbConfig;
import com.envision.qualityreport.enums.GroupItemEnum;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.text.MessageFormat;
import java.util.*;

import static com.envision.qualityreport.enums.ConstantInterface.DBTYPE_FDB;
import static com.envision.qualityreport.enums.ConstantInterface.DBTYPE_MYSQL;
import static com.envision.qualityreport.utils.PageUtil.appendRowNo;
import static com.envision.qualityreport.utils.PageUtil.setPageParam;


/**
 * ReportService
 *
 * @author yangkang
 * @date 2019/7/18
 */
//@Service
@Slf4j
public class ReportService {

//    @Autowired
    private SqlSessionTemplate sqlite3Template;

//    @Autowired
    private DbConfig dbConfig;

    /**
     * 获取风机与场站的树形结构
     * @return
     */
    public List<HashMap<String, Object>> getFacAndWtgTree() {
        HashMap<String, HashMap<String, Object>> facMap = new HashMap<>();
        List<HashMap<String, Object>> wtgList = sqlite3Template.selectList("WtgInfoSQL.qryAllWtgNFacAlias");
        if (CollectionUtils.isEmpty(wtgList))
            return null;
        for (HashMap<String, Object> eachWtg : wtgList){
            String fac_alias = (String) eachWtg.get("fac_alias");
            if (facMap.containsKey(fac_alias)) {
                ArrayList<HashMap<String, Object>> wtgs = (ArrayList<HashMap<String, Object>>) facMap.get(fac_alias).get("wtgs");
                eachWtg.remove("fac_alias");
                eachWtg.remove("fac_name");
                wtgs.add(eachWtg);
            }else {
                HashMap<String, Object> eachFac = new HashMap<>();
                eachFac.put("fac_alias", eachWtg.get("fac_alias"));
                eachFac.put("fac_name", eachWtg.get("fac_name"));
                eachWtg.remove("fac_alias");
                eachWtg.remove("fac_name");
                ArrayList<HashMap<String, Object>> wtgs = new ArrayList<>();
                wtgs.add(eachWtg);
                eachFac.put("wtgs", wtgs);
                facMap.put(fac_alias, eachFac);
            }
        }
        return new ArrayList<HashMap<String, Object>>(facMap.values());
    }

    /**
     * 风场数据质量综合报表的查询
     * @param params
     * @return
     */
    public List<HashMap<String, Object>> qryDqComplex(Map params) {
        // 根据聚合项生成不同的查询列与聚合列参数
        String groupItem = (String) params.get("group_item");
        StringBuilder queryCol = new StringBuilder("");
        StringBuilder groupCol = new StringBuilder("");
        StringBuilder outerQryCol = new StringBuilder("");
        for (String groupItemEach : groupItem.split(",")){
            GroupItemEnum groupItemOne = GroupItemEnum.valueOf(groupItemEach.trim().toUpperCase());
            if(DBTYPE_MYSQL == dbConfig.getIsMysql()){
                queryCol.append(groupItemOne.getMysqlQueryCol()).append(",");
            } else if (DBTYPE_FDB == dbConfig.getIsMysql()) {
                queryCol.append(groupItemOne.getQueryCol()).append(",");
            } else {
                throw new RuntimeException("spring.datasource.dq.isMysql目前只支持MySQL或者FDB两种数据类型");
            }
            groupCol.append(groupItemOne.getGroupCol()).append(",");
            outerQryCol.append(groupItemOne.getOuterQryCol()).append(",");
        }
        queryCol.deleteCharAt(queryCol.length()-1);
        groupCol.deleteCharAt(groupCol.length()-1);
        outerQryCol.deleteCharAt(outerQryCol.length()-1);
        params.put("queryCol", queryCol);
        params.put("groupCol", groupCol);
        params.put("outerQryCol", outerQryCol);
        //如果前台没有指定排序列，则默认按 时间 + 风机/风场 升序排序
        if (StringUtils.isEmpty(params.get("order_cols")))
            params.put("orderCol", "time, orderAlias");
        else
            params.put("orderCol", params.get("order_cols"));
        // 设置分页参数
        setPageParam(params);
        List<HashMap<String, Object>> dqComplexList = sqlite3Template.selectList("WtgDailyQualSQL.qryDqComplex", params);
        // 每条记录添加行号
        appendRowNo(params, dqComplexList);
        return dqComplexList;
    }

    /**
     * 风机型号维度对比报表查询
     * @param params
     * @return
     */
    public List<HashMap<String, Object>> qryWtgModelCompa(Map params) {
        // 设置分页参数
        setPageParam(params);
        List<HashMap<String, Object>> wtgModelCompaList = sqlite3Template.selectList("WtgDailyQualSQL.qryWtgModelCompa", params);
        // 每条记录添加行号
        appendRowNo(params, wtgModelCompaList);
        return wtgModelCompaList;
    }

    /**
     * 风机厂家维度对比报表查询
     * @param params
     * @return
     */
    public List<HashMap<String, Object>> qryWtgManuCompa(Map params) {
        // 设置分页参数
        setPageParam(params);
        List<HashMap<String, Object>> wtgManuCompaList = sqlite3Template.selectList("WtgDailyQualSQL.qryWtgManuCompa", params);
        // 每条记录添加行号
        appendRowNo(params, wtgManuCompaList);
        return wtgManuCompaList;
    }

    /**
     * 风厂维度对比报表查询
     * @param params
     * @return
     */
    public List<HashMap<String, Object>> qryFacCompa(Map params) {
        // 设置分页参数
        setPageParam(params);
        List<HashMap<String, Object>> facCompaList = sqlite3Template.selectList("WtgDailyQualSQL.qryFacCompa", params);
        // 每条记录添加行号
        appendRowNo(params, facCompaList);
        // 这个报表结构比较复杂, 所以设计为: 前端传通用参数, 后端在这将复杂数据适配成文件导出的数据结构(增加表头名称、对应变量名称 + 数据行转列)
        String saveType = (String) params.get("save_type");
        int maxManuDetail = 1;
        // 每个风场增加厂家维度指标数据
        if (!CollectionUtils.isEmpty(facCompaList)){
            List<HashMap<String, Object>> facManuCompaList = sqlite3Template.selectList("WtgDailyQualSQL.qryFacManuCompa", params);
            if (!CollectionUtils.isEmpty(facManuCompaList)){
                HashMap<String, List<HashMap<String, Object>>> facManuDetailMap = new HashMap<>();
                for (HashMap<String, Object> facCompaEach : facCompaList){
                    facManuDetailMap.put((String) facCompaEach.get("fac_alias"), new ArrayList<HashMap<String, Object>>());
                }
                for (HashMap<String, Object> facManuCompaEach : facManuCompaList){
                    facManuDetailMap.get(facManuCompaEach.get("fac_alias")).add(facManuCompaEach);
                }
                for (HashMap<String, Object> facCompaEach : facCompaList){
                    List<HashMap<String,Object>> manuDetails = facManuDetailMap.get(facCompaEach.get("fac_alias"));
                    facCompaEach.put("manu_detail", manuDetails);
                    // 行转列
                    if (!StringUtils.isEmpty(saveType)){
                        if (manuDetails.size() > maxManuDetail){
                            maxManuDetail = manuDetails.size();
                        }
                        for (int index=0; index < manuDetails.size(); index++){
                            String strTemplate = "{0}数据质量: {1}";
                            HashMap<String, Object> manuDetailEach = manuDetails.get(index);
                            String wtgManu = (String) manuDetailEach.get("wtg_manufacturer");
                            String wtgNormPer = (String) manuDetailEach.get("normal_percent");
                            facCompaEach.put("manu_detail" + index, MessageFormat.format(strTemplate, wtgManu, wtgNormPer));
                        }
                    }
                }
            }
        }
        // 增加表头名称、对应变量名称
        if (!StringUtils.isEmpty(saveType)){
            StringBuilder fieldCols = new StringBuilder((String) params.get("field_cols"));
            StringBuilder headerCols = new StringBuilder((String) params.get("header_cols"));
            for (int index=0; index < maxManuDetail; index++){
                fieldCols.append(",").append("manu_detail").append(index);
                headerCols.append(",").append("厂家名称");
            }
            params.put("field_cols", fieldCols.toString());
            params.put("header_cols", headerCols.toString());
        }
        return facCompaList;
    }

    /**
     * 综合质量报表的风机日详细数据
     * @param param
     * @return
     */
    public HashMap<String, List<HashMap<String, String>>> qualityDataByWD(HashMap<String, String> param){
        List<HashMap<String, String>> systemErr = sqlite3Template.selectList("ErrTaskInfoSQL.SysErrByFD", param);
        List<HashMap<String, String>> deviceErr = sqlite3Template.selectList("ErrTaskInfoSQL.DevErrByWD", param);
        List<HashMap<String, String>> kwh2Err = sqlite3Template.selectList("ErrTaskInfoSQL.KwhErrByWD", param);
        List<HashMap<String, String>> appproductionErr = sqlite3Template.selectList("ErrTaskInfoSQL.AppErrByWD", param);
        List<HashMap<String, String>> stateErr = sqlite3Template.selectList("ErrTaskInfoSQL.StateErrByWD", param);
        HashMap<String, List<HashMap<String, String>>> qualityDataAggr = new HashMap<>();
        qualityDataAggr.put("system_err", systemErr);
        qualityDataAggr.put("device_err", deviceErr);
        qualityDataAggr.put("kwh2_err", kwh2Err);
        qualityDataAggr.put("appproduction_err", appproductionErr);
        qualityDataAggr.put("state_err", stateErr);
        return qualityDataAggr;
    }

}
