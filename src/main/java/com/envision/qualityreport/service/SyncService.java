package com.envision.qualityreport.service;

import com.envision.qualityreport.dynamic.DynamicDataSourceContextHolder;
import com.envision.qualityreport.dynamic.DynamicDsProps;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * SyncService
 *
 * @author yangkang
 * @date 2019/4/28
 */
//@Service
@Slf4j
public class SyncService {

    @Value("${quartz.extractScadaEnable}")
    @Getter
    @Setter
    private Boolean enableExtract = true;

//    @Autowired
    private SqlSessionTemplate sqlite3Template;

//    @Autowired
    private SqlSessionTemplate uscadaTemplate;

//    @Autowired
    private DynamicDsProps dynamicDsProps;

    public static AtomicBoolean processFlag = new AtomicBoolean(false);

    public void startSync(){
        List<String> dbKeys = dynamicDsProps.getDbKeys();
        for(String dbKey: dbKeys){
            DynamicDataSourceContextHolder.set(dbKey);
            try {
                log.info("同步开始 Sync Start-----" + new DateTime().toString("HH:mm:ss.SSS"));
                //将测试或生产的sqlite数据文件取到本地调试时, 为防止同步后数据被污染, 可以暂且注释掉
                syncWtg();
                syncFac();
                syncBay();
                syncYc();
                syncYx();
                syncDd();
                log.info("同步结束 Sync End-----" + new DateTime().toString("HH:mm:ss.SSS"));
            } catch (Exception e){
                log.error("同步风机及参数出错 Sync Error!!!!", e);
            }
            DynamicDataSourceContextHolder.clear();
        }

    }

    @Transactional(propagation = Propagation.REQUIRED, transactionManager = "sqlite3TM", rollbackFor = Exception.class)
    public void syncWtg(){
        // 1. 取的 USCADA 数据库风机数据
        List<HashMap<String, Object>> wtgList = uscadaTemplate.selectList("SyncSQL.queryWtgNParams");
        // 2. 删除 SQLite 数据库中不存在于 USCADA 数据库的风机
//        sqlite3Template.delete("WtgInfoSQL.delWtg", wtgList);
        // 3. 插入 SQLite 数据库中不存在的风机 或 更新 SQLite 数据库中存在的风机
        if (!CollectionUtils.isEmpty(wtgList)) {
            sqlite3Template.update("WtgInfoSQL.insOrUpdWtg",wtgList);
        }
    }

    @Transactional(propagation = Propagation.REQUIRED, transactionManager = "sqlite3TM", rollbackFor = Exception.class)
    public void syncFac(){
        // 1. 取的 USCADA 数据库场站（风场 + 升压站）数据。 改了：除了虚厂站都同步过来
        List<HashMap<String, Object>> facList = uscadaTemplate.selectList("SyncSQL.qryFacInfo");
        // 2. 删除 SQLite 数据库中不存在于 USCADA 数据库的场站（集控为虚拟站点，不做同步）
//        sqlite3Template.delete("WtgInfoSQL.delFac", facList);
        // 2.1 删除站点父子关系映射里不存在的站点
//        sqlite3Template.delete("WtgInfoSQL.delFacInherit", facList);
        // 3. 插入 SQLite 数据库中不存在的场站 或 更新 SQLite 数据库中存在的场站（集控为虚拟站点，不做同步）
        if (!CollectionUtils.isEmpty(facList)) {
            sqlite3Template.update("WtgInfoSQL.insOrUpdFac", facList);
            // 4. 默认生成一条集控虚站点
            if ((int) sqlite3Template.selectOne("WtgInfoSQL.cntVirtualFac") == 0) {
                HashMap<String, Object> virtualFac = new HashMap<>();
                //集控虚拟站点别名生成规则：VIRTUAL. + 旗下场站别名字母排序第一位. + 随机两位大写字母 + 随机三位数字
                HashMap<String, Object> firstFacInfo = facList.get(0);
                StringBuilder virtualFacAlias = new StringBuilder("VIRTUAL.");
                virtualFacAlias.append(firstFacInfo.get("fac_alias")).append(".");
                virtualFacAlias.append((char)(Math.random() * 26 + 'A')).append((char)(Math.random() * 26 + 'A'));
                virtualFacAlias.append((int)(Math.random() * 1000));
                virtualFac.put("fac_alias", virtualFacAlias.toString());
                virtualFac.put("fac_name", "集控");
                virtualFac.put("node_name", "集控");
                virtualFac.put("fac_type", -1);
                virtualFac.put("tz_offset", firstFacInfo.get("tz_offset"));
                LinkedList<HashMap> virtualFacList = new LinkedList<>();
                virtualFacList.add(virtualFac);
                sqlite3Template.update("WtgInfoSQL.insOrUpdFac", virtualFacList);
                // 4.1 自动生成该集控虚拟站点与其他所有站端的映射关系
                HashMap<String, Object> mToN = new HashMap<>();
                mToN.put("n_fac_alias", virtualFacAlias.toString());
                mToN.put("m_fac_list", facList);
                sqlite3Template.update("WtgInfoSQL.insFacInherit", mToN);
            }else {
                // 4.2 如果已经有集控节点，则为每个集控节点添加新增的站端作为子节点
                sqlite3Template.insert("WtgInfoSQL.insFacInherit2");
            }
        }
    }

