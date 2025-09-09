package com.envision.qualityreport.config;


import com.envision.scada.DBLogin;
import com.envision.scada.DBLoginException;
import com.envision.uscada.DbSsl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

/**
 * @author hao.luo
 * @date 2018/7/5
 */
public class InitProperties {

    private static Logger logger = LoggerFactory.getLogger(InitProperties.class);

    public static String getPassword(String dbUrl) {

        String password = "";
        try {
            password = DBLogin.getPassword(dbUrl);
        } catch (DBLoginException e) {
            Throwable ce = e.getCause();
            String errMsg = String.format("获取数据库登录密码失败！%s[%s]", e.getMessage(), ce.getMessage());
            logger.error(e.getMessage());
            logger.error(errMsg);
        }
        return StringUtils.isEmpty(password) ? "envision" : password;
    }

    public static String getJdbcUrl() {

        String isMysql = System.getenv("IS_MYSQL");
        String dbPort = System.getenv("DB_PORT");
        String ipMaster = System.getenv("DB_HOST");
        String ipSlave = System.getenv("DB_HOST_SLAVE");
        String jdbcUrl;

        if (!"1".equalsIgnoreCase(StringUtils.isEmpty(isMysql) ? "1" : isMysql.trim())) {
            logger.error("暂不支持非MYSQL类型的USCADA数据库");
            return "";
        }

        if (org.apache.commons.lang3.StringUtils.isBlank(dbPort)) {
            dbPort = "3306";
        }
        if (!StringUtils.isEmpty(ipMaster)) {
            if (!StringUtils.isEmpty(ipSlave)) {
                jdbcUrl = "jdbc:mysql://" + ipMaster + ":"+dbPort+"" + "," + ipSlave + ":"+dbPort+"" + "/envision?useUnicode=true&characterEncoding=utf-8&failOverReadOnly=false&autoReconnect=true";
            } else {
                jdbcUrl = "jdbc:mysql://" + ipMaster + ":"+dbPort+"" + "/envision?useUnicode=true&characterEncoding=utf-8&failOverReadOnly=false&autoReconnect=true";
            }
        } else {
            if (!StringUtils.isEmpty(ipSlave)) {
                jdbcUrl = "jdbc:mysql://" + ipSlave + ":"+dbPort+"" + "/envision?useUnicode=true&characterEncoding=utf-8&failOverReadOnly=false&autoReconnect=true";
            } else {
                logger.error("系统环境变量DB_HOST和DB_HOST_SLAVE未配置");
                return "";
            }
        }

        jdbcUrl = DbSsl.getSslUrl(jdbcUrl);

        return jdbcUrl;
    }

}
