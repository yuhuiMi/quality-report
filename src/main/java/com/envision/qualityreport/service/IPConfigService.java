package com.envision.qualityreport.service;

import com.envision.qualityreport.exception.NoNeedLogException;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static com.envision.qualityreport.enums.RespCodeEnum.*;
import static com.envision.qualityreport.utils.EnvUtil.getRandNum;
import static com.envision.qualityreport.utils.EnvUtil.getRandUpper;

/**
 * IPConfigService
 *
 * @author yangkang
 * @date 2019/11/14
 */
//@Service
public class IPConfigService {

//    @Autowired
    private SqlSessionTemplate sqlite3Template;

    /**
     * 查询节点信息（包含父节点名）
     * @return
     */
    public List<Map<String, Object>> nodeInfoQuery() {
        List<Map<String, Object>> nodeInfoList = sqlite3Template.selectList("IPConfigSQL.qryNodeInfo");
        return nodeInfoList;
    }

    /**
     * 更新节点信息
     * @param params
     */
    public void nodeInfoUpdate(Map params) {
        //产品说不用唯一性约束
//        int facNum = sqlite3Template.selectOne("IPConfigSQL.cntFacByIP", params);
//        if (facNum > 0)
//            throw new NoNeedLogException(CONSTRAINT_UNIQUE_FACIP);
        int updatedNum = sqlite3Template.update("IPConfigSQL.updNodeInfo", params);
        if (updatedNum == 0)
            throw new NoNeedLogException(UPDATE_NODEINFO_FAILURE);
    }

    /**
     * 删除集控节点
     * @param facAlias
     */
    @Transactional(propagation = Propagation.REQUIRED, transactionManager = "sqlite3TM", rollbackFor = Exception.class)
    public void nodeInfoDelete(String facAlias) {
        //先删除存在的节点映射关系
        sqlite3Template.delete("IPConfigSQL.delMToN", facAlias);
        int deletedNum = sqlite3Template.delete("IPConfigSQL.delNodeInfo", facAlias);
        if (deletedNum == 0)
            throw new NoNeedLogException(DELETE_NODEINFO_FAILURE);
    }

    /**
     * 新增集控节点
     * @param params
     */
    @Transactional(propagation = Propagation.REQUIRED, transactionManager = "sqlite3TM", rollbackFor = Exception.class)
    public void nodeInfoInsert(Map params) {
        //集控虚拟站点别名生成规则：VIRTUAL. + 旗下场站别名字母排序第一位. + 随机两位大写字母 + 随机三位数字
        String firstChildAlias = sqlite3Template.selectOne("IPConfigSQL.qryFirstChildNode");
        StringBuilder virtualFacAlias = new StringBuilder("VIRTUAL.");
        virtualFacAlias.append(firstChildAlias).append(".");
        virtualFacAlias.append(getRandUpper()).append(getRandUpper());
        virtualFacAlias.append(getRandNum(3));
        params.put("fac_alias", virtualFacAlias.toString());
        params.put("fac_name", "集控");
        params.put("fac_type", -1);
        //产品说不用唯一性约束
//        int facNum = sqlite3Template.selectOne("IPConfigSQL.cntFacByIP", params);
//        if (facNum > 0)
//            throw new NoNeedLogException(CONSTRAINT_UNIQUE_FACIP);
        int insertedNum1 = sqlite3Template.insert("IPConfigSQL.insNodeInfo", params);
        //后插入节点映射关系
        int insertedNum2 = sqlite3Template.insert("IPConfigSQL.insMToN", params);
        if (insertedNum1 == 0 || insertedNum2 == 0)
            throw new NoNeedLogException(INSERT_NODEINFO_FAILURE);
    }
}