    @Transactional(propagation = Propagation.REQUIRED, transactionManager = "sqlite3TM", rollbackFor = Exception.class)
    public void syncBay(){
        List<HashMap> stationAliasList = sqlite3Template.selectList("WtgInfoSQL.qryStationFacAlias");
        HashMap<String, Object> params = new HashMap<>();
        params.put("stationAliasList", stationAliasList);
        // 1. 取的 USCADA 数据库间隔（风机和升压站设备）数据。 改了：除了虚厂站的间隔都同步过来
        List<HashMap<String, Object>> bayList = uscadaTemplate.selectList("SyncSQL.qryBayInfo", params);
        // 2. 删除 SQLite 数据库中不存在于 USCADA 数据库的间隔
//        sqlite3Template.delete("WtgInfoSQL.delBay", bayList);
        // 3. 插入 SQLite 数据库中不存在的间隔 或 更新 SQLite 数据库中存在的间隔
        if (!CollectionUtils.isEmpty(bayList))
            sqlite3Template.update("WtgInfoSQL.insOrUpdBay", bayList);
    }

    @Transactional(propagation = Propagation.REQUIRED, transactionManager = "sqlite3TM", rollbackFor = Exception.class)
    public void syncYc(){
        //数据量比较大，本身有多余的场站统计站点，不追求全量更新，而且实际情况应该是变动比较少，所以从USCADA库分页取数据过来比较更新与插入，不会删除
        //所以测试切换数据源的时候，最好手动全表删除
        List<HashMap> stationAliasList = sqlite3Template.selectList("WtgInfoSQL.qryStationFacAlias");
        List<HashMap<String, Object>> ycList;
        int startNum = 0;
        HashMap<String, Object> params = new HashMap<>();
        params.put("stationAliasList", stationAliasList);
        params.put("startNum", startNum);
        do {
            ycList = uscadaTemplate.selectList("SyncSQL.qryYcDefine", params);
            if (ycList.size() > 0){
                sqlite3Template.update("WtgInfoSQL.insYcPage", ycList);
                startNum += 2000;
                params.put("startNum", startNum);
            }
        }while (ycList.size() == 2000);
    }

    @Transactional(propagation = Propagation.REQUIRED, transactionManager = "sqlite3TM", rollbackFor = Exception.class)
    public void syncYx(){
        //数据量比较大，本身有多余的场站统计站点，不追求全量更新，而且实际情况应该是变动比较少，所以从USCADA库分页取数据过来比较更新与插入，不会删除
        //所以测试切换数据源的时候，最好手动全表删除
        List<HashMap> stationAliasList = sqlite3Template.selectList("WtgInfoSQL.qryStationFacAlias");
        List<HashMap<String, Object>> yxList;
        int startNum = 0;
        HashMap<String, Object> params = new HashMap<>();
        params.put("stationAliasList", stationAliasList);
        params.put("startNum", startNum);
        do {
            yxList = uscadaTemplate.selectList("SyncSQL.qryYxDefine", params);
            if (yxList.size() > 0){
                sqlite3Template.update("WtgInfoSQL.insYxPage", yxList);
                startNum += 2000;
                params.put("startNum", startNum);
            }
        }while (yxList.size() == 2000);
    }

    @Transactional(propagation = Propagation.REQUIRED, transactionManager = "sqlite3TM", rollbackFor = Exception.class)
    public void syncDd(){
        //数据量比较大，本身有多余的场站统计站点，不追求全量更新，而且实际情况应该是变动比较少，所以从USCADA库分页取数据过来比较更新与插入，不会删除
        //所以测试切换数据源的时候，最好手动全表删除
        List<HashMap> stationAliasList = sqlite3Template.selectList("WtgInfoSQL.qryStationFacAlias");
        List<HashMap<String, Object>> ddList;
        int startNum = 0;
        HashMap<String, Object> params = new HashMap<>();
        params.put("stationAliasList", stationAliasList);
        params.put("startNum", startNum);
        do {
            ddList = uscadaTemplate.selectList("SyncSQL.qryDdDefine", params);
            if (ddList.size() > 0){
                sqlite3Template.update("WtgInfoSQL.insDdPage", ddList);
                startNum += 2000;
                params.put("startNum", startNum);
            }
        }while (ddList.size() == 2000);
    }
}
