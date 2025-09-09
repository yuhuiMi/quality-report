package com.envision.qualityreport.config;

import com.alibaba.druid.pool.DruidDataSource;
import com.envision.qualityreport.dynamic.DynamicDsProps;
import com.envision.qualityreport.dynamic.DynamicRoutingDataSource;
import com.envision.qualityreport.utils.EnvUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.poi.util.StringUtil;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.util.CollectionUtils;

import javax.sql.DataSource;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static com.envision.qualityreport.enums.ConstantInterface.*;

/**
 * DataSourceConfig
 * 数据源(包括获取数据库密码)、连接池的自定义配置
 *
 * @author yangkang
 * @date 2019/4/28
 */
@Configuration
@EnableTransactionManagement(proxyTargetClass = true)
@Slf4j
public class DataSourceConfig {

//    获取外置配置
//    @Bean
//    public static PropertySourcesPlaceholderConfigurer yamlProperties(){
//        PropertySourcesPlaceholderConfigurer configurer = new PropertySourcesPlaceholderConfigurer();
//        YamlPropertiesFactoryBean yaml = new YamlPropertiesFactoryBean();
//        yaml.setResources(new FileSystemResource(System.getenv("PRJHOME") + "/config/web_sys/BaoReportCalc.yml"));
//        configurer.setProperties(yaml.getObject());
//        return configurer;
//    }

    @Bean(name = "uscadaMasterDS")
    @ConfigurationProperties(prefix = "spring.datasource.uscada")
    @DependsOn({"envUtil"})
    public DruidDataSource uscadaDataSource(@Value("${spring.profiles.active}") String proEnv, @Value("${spring.datasource.uscada.username}") String userName){
        DruidDataSource dataSource = new DruidDataSource();
        if (!"dev".equals(proEnv)){
            dataSource.setUrl(InitProperties.getJdbcUrl());
        }
//        dataSource.setPassword(InitProperties.getPassword("os:" + userName));
        dataSource.setPassword(new EnvUtil().getDatabasePW(userName));
        //TODO YK 上面测试！待还原！
        return dataSource;
    }

    @Bean(name = "uscadaDS")
    @DependsOn({"envUtil"})
    @ConditionalOnBean(DynamicDsProps.class)
    public DataSource dynamicDataSource(@Qualifier("uscadaMasterDS") DruidDataSource uscadaMasterDS, @Qualifier("dynamicDsProps") DynamicDsProps dynamicDsProps) {
        DynamicRoutingDataSource dataSource = new DynamicRoutingDataSource();
        Map<String, DynamicDsProps.DBPorp> dbList = dynamicDsProps.getDbList();
        if(CollectionUtils.isEmpty(dbList)){
            dataSource.setDefaultTargetDataSource(uscadaMasterDS);
            Map<Object, Object> dataSourceMap = new HashMap<>(1);
            dataSourceMap.put(dynamicDsProps.getMasterKey(), uscadaMasterDS);
            dynamicDsProps.getDbKeys().add(dynamicDsProps.getMasterKey());
            dataSource.setTargetDataSources(dataSourceMap);
        }else{
            Map<Object, Object> dataSourceMap = new HashMap<>(32);
            for(Map.Entry<String, DynamicDsProps.DBPorp> oneDb : dbList.entrySet()){
                DruidDataSource newOne = uscadaMasterDS.cloneDruidDataSource();
                String dbKey = oneDb.getKey();
                DynamicDsProps.DBPorp dbProp = oneDb.getValue();
                if(dbProp == null || StringUtils.isBlank(dbProp.getIp())){
                    continue;
                }
                String dbPort = System.getenv("DB_PORT");
                if (org.apache.commons.lang3.StringUtils.isBlank(dbPort)) {
                    dbPort = "3306";
                }
                String url = "jdbc:mysql://" + dbProp.getIp() + ":"+dbPort+"" + "/envision?useUnicode=true&characterEncoding=utf-8&failOverReadOnly=false&autoReconnect=true";
                newOne.setUrl(url);
                if(StringUtils.isNotBlank(dbProp.getUsername())){
                    newOne.setUsername(dbProp.getUsername());
                }
                if(StringUtils.isNotBlank(dbProp.getPassword())){
                    newOne.setUsername(dbProp.getPassword());
                }
                dataSourceMap.put(dbKey, newOne);
                dynamicDsProps.getDbKeys().add(dbKey);
            }
            dataSource.setTargetDataSources(dataSourceMap);
        }
        return dataSource;
    }

