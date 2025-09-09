package com.envision.qualityreport.config;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import javax.annotation.PostConstruct;
import static com.envision.qualityreport.enums.ConstantInterface.*;

/**
 * @author hao.luo
 * @date 2021-11-03
 */
@Configuration
@ConfigurationProperties(prefix = "spring.datasource.dq")
@Data
public class DbConfig {
    private Integer isMysql;
    private boolean isMultiDb;
    private DbProp sqlite3;
    private DbProp mysql;
    private DbProp fdb;

    @PostConstruct
    public void init(){
        if (isMysql == null) {
            String isMysqlEnv = System.getenv("IS_MYSQL");
            String dbHostEnv = System.getenv("DB_HOST");
            String dbHostSlave = System.getenv("DB_HOST_SLAVE");
            String dbPort = System.getenv("DB_PORT");

            if (StringUtils.isNotBlank(isMysqlEnv)){
                isMysql = Integer.parseInt(isMysqlEnv);
                if (StringUtils.isNotBlank(dbHostEnv)) {
                    if (isMysql == DBTYPE_MYSQL) {
                        if (org.apache.commons.lang3.StringUtils.isBlank(dbPort)) {
                            dbPort = "3306";
                        }
                        mysql.url = "jdbc:mysql://" + dbHostEnv + ":"+dbPort+"/dq?useUnicode=true&characterEncoding=utf8&allowMultiQueries=true";
                    } else if (isMysql == DBTYPE_FDB) {
                        if (org.apache.commons.lang3.StringUtils.isBlank(dbPort)) {
                            dbPort = "6535";
                        }
                        if (StringUtils.isNotEmpty(dbHostSlave)) {
                            fdb.url = "jdbc:sqlite-remote://" + dbHostEnv  + ":"+dbPort+"," + dbHostSlave + ":"+dbPort+"/envision?user=envision&password=envision";
                        } else {
                            fdb.url = "jdbc:sqlite-remote://" + dbHostEnv + ":"+dbPort+"/envision?user=envision&password=envision";
                        }
                        fdb.driverClassName = "com.envision.uscada.fdb.remote.FdbRemoteDriver";
                    }
                }
            } else {
                isMysql = DBTYPE_MYSQL;
            }
        }
    }

    @Data
    public static class DbProp {
        private String url;
        private String driverClassName;
        private String username;
        private String password;
    }
}
