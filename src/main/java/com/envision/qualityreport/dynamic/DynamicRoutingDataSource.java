package com.envision.qualityreport.dynamic;

import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;


/**
 * @author hao.luo
 */
@Slf4j
public class DynamicRoutingDataSource extends AbstractRoutingDataSource {

    @Override
    protected Object determineCurrentLookupKey() {
        if(logger.isInfoEnabled()){
            logger.info("当前数据源=" + DynamicDataSourceContextHolder.get());
        }
        return DynamicDataSourceContextHolder.get();
    }
}