    @Bean(name = "uscadaSSF")
    public SqlSessionFactory uscadaSqlSessionFactory(@Qualifier("uscadaDS") DataSource dataSource) throws Exception {
        SqlSessionFactoryBean sqlSessionFactoryBean = new SqlSessionFactoryBean();
        sqlSessionFactoryBean.setDataSource(dataSource);
        sqlSessionFactoryBean.setMapperLocations(new PathMatchingResourcePatternResolver().getResources("classpath:sql/mysql/*SQL.xml"));
        org.apache.ibatis.session.Configuration configuration = new org.apache.ibatis.session.Configuration();
        configuration.setCallSettersOnNulls(true);
        sqlSessionFactoryBean.setConfiguration(configuration);
        return sqlSessionFactoryBean.getObject();
    }

    @Bean(name = "uscadaTemplate")
    public SqlSessionTemplate uscadaSqlSessionTemplate(@Qualifier("uscadaSSF") SqlSessionFactory sqlSessionFactory){
        return new SqlSessionTemplate(sqlSessionFactory);
    }

    @Bean(name = "uscadaTM")
    public DataSourceTransactionManager uscadaTransactionManager(@Qualifier("uscadaDS") DataSource dataSource){
        DataSourceTransactionManager transactionManager = new DataSourceTransactionManager();
        transactionManager.setDataSource(dataSource);
        return transactionManager;
    }

    /**
     * 下面的数据源不再支持sqlite，自动在MySQL与FDB之间切换
     * @param dbConfig
     * @return
     */
    @Bean(name = "sqlite3DS")
    @ConfigurationProperties(prefix = "spring.datasource.dq")
    @ConditionalOnBean(DbConfig.class)
    public DataSource sqlite3DataSource(@Qualifier("dbConfig") DbConfig dbConfig) {
        DruidDataSource dataSource = new DruidDataSource();
        DbConfig.DbProp props;
        if(DBTYPE_MYSQL == dbConfig.getIsMysql()) {
            props = dbConfig.getMysql();
            dataSource.setPassword(props.getPassword());
            dataSource.setUsername(props.getUsername());
        }else if (DBTYPE_FDB == dbConfig.getIsMysql()) {
            props = dbConfig.getFdb();
            dataSource.setMaxWait(10_000L);
        }else {
            throw new RuntimeException("spring.datasource.dq.isMysql目前只支持MySQL或者FDB两种数据类型");
        }
        dataSource.setUrl(props.getUrl());
        dataSource.setDriverClassName(props.getDriverClassName());
        return dataSource;
    }

    @Bean(name = "sqlite3SSF")
    public SqlSessionFactory sqlite3SqlSessionFactory(@Qualifier("sqlite3DS") DataSource dataSource, @Qualifier("dbConfig") DbConfig dbConfig) throws Exception {
        SqlSessionFactoryBean sqlSessionFactoryBean = new SqlSessionFactoryBean();
        sqlSessionFactoryBean.setDataSource(dataSource);
        if(DBTYPE_MYSQL == dbConfig.getIsMysql()){
            sqlSessionFactoryBean.setMapperLocations(new PathMatchingResourcePatternResolver().getResources("classpath:sql/t_mysql/*SQL.xml"));
        }else if (DBTYPE_FDB == dbConfig.getIsMysql()){
            sqlSessionFactoryBean.setMapperLocations(new PathMatchingResourcePatternResolver().getResources("classpath:sql/sqlite/*SQL.xml"));
        }else {
            throw new RuntimeException("spring.datasource.dq.isMysql目前只支持MySQL或者FDB两种数据库类型");
        }
        org.apache.ibatis.session.Configuration configuration = new org.apache.ibatis.session.Configuration();
        configuration.setCallSettersOnNulls(true);
        sqlSessionFactoryBean.setConfiguration(configuration);
        return sqlSessionFactoryBean.getObject();
    }

    @Bean(name = "sqlite3Template")
    public SqlSessionTemplate sqlite3SqlSessionTemplate(@Qualifier("sqlite3SSF") SqlSessionFactory sqlSessionFactory){
        return new SqlSessionTemplate(sqlSessionFactory);
    }

    @Bean(name = "sqlite3TM")
    public DataSourceTransactionManager sqlite3TransactionManager(@Qualifier("sqlite3DS") DataSource dataSource){
        DataSourceTransactionManager transactionManager = new DataSourceTransactionManager();
        transactionManager.setDataSource(dataSource);
        return transactionManager;
    }
}
