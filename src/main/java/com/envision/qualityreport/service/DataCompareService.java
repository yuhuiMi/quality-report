package com.envision.qualityreport.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.envision.qualityreport.exception.ReportException;
import com.envision.qualityreport.utils.HttpUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.NameValuePair;
import org.apache.http.protocol.HTTP;
import org.apache.poi.util.StringUtil;
import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;
import org.joda.time.LocalDateTime;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.PreDestroy;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.*;
import java.util.concurrent.*;

import static com.envision.qualityreport.enums.ConstantInterface.*;
import static com.envision.qualityreport.enums.RespCodeEnum.*;

/**
 * DataCompareService
 *
 * @author yangkang
 * @date 2019/11/15
 */
//@Service
public class DataCompareService {

//    @Autowired
    private SqlSessionTemplate sqlite3Template;

    //线程池
    public static ThreadPoolExecutor threadPoolExecutor = null;
//            = new ThreadPoolExecutor(CORE_POOL_SIZE, MAX_POOL_SIZE, KEEP_ALIVE_TIME, TimeUnit.MINUTES, new ArrayBlockingQueue<Runnable>(QUEUE_SIZE), new CustomizableThreadFactory("pool-ReqRdbThread-"), new ReqRdbAbortPolicy());
//
//    static {
//        threadPoolExecutor.allowCoreThreadTimeOut(true);
//    }

//    @PreDestroy
    public void preDestroy(){
        List<Runnable> unfinishedList = threadPoolExecutor.shutdownNow();
        for (Runnable unfinishedTask : unfinishedList){
            DataCompareService.ReqRdbThread unfinishedCompress = (DataCompareService.ReqRdbThread) unfinishedTask;
        }
    }

    /**
     * 查询间隔树（按风场和升压站分类）。 改了：按场站类型分类
     * @return
     */
    public Map<String, Object> bayInfoTree() {
        List<HashMap<String, Object>> bayInfoList = sqlite3Template.selectList("DataCompareSQL.qryBayInfoTree");
        if (CollectionUtils.isEmpty(bayInfoList))
            return null;
        HashMap<String, Object> totalTree = new HashMap<>();
        for (HashMap<String, Object> eachBay : bayInfoList){
            if (eachBay.get("fac_type") == null)
                throw new ReportException(FAC_OF_BAY_NOTEXISTS, new String[]{(String) eachBay.get("bay_name"), (String) eachBay.get("fac_alias")});
            int facType = (int) eachBay.get("fac_type");
            if (totalTree.get("fac_type_" + facType) == null){
                HashMap<String, HashMap<String, Object>> eachStationTypeMap = new HashMap<>();
                groupBayByFac(eachStationTypeMap, eachBay);
                totalTree.put("fac_type_" + facType, eachStationTypeMap);
            }else {
                HashMap<String, HashMap<String, Object>> eachStationTypeMap = (HashMap<String, HashMap<String, Object>>) totalTree.get("fac_type_" + facType);
                groupBayByFac(eachStationTypeMap, eachBay);
            }
        }
        for (String key : totalTree.keySet()){
            totalTree.put(key, new ArrayList<>(((HashMap)totalTree.get(key)).values()));
        }
        return totalTree;
    }

    /**
     * 按照场站对间隔分组
     * @param facMap
     * @param eachBay
     */
    private void groupBayByFac(HashMap<String, HashMap<String, Object>> facMap, HashMap<String, Object> eachBay) {
        String facAlias = (String) eachBay.get("fac_alias");
        if (facMap.containsKey(facAlias)) {
            ArrayList<HashMap<String, Object>> bays = (ArrayList<HashMap<String, Object>>) facMap.get(facAlias).get("bays");
            eachBay.remove("fac_alias");
            eachBay.remove("fac_name");
            eachBay.remove("fac_type");
            bays.add(eachBay);
        }else {
            HashMap<String, Object> eachFac = new HashMap<>();
            eachFac.put("fac_alias", eachBay.get("fac_alias"));
            eachFac.put("fac_name", eachBay.get("fac_name"));
            eachBay.remove("fac_alias");
            eachBay.remove("fac_name");
            eachBay.remove("fac_type");
            ArrayList<HashMap<String, Object>> bays = new ArrayList<>();
            bays.add(eachBay);
            eachFac.put("bays", bays);
            facMap.put(facAlias, eachFac);
        }
    }

