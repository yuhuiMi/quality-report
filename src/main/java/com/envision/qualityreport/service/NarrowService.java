package com.envision.qualityreport.service;

import lombok.Getter;
import lombok.Setter;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * NarrowService
 *
 * @author yangkang
 * @date 2019/9/20
 */
//@Service
public class NarrowService {

//    @Autowired
    private SqlSessionTemplate sqlite3Template;

    @Value("${quartz.narrowJobEnable}")
    @Getter
    @Setter
    private Boolean narrowJobEnable = true;

    private Long threshold = 999999999L;

    public boolean needNarrow(){
        Long maxHitNum = sqlite3Template.selectOne("FaultDealSQL.qryMaxHitNum");
        if (maxHitNum != null && maxHitNum.compareTo(threshold) >= 0)
            return true;
        return false;
    }

    @Transactional(propagation = Propagation.REQUIRED, transactionManager = "sqlite3TM", rollbackFor = Exception.class)
    public void narrowHitNum(){
        sqlite3Template.update("FaultDealSQL.updNarrowHitNum");
    }
}
