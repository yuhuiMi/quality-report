package com.envision.qualityreport.service;

import com.envision.qualityreport.config.DbConfig;
import com.envision.qualityreport.entity.*;
import com.envision.qualityreport.enums.DqIndexEnum;
import com.envision.qualityreport.enums.NewGroupItemEnum;
import com.envision.qualityreport.utils.EnvUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.format.DateTimeFormat;
import org.joda.time.format.DateTimeFormatter;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ResourceUtils;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

import static com.envision.qualityreport.enums.ConstantInterface.DBTYPE_FDB;
import static com.envision.qualityreport.enums.ConstantInterface.DBTYPE_MYSQL;
import static com.envision.qualityreport.utils.PageUtil.appendRowNo;
import static com.envision.qualityreport.utils.PageUtil.setPageParam;

/**
 * @author hao.luo
 * @date 2021-11-03
 */
@Service
@Slf4j
public class DashboardService {

    @Autowired
    private SqlSessionTemplate sqlite3Template;

    @Autowired
    private DbConfig dbConfig;

    @Value("${customize.dashboardPlusHour}")
    private Integer dashboardPlusHour;

    @Value("${customize.frontEndConfigFile}")
    private String frontEndConfigFile;

    public String getFrontConfig() {
        try {
            File file = ResourceUtils.getFile(frontEndConfigFile);
            InputStreamReader read = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8);
            BufferedReader bufferedReader = new BufferedReader(read);
            StringBuilder builder = new StringBuilder();
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                builder.append(line);
            }
            bufferedReader.close();
            read.close();
            return builder.toString();
        } catch (FileNotFoundException e) {
            log.warn("file={} not exist", frontEndConfigFile);
            return null;
        } catch (IOException e) {
            log.error("read file={} failed.", frontEndConfigFile);
            throw new IllegalArgumentException("config file read error.");
        }
    }

    public List<RegionNode> getRegions(String alias) {
        //如果根据alias查询不到，则默认返回所有
        List<RegionNode> regionNodeList = sqlite3Template.selectList("DashboardSQL.qryRegionList", alias);
        if (CollectionUtils.isEmpty(regionNodeList)) {
            return sqlite3Template.selectList("DashboardSQL.qryRegionList", "");
        } else {
            return regionNodeList;
        }
    }

    /**
     * @param indexWeights 指标权重
     * @param totalDqIndex 总体的数据质量
     *                     计算数据质量总指标
     */
    private void calcTotalDq(List<IndexWeight> indexWeights, TotalDqIndex totalDqIndex) {
        double dq = 0.0;
        for (IndexWeight indexWeight : indexWeights) {
            String indexName = indexWeight.getIndexName();
            if (DqIndexEnum.INTEGRATED_RATE.name().equalsIgnoreCase(indexName)) {
                dq += indexWeight.getWeight() * totalDqIndex.getTotalIntegratedRate();
            } else if (DqIndexEnum.CORRECTNESS.name().equalsIgnoreCase(indexName)) {
                dq += indexWeight.getWeight() * totalDqIndex.getTotalCorrectness();
            } else if (DqIndexEnum.VALIDITY.name().equalsIgnoreCase(indexName)) {
                dq += indexWeight.getWeight() * totalDqIndex.getTotalValidity();
            }
        }
        totalDqIndex.setTotalDq(EnvUtil.setPrecision(dq, 2));
    }

    /**
     * @param data         列表数据
     * @param indexWeights 权重
     * @return 获取dashboard总体数据质量
     */
    private TotalDqIndex getTotalDq(List<ErrData> data, List<IndexWeight> indexWeights) {
        long integrityNum = 0L, integrityTotal = 0L, correctTotal = 0L, incorrectTotal = 0L, dataOver = 0L;
        for (ErrData errData : data) {
            integrityNum += errData.getIntegrityNum();
            integrityTotal += errData.getIntegrityTotal();
            correctTotal += errData.getCorrectTotal() * 3;
            incorrectTotal += errData.getInCorrectTotal();
            dataOver += errData.getDataOverNum();
        }
        TotalDqIndex totalDqIndex = new TotalDqIndex();
        if (integrityTotal == 0) {
            totalDqIndex.setTotalIntegratedRate(0.0);
            totalDqIndex.setTotalCorrectness(0.0);
            totalDqIndex.setTotalValidity(0.0);
            totalDqIndex.setTotalDq(0.0);
        } else {
            totalDqIndex.setTotalIntegratedRate(EnvUtil.setPrecision((double) integrityNum / integrityTotal * 100.0, 2));
            if (correctTotal == 0 || integrityNum == 0) {
                totalDqIndex.setTotalCorrectness(0.0);
            } else {
                totalDqIndex.setTotalCorrectness(EnvUtil.setPrecision(100.0 - (double) incorrectTotal / correctTotal * 100.0, 2));
            }
            if (integrityNum == 0) {
                totalDqIndex.setTotalValidity(0.0);
            } else {
                totalDqIndex.setTotalValidity(EnvUtil.setPrecision(100.0 - (double) dataOver / integrityNum * 100.0, 2));
            }
        }
        calcTotalDq(indexWeights, totalDqIndex);
        return totalDqIndex;
    }

    /**
     * @param errData      一条记录
     * @param indexWeights 指标权重
     *                     计算一条记录的指标
     */
    private void calcOneRecordDq(ErrData errData, List<IndexWeight> indexWeights, TotalDqIndex dqIndex) {
        long integrateTotal = errData.getDataLossNum() + errData.getDataDeadNum() + errData.getIntegrityNum();
        if (integrateTotal == 0) {
            dqIndex.setTotalIntegratedRate(0.0);
        } else {
            dqIndex.setTotalIntegratedRate(EnvUtil.setPrecision((double) errData.getIntegrityNum() / integrateTotal * 100.0, 2));
        }
        if (Math.abs(dqIndex.getTotalIntegratedRate()) < 0.000001) {
            dqIndex.setTotalCorrectness(0.0);
            dqIndex.setTotalValidity(0.0);
            dqIndex.setTotalDq(0.0);
        } else {
            Long correctTotal = errData.getCorrectTotal();
            if (correctTotal == null || correctTotal == 0) {
                dqIndex.setTotalCorrectness(0.0);
            } else {
                Double correctness = EnvUtil.setPrecision(100.0 - (double) (errData.getKwh2ErrNum() + errData.getApdErrNum() + errData.getStateErrNum()) / (correctTotal * 3) * 100.0, 2);
                dqIndex.setTotalCorrectness(correctness);
            }
            if (errData.getIntegrityNum() == 0) {
                dqIndex.setTotalValidity(0.0);
            } else {
                dqIndex.setTotalValidity(EnvUtil.setPrecision(100.0 - (double) errData.getDataOverNum() / errData.getIntegrityNum() * 100.0, 2));
            }
            calcTotalDq(indexWeights, dqIndex);
        }
    }

    /**
     * @param data         数据集
     * @param indexWeights 指标权重
     * @param occurTime    当前最新一条记录时间
     * @return 获取dashboard页面的排行榜记录
     */
    private List<DashboardResp.RegionOrFacDq> getDashboardDetail(List<ErrData> data, List<IndexWeight> indexWeights, String occurTime) {
        List<DashboardResp.RegionOrFacDq> detail = new ArrayList<>();
        for (ErrData errData : data) {
            DashboardResp.RegionOrFacDq regionOrFacDq = new DashboardResp.RegionOrFacDq();
            regionOrFacDq.setAlias(errData.getAlias());
            regionOrFacDq.setName(errData.getName());
            calcOneRecordDq(errData, indexWeights, regionOrFacDq);
            regionOrFacDq.setOccurTime(occurTime);
            detail.add(regionOrFacDq);
        }
        return detail;
    }

    /**
     * @param indexWeights 指标权重
     * @param regionAlias  区域别名
     * @param occurTime    当前最新一条记录时间
     * @return 获取当天趋势数据
     */
    private List<TotalDqIndex> getTrendData(List<IndexWeight> indexWeights, String regionAlias, String occurTime) {
        Map<String, String> params = new HashMap<>(4);
        String st = getStTime(occurTime, "yyyy-MM-dd");
        params.put("st", st);
        params.put("et", occurTime);
        params.put("region_alias", regionAlias);
        List<ErrData> data = sqlite3Template.selectList("DashboardSQL.qryTrendData", params);
        List<TotalDqIndex> trendData = new ArrayList<>();
        for (ErrData errData : data) {
            TotalDqIndex totalDqIndex = new TotalDqIndex();
            calcOneRecordDq(errData, indexWeights, totalDqIndex);
            totalDqIndex.setOccurTime(errData.getOccurTime());
            trendData.add(totalDqIndex);
        }
        return trendData;
    }

    public DashboardResp getDashboardData(String regionAlias) {
        String occurTime = getViewOccurTime();
        Map<String, String> params = new HashMap<>(2);
        params.put("occur_time", occurTime);
        List<IndexWeight> indexWeights = sqlite3Template.selectList("DashboardSQL.qryIndexWeight");
        if (indexWeights.size() != 3) {
            throw new RuntimeException("weight index number is not 3.");
        }
        //如果regionAlias不存在，则默认返回所有
        List<RegionNode> regionNodeList = sqlite3Template.selectList("DashboardSQL.qryRegionList", regionAlias);
        if (CollectionUtils.isEmpty(regionNodeList)) {
            regionAlias = "";
        }
        // 趋势数据
        List<TotalDqIndex> trendData = getTrendData(indexWeights, regionAlias, occurTime);
        List<ErrData> data;
        if (StringUtils.isNotBlank(regionAlias)) {
            params.put("region_alias", regionAlias);
            data = sqlite3Template.selectList("DashboardSQL.qryFacData", params);
        } else {
            data = sqlite3Template.selectList("DashboardSQL.qryRegionData", params);
        }
        if (CollectionUtils.isEmpty(data)) {
            return new DashboardResp(trendData);
        }
        // 总体指标
        TotalDqIndex totalDq = getTotalDq(data, indexWeights);
        DashboardResp response = new DashboardResp(totalDq);
        response.setOccurTime(occurTime);

        // 各个区域或者厂站列表指标
        List<DashboardResp.RegionOrFacDq> dashboardDetail = getDashboardDetail(data, indexWeights, occurTime);
        response.setDetail(dashboardDetail);

        // 趋势数据
        response.setTrend(trendData);
        return response;
    }

    private String getViewOccurTime() {
        DateTimeFormatter dtf = DateTimeFormat.forPattern("yyyy-MM-dd HH:mm:ss");
        DateTime dateTime = new DateTime().withMinuteOfHour(0).withSecondOfMinute(0).withMillisOfSecond(0).minusHours(dashboardPlusHour);
        return dtf.print(dateTime);
    }

    private String getStTime(String occurTime, String format) {
        SimpleDateFormat df = new SimpleDateFormat(format);
        try {
            Date date = df.parse(occurTime);
            return df.format(date);
        } catch (ParseException e) {
            log.error(e.getMessage(), e);
        }
        return null;
    }

    public List<RegionNode> regionFacList(String alias) {
        //如果根据alias查询不到，则默认返回所有
        List<RegionNode> regionNodeList = sqlite3Template.selectList("DashboardSQL.qryRegionList", alias);
        if (CollectionUtils.isEmpty(regionNodeList)) {
            alias = "";
        }
        List<FacTreeNode> facTreeNodes = sqlite3Template.selectList("DashboardSQL.qryFacTree", alias);
        if (CollectionUtils.isEmpty(facTreeNodes)) {
            return null;
        }
        Map<String, RegionNode> regionNodeMap = new HashMap<>(32);
        for (FacTreeNode facTreeNode : facTreeNodes) {
            String regionAlias = facTreeNode.getRegionAlias();
            RegionNode regionNode = regionNodeMap.get(regionAlias);
            if (regionNode == null) {
                regionNode = new RegionNode(facTreeNode);
                regionNodeMap.put(regionAlias, regionNode);
            } else {
                List<FacNode> sites = regionNode.getSites();
                sites.add(new FacNode(facTreeNode));
            }
        }
        return new ArrayList<>(regionNodeMap.values());
    }

    public List<RegionNode> getDevTree(String alias) {
        //如果根据alias查询不到，则默认返回所有
        List<RegionNode> regionNodeList = sqlite3Template.selectList("DashboardSQL.qryRegionList", alias);
        if (CollectionUtils.isEmpty(regionNodeList)) {
            alias = "";
        }
        List<DevTreeNode> devTreeNodes = sqlite3Template.selectList("DashboardSQL.qryDevTree", alias);
        if (CollectionUtils.isEmpty(devTreeNodes)) {
            return null;
        }
        Map<String, RegionNode> regionNodeMap = new HashMap<>(32);
        for (DevTreeNode devTreeNode : devTreeNodes) {
            String regionAlias = devTreeNode.getRegionAlias();
            RegionNode regionNode = regionNodeMap.get(regionAlias);
            if (regionNode == null) {
                regionNode = new RegionNode(devTreeNode);
                regionNodeMap.put(regionAlias, regionNode);
            }
            List<FacNode> sites = regionNode.getSites();
            FacNode matchFac = null;
            for (FacNode site : sites) {
                if (site.getFacAlias().equals(devTreeNode.getFacAlias())) {
                    matchFac = site;
                    break;
                }
            }
            if (matchFac == null) {
                matchFac = new FacNode(devTreeNode);
                regionNode.getSites().add(matchFac);
            }
            List<DevNode> dev = matchFac.getDev();
            dev.add(new DevNode(devTreeNode.getDevAlias(), devTreeNode.getDevName()));
        }
        return new ArrayList<>(regionNodeMap.values());
    }

    /**
     * @param regionAlias 区域别名
     * @return 获取信号总量
     */
    public SignalResp getSignalData(String regionAlias) {
        //如果regionAlias不存在，则默认返回所有
        List<RegionNode> regionNodeList = sqlite3Template.selectList("DashboardSQL.qryRegionList", regionAlias);
        if (CollectionUtils.isEmpty(regionNodeList)) {
            regionAlias = "";
        }
        SignalResp signalResp = sqlite3Template.selectOne("DashboardSQL.qrySignalNum", regionAlias);
        Long missNum = sqlite3Template.selectOne("DashboardSQL.qryDataMissNum", regionAlias);
        if (signalResp != null && signalResp.getTheoryCollSignalNum() != null && missNum != null) {
            signalResp.setRealCollSignalNum(Math.max(signalResp.getTheoryCollSignalNum() - missNum, 0));
        }
        return signalResp;
    }

    /**
     * @param indexWeights 指标权重
     * @param regionAlias  区域别名
     * @param st           开始时间
     * @param et           结束时间
     * @param isDay        是否是日指标
     * @return 获取时间范围内总体数据质量
     */
    private double getTotalDq(List<IndexWeight> indexWeights, String regionAlias, String st, String et, Boolean isDay) {
        Map<String, String> params = new HashMap<>(4);
        params.put("st", st);
        params.put("et", et);
        params.put("region_alias", regionAlias);
        params.put("cur_day", isDay ? "1" : "0");
        ErrData total = sqlite3Template.selectOne("DashboardSQL.qryDqTotal", params);
        if (total == null) {
            return 0.0;
        }
        TotalDqIndex dqIndex = new TotalDqIndex();
        calcOneRecordDq(total, indexWeights, dqIndex);
        return dqIndex.getTotalDq();
    }

    public DqTotalResp getDqTotal(String regionAlias) {
        List<IndexWeight> indexWeights = sqlite3Template.selectList("DashboardSQL.qryIndexWeight");
        if (indexWeights.size() != 3) {
            throw new RuntimeException("weight index number is not 3.");
        }
        //如果regionAlias不存在，则默认返回所有
        List<RegionNode> regionNodeList = sqlite3Template.selectList("DashboardSQL.qryRegionList", regionAlias);
        if (CollectionUtils.isEmpty(regionNodeList)) {
            regionAlias = "";
        }
        DqTotalResp resp = new DqTotalResp();
        String occurTime = getViewOccurTime();
        String yearSt = getStTime(occurTime, "yyyy");
        resp.setYear(getTotalDq(indexWeights, regionAlias, yearSt, occurTime, false));
        String monthSt = getStTime(occurTime, "yyyy-MM");
        resp.setMonth(getTotalDq(indexWeights, regionAlias, monthSt, occurTime, false));
        String daySt = getStTime(occurTime, "yyyy-MM-dd");
        resp.setDay(getTotalDq(indexWeights, regionAlias, daySt, occurTime, true));
        return resp;
    }

    /**
     * 数据质量新报表
     *
     * @param params 前端传入的查询请求参数
     * @return 新的数据质量报表结果
     */
    public List<HashMap<String, Object>> newReport(Map params) {
        // 根据聚合项生成不同的查询列与聚合列参数
        String groupItem = (String) params.get("group_item");

        StringBuilder queryCol = new StringBuilder("");
        StringBuilder groupCol = new StringBuilder("");
        StringBuilder orderCol = new StringBuilder("");
        StringBuilder outerQryCol = new StringBuilder("");
        String isWtg = "false";
        //如果前台没有指定排序列，则默认按 时间 + 风机/风场 升序排序
        Boolean hasOrder = false;
        String order_cols_ori = null==params.get("order_cols") ?"":params.get("order_cols")+"";
        if (!org.springframework.util.StringUtils.isEmpty(order_cols_ori)) {
            hasOrder = true;
        }
        params.put("is_region", "false");
        params.put("is_month_year", "false");

        for (String groupItemEach : groupItem.split(",")) {
            NewGroupItemEnum groupItemOne = NewGroupItemEnum.valueOf(groupItemEach.trim().toUpperCase());
            if (NewGroupItemEnum.REGION_NAME.equals(groupItemOne)) {
                params.put("is_region", "true");
            }
            if (groupItemOne.isMonthOrYear()) {
                params.put("is_month_year", "true");
            }
            String end_time = groupItemOne.getNoIncludeTime((String) params.get("end_time"));
            params.put("end_time", end_time);
            String queryItemCol;
            outerQryCol.append(groupItemOne.getOuterQryCol()).append(",");
            if (DBTYPE_MYSQL == dbConfig.getIsMysql()) {
                queryItemCol = groupItemOne.getMysqlQueryCol();
            } else if (DBTYPE_FDB == dbConfig.getIsMysql()) {
                queryItemCol = groupItemOne.getQueryCol();
            } else {
                throw new RuntimeException("spring.datasource.dq.isMysql目前只支持MySQL或者FDB两种数据类型");
            }
            if (queryItemCol != null) {
                queryCol.append(queryItemCol).append(",");
            }
            if (groupItemOne.getGroupCol() != null) {
                groupCol.append(groupItemOne.getGroupCol()).append(",");
            }
            if (NewGroupItemEnum.WTG_NAME.equals(groupItemOne)) {
                isWtg = "true";
            }
            String orderItemCol = groupItemOne.getOrderCol();
            if (!hasOrder && orderItemCol != null) {
                orderCol.append(groupItemOne.getOrderCol()).append(",");
            }
        }
        params.put("is_wtg", isWtg);
        if (queryCol.length() > 0) {
            queryCol.deleteCharAt(queryCol.length() - 1);
        }
        if (groupCol.length() > 0) {
            groupCol.deleteCharAt(groupCol.length() - 1);
        }
        if (orderCol.length() > 0) {
            orderCol.deleteCharAt(orderCol.length() - 1);
        }
        params.put("queryCol", queryCol);
        params.put("groupCol", groupCol);
        if (hasOrder) {
            if (order_cols_ori.contains("desc")) {
                params.put("orderCol", order_cols_ori + ",totalIntegratedRate desc");
            } else {
                params.put("orderCol", order_cols_ori + ",totalIntegratedRate asc");
            }
        } else {
            params.put("orderCol", orderCol);
        }
        outerQryCol.deleteCharAt(outerQryCol.length() - 1);
        params.put("outerQryCol", outerQryCol);
        // 设置分页参数
        setPageParam(params);
        // 权重获取
        List<IndexWeight> indexWeights = sqlite3Template.selectList("DashboardSQL.qryIndexWeight");
        if (indexWeights.size() != 3) {
            throw new RuntimeException("weight index number is not 3.");
        }
        double integratedRateW = 0.0, correctnessW = 0.0, validity = 0.0;
        for (IndexWeight indexWeight : indexWeights) {
            String indexName = indexWeight.getIndexName();
            if (DqIndexEnum.INTEGRATED_RATE.name().equalsIgnoreCase(indexName)) {
                integratedRateW = indexWeight.getWeight();
            } else if (DqIndexEnum.CORRECTNESS.name().equalsIgnoreCase(indexName)) {
                correctnessW = indexWeight.getWeight();
            } else if (DqIndexEnum.VALIDITY.name().equalsIgnoreCase(indexName)) {
                validity = indexWeight.getWeight();
            }
        }
        params.put("int_w", integratedRateW);
        params.put("cor_w", correctnessW);
        params.put("validity_w", validity);
        // 设置分页参数
        setPageParam(params);

        List<HashMap<String, Object>> result = sqlite3Template.selectList("DashboardSQL.qryNewReport", params);
        // 每条记录添加行号
        appendRowNo(params, result);
        return result;
    }


    /**
     * @param result       记录
     * @param indexWeights 权重
     *                     计算每条记录的整体数据质量
     */
    private void calcTotalQq(List<HashMap<String, Object>> result, List<IndexWeight> indexWeights) {
        if (CollectionUtils.isEmpty(result)) {
            return;
        }
        for (HashMap<String, Object> oneRecord : result) {
            double dq = 0.0;
            for (IndexWeight indexWeight : indexWeights) {
                String indexName = indexWeight.getIndexName();
                if (DqIndexEnum.INTEGRATED_RATE.name().equalsIgnoreCase(indexName)) {
                    String value = (String) oneRecord.get("totalIntegratedRate");
                    if (StringUtils.isNotBlank(value)) {
                        dq += indexWeight.getWeight() * Double.parseDouble(value);
                    }
                } else if (DqIndexEnum.CORRECTNESS.name().equalsIgnoreCase(indexName)) {
                    String value = (String) oneRecord.get("totalCorrectness");
                    if (StringUtils.isNotBlank(value)) {
                        dq += indexWeight.getWeight() * Double.parseDouble(value);
                    }
                } else if (DqIndexEnum.VALIDITY.name().equalsIgnoreCase(indexName)) {
                    String value = (String) oneRecord.get("totalValidity");
                    if (StringUtils.isNotBlank(value)) {
                        dq += indexWeight.getWeight() * Double.parseDouble(value);
                    }
                }
            }
            oneRecord.put("totalDq", EnvUtil.setPrecision(dq, 2));
        }
    }
}