    /**
     * 根据间隔别名查询测点（按遥测、遥信、电度分类）
     * @param bayAlias
     * @return
     */
    public Map<String, Object> observePointTree(String bayAlias) {
        HashMap<String, Object> totalTree = new HashMap<>();
        //遥测
        List<Object> ycList = sqlite3Template.selectList("DataCompareSQL.qryYcByBayAlias", bayAlias);
        //遥信
        List<Object> yxList = sqlite3Template.selectList("DataCompareSQL.qryYxByBayAlias", bayAlias);
        //电量（电度）
        List<Object> ddList = sqlite3Template.selectList("DataCompareSQL.qryDdByBayAlias", bayAlias);
        totalTree.put("yc", ycList);
        totalTree.put("yx", yxList);
        totalTree.put("dd", ddList);
        return totalTree;
    }

    public List<Map<String, Object>> realtimeDataNConfig(String pointAlias) throws Throwable {
        ConcurrentHashMap<String, ConcurrentHashMap<String, Object>> totalResult = getNodesToCompare(pointAlias);
        final ConcurrentHashMap<String, ConcurrentHashMap<String, Object>> totalResultFin = getNodesToCompare(pointAlias);
        final HashMap<String, HashMap<String, Object>> configInfo = getConfigMap();
        //多线程异步查询
        List<Future> futureList = new ArrayList<>();
        for (String facUscadaIp : totalResult.keySet()){
            ConcurrentHashMap<String, Object> eachNode = totalResult.get(facUscadaIp);
            //是否请求集控
            boolean isCenter = (Integer)eachNode.get("is_center") == 1;
            //1. 获取配置信息（这个服务接口是新增的，所以返回的异常信息比已有的实时数据服务接口返回的准确，所以放在前面）
            //1.1组装请求地址
            URI uri2;
            try {
                uri2 = new URI(HTTP_PROTOCAL + facUscadaIp + HTTP_PORT_SEPARATOR + RDB_SERVICE_PORT + RDB_SERVICE + RDB_S_GETCONFIG);
            } catch (URISyntaxException e) {
                throw new ReportException(URI_SYNTAX_EXCEPTION, new String[]{HTTP_PROTOCAL + facUscadaIp + HTTP_PORT_SEPARATOR + RDB_SERVICE_PORT + RDB_SERVICE + RDB_S_GETCONFIG});
            }
            //1.2组装请求参数
            JSONArray pointList = new JSONArray();
            pointList.add(pointAlias);
            JSONObject jsonBody2 = new JSONObject();
            jsonBody2.put("point_list", pointList);
            //1.3异步发起请求
            futureList.add(threadPoolExecutor.submit(new ReqRdbThread(uri2, jsonBody2, isCenter, eachNode, new RespJsonHandler() {
                @Override
                public void handle(JSONObject respJson, ConcurrentHashMap<String, Object> resultNode) {
                    //1.4处理封装返回的测点配置
                    JSONArray data = respJson.getJSONArray("data");
                    if (data != null && data.size() > 0){
                        JSONObject respData = (JSONObject) data.get(0);
                        respData.remove("point_alias");
                        JSONObject acceptParam = respData.getJSONObject("accept_param");
                        if (acceptParam != null){
                            //配置动态解析_接收参数添加中文
                            parseConfig(acceptParam, configInfo, "accept_param.");
                        }
                        JSONArray forwardParamList = respData.getJSONArray("forward_param_list");
                        if (forwardParamList != null){
                            ListIterator<Object> iterator = forwardParamList.listIterator();
                            while (iterator.hasNext()){
                                JSONObject eachForwardParam = (JSONObject) iterator.next();
                                String ipAddr = (String) eachForwardParam.get("ip_addr");
                                if (totalResultFin.containsKey(ipAddr)){
                                    eachForwardParam.put("node_name", totalResultFin.get(ipAddr).get("node_name"));
                                    //配置动态解析_转发参数添加中文
                                    parseConfig(eachForwardParam, configInfo, "forward_param_list.");
                                }else {
                                    iterator.remove();
                                }
                            }
                        }
                        resultNode.put("config", respData);
                    }
                }
            })));
            //2. 获取实时数据
            //2.1组装请求地址
            URI uri;
            try {
                uri = new URI(HTTP_PROTOCAL + facUscadaIp + HTTP_PORT_SEPARATOR + RDB_SERVICE_PORT + RDB_SERVICE + RDB_S_REALDATA);
            } catch (URISyntaxException e) {
                throw new ReportException(URI_SYNTAX_EXCEPTION, new String[]{HTTP_PROTOCAL + facUscadaIp + HTTP_PORT_SEPARATOR + RDB_SERVICE_PORT + RDB_SERVICE + RDB_S_REALDATA});
            }
            //2.2组装请求参数
            JSONObject alias = new JSONObject();
            alias.put("alias", pointAlias);
            JSONArray points = new JSONArray();
            points.add(alias);
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("points", points);
            //2.3发起异步请求
            futureList.add(threadPoolExecutor.submit(new ReqRdbThread(uri, jsonBody, isCenter, eachNode, new RespJsonHandler() {
                @Override
                public void handle(JSONObject respJson, ConcurrentHashMap<String, Object> resultNode) {
                    //2.4处理封装返回的测点实时数据
                    JSONArray data = respJson.getJSONArray("data");
                    if (data != null && data.size() > 0)
                        resultNode.put("realtime", data.get(0));
                }
            })));
            eachNode.remove("is_center");
        }
        for (Future eachFuture : futureList) {
            try {
                eachFuture.get();
            } catch (ExecutionException e) {
                //ExecutionException会包装子线程抛出的异常，getCause可以还原子线程原始异常
                throw e.getCause();
            }
        }
        return new ArrayList<Map<String, Object>>(totalResult.values());
    }

    private void parseConfig(JSONObject originalConfig, HashMap<String, HashMap<String, Object>> configInfo, String prefixKey) {
        for (String eachConfig : originalConfig.keySet()) {
            String configKey = prefixKey + eachConfig;
            if (configInfo.containsKey(configKey)) {
                HashMap<String, Object> theConfig = configInfo.get(configKey);
                JSONObject wrappedConfig = new JSONObject();
                wrappedConfig.put("name", theConfig.get("config_name"));
                wrappedConfig.put("value", originalConfig.get(eachConfig));
                wrappedConfig.put("order", theConfig.get("order_num"));
                originalConfig.put(eachConfig, wrappedConfig);
            } else {
                originalConfig.remove(configKey);
            }
        }
    }

    private ConcurrentHashMap<String, ConcurrentHashMap<String, Object>> getNodesToCompare(String pointAlias){
        ConcurrentHashMap<String, ConcurrentHashMap<String, Object>> totalResult = new ConcurrentHashMap<>();
        String facAlias = pointAlias.split("\\.")[0];
        List<ConcurrentHashMap<String, Object>> nodeList = sqlite3Template.selectList("DataCompareSQL.qryNodesByFac", facAlias);
        //校验IP不为空
        if (!CollectionUtils.isEmpty(nodeList)){
            for (ConcurrentHashMap<String, Object> eachNode : nodeList){
                String facUscadaIp = (String) eachNode.get("fac_uscada_ip");
                if (StringUtils.isEmpty(facUscadaIp))
                    throw new ReportException(FACIP_NOT_CONFIG, new String[]{(String) eachNode.get("node_name")});
                totalResult.put(facUscadaIp, eachNode);
            }
        }
        return totalResult;
    }

    private HashMap<String, HashMap<String, Object>> getConfigMap(){
        HashMap<String, HashMap<String, Object>> configInfo = new HashMap<>();
        List<HashMap<String, Object>> configList = sqlite3Template.selectList("DataCompareSQL.qryConfigInfo");
        if (!CollectionUtils.isEmpty(configList)){
            for (HashMap<String, Object> eachConfig : configList){
                String configKey = (String) eachConfig.get("config_key");
                configInfo.put(configKey, eachConfig);
            }
        }
        return configInfo;
    }

    private JSONObject reqRdbService(URI uri, JSONObject jsonBody, boolean isCenter){
        //发送请求
        String respStr = HttpUtil.doPost(isCenter, uri, jsonBody);
        JSONObject respJson = null;
        try{
            respJson = JSON.parseObject(respStr);
        } catch (JSONException e){
            // 解析错误，返回的报文不是json格式
            throw new ReportException(HTTPRESP_NOT_JSON, new String[]{respStr, "POST " + uri.toString() + " 200", jsonBody.toString()});
        }
        if (respJson == null)
            throw new ReportException(HTTPRESP_EMPTY, new String[]{"POST " + uri.toString() + " 200", jsonBody.toString()});
        //解析请求返回的json
        try{
            String code = String.valueOf(respJson.get("code"));
            if (!"10000".equals(code)) {
                String message = (String) (respJson.get("message") != null ? respJson.get("message") : (respJson.get("msg") != null ? respJson.get("msg") : ""));
                throw new ReportException(HTTPCLIENT_OTHER_EXCEPTION, new String[]{message, "POST " + uri.toString() + " 200", jsonBody.toString()});
            }
            //因为结构不一致，所以返回该json至上层处理
            return respJson;
        } catch (NullPointerException | ClassCastException e){
            throw new ReportException(HTTPRESP_NOT_AGREED, new String[]{e.getMessage(), respStr, "POST " + uri.toString() + " 200", jsonBody.toString()});
        }
    }

    public List<Map<String,Object>> historyData(String pointAlias, String date) throws Throwable {
        final boolean isYx = (int)sqlite3Template.selectOne("DataCompareSQL.qryIsYx", pointAlias) > 0 ? true : false;
        ConcurrentHashMap<String, ConcurrentHashMap<String, Object>> totalResult = getNodesToCompare(pointAlias);
        String facAlias = pointAlias.split("\\.")[0];
        Double tzOffset = sqlite3Template.selectOne("DataCompareSQL.qryTzOffsetByBayFac", facAlias);
        int millisOffset = 0;
        if (tzOffset != null) {
            millisOffset = (int) (tzOffset * 3600 * 1000);
        }
        DateTime startTime = new DateTime(date, DateTimeZone.forOffsetMillis(millisOffset)).withTimeAtStartOfDay();
        DateTime endTime = new DateTime(date, DateTimeZone.forOffsetMillis(millisOffset)).plusDays(1).withTimeAtStartOfDay();
        //多线程异步查询
        List<Future> futureList = new ArrayList<>();
        for (String facUscadaIp : totalResult.keySet()){
            ConcurrentHashMap<String, Object> eachNode = totalResult.get(facUscadaIp);
            //是否请求集控
            boolean isCenter = (Integer)eachNode.get("is_center") == 1;
            //1. 获取历史数据
            //组装请求地址
            URI uri;
            try {
                uri = new URI(HTTP_PROTOCAL + facUscadaIp + HTTP_PORT_SEPARATOR + RDB_SERVICE_PORT + RDB_SERVICE + RDB_S_HISDATA);
            } catch (URISyntaxException e) {
                throw new ReportException(URI_SYNTAX_EXCEPTION, new String[]{HTTP_PROTOCAL + facUscadaIp + HTTP_PORT_SEPARATOR + RDB_SERVICE_PORT + RDB_SERVICE + RDB_S_HISDATA});
            }
            //组装请求参数
            JSONArray pointList = new JSONArray();
            pointList.add(pointAlias);
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("point_list", pointList);
            jsonBody.put("start_time_utc", new DateTime(startTime, DateTimeZone.UTC).toString("yyyy-MM-dd HH:mm:ss"));
            jsonBody.put("end_time_utc", new DateTime(endTime, DateTimeZone.UTC).toString("yyyy-MM-dd HH:mm:ss"));
            //发起异步请求
            futureList.add(threadPoolExecutor.submit(new ReqRdbThread(uri, jsonBody, isCenter, eachNode, new RespJsonHandler() {
                @Override
                public void handle(JSONObject respJson, ConcurrentHashMap<String, Object> resultNode) {
                    //处理封装返回的测点历史数据
                    JSONArray pointListRsp = respJson.getJSONArray("point_list");
                    if (pointListRsp != null && pointListRsp.size() > 0) {
                        JSONObject onePoint = (JSONObject) pointListRsp.get(0);
                        JSONArray hisDataList = onePoint.getJSONArray("data");
                        if (hisDataList != null) {
                            ListIterator<Object> iterator = hisDataList.listIterator();
                            while (iterator.hasNext()) {
                                JSONObject eachHisData = (JSONObject) iterator.next();
                                //TODO 这边没有考虑集控和站端和数据质量平台不同时区的情况，以后如果接了国外订单再改，取occur_time_utc来转换
                                String occurDateTime = (String) eachHisData.get("occur_time");
                                eachHisData.put("time", occurDateTime.substring(11));
                                eachHisData.remove("occur_time");
                                eachHisData.remove("occur_time_utc");
                            }
                            //前端要求--最后一个时间如果是00:00的话改为24:00；
                            //改了：跟c++那边约定左闭右开，不会有两个00:00点了。
//                            JSONObject lastJson = (JSONObject) hisDataList.get(hisDataList.size() - 1);
//                            String lastTime = (String) lastJson.get("time");
//                            if ("00:00".equals(lastTime))
//                                lastJson.put("time", "24:00");
                            //前端要求--如果是遥信历史数据，需要把第一个点改为00:00
                            if (isYx){
                                JSONObject firstJson = (JSONObject) hisDataList.get(0);
                                firstJson.put("time", "00:00");
                            }
                            resultNode.put("history", hisDataList);
                        }
                    }
                }
            })));
            eachNode.remove("fac_uscada_ip");
            eachNode.remove("is_center");
        }
        for (Future eachFuture : futureList) {
            try {
                eachFuture.get();
            } catch (ExecutionException e) {
                //ExecutionException会包装子线程抛出的异常，getCause可以还原子线程原始异常
                throw e.getCause();
            }
        }
        return new ArrayList<Map<String, Object>>(totalResult.values());
    }

    //内部类：异步请求类
    @AllArgsConstructor
    class ReqRdbThread implements Callable {
        private URI uri;
        private JSONObject jsonBody;
        private boolean isCenter;
        private ConcurrentHashMap<String, Object> resultNode;
        private RespJsonHandler respJsonHandler;

        @Override
        public Object call() throws Exception {
            JSONObject respJson = reqRdbService(uri, jsonBody, isCenter);
            try{
                respJsonHandler.handle(respJson, resultNode);
            } catch (NullPointerException | ClassCastException e){
                throw new ReportException(HTTPRESP_NOT_AGREED, new String[]{e.getMessage(), respJson.toJSONString(), "POST " + uri.toString() + " 200", jsonBody.toString()});
            }
            return null;
        }
    }

    //内部接口：返回结果处理的抽象接口
    interface RespJsonHandler {
        void handle(JSONObject respJson, ConcurrentHashMap<String, Object> resultNode);
    }

    //内部类：当分解后的请求数量超过异步请求线程池当前设定时，拒绝服务并抛出异常
    static class ReqRdbAbortPolicy implements RejectedExecutionHandler {

        @Override
        public void rejectedExecution(Runnable r, ThreadPoolExecutor e) {
            throw new ReportException(REJECTED_EXECUTION_EXCEPTION);
        }
    }
}
