package com.envision.qualityreport.enums;

/**
 * ConstantInterface
 *
 * @author yangkang
 * @date 2019/10/12
 */
public interface ConstantInterface {
    int SIZE_8KB = 1024*8;
    int MILLIS_ONEDAY = 1000*3600*24;
    int CORE_POOL_SIZE = 5;
    int MAX_POOL_SIZE = 5;
    int QUEUE_SIZE = 35;
    int KEEP_ALIVE_TIME = 5;
    int CPU_OVERTIME_MILLIS = 1000*10;
    int CPU_LOGIC_CORES = Runtime.getRuntime().availableProcessors();
    int CON_RST_TIMEOUT_MILLIS = 5000;
    int CON_TIMEOUT_MILLIS = 2000;
    int SOCKET_TIMEOUT_MILLIS = 2000;
    int CON_MAX_IDLETIME = 5;
    int G_CON_POOL_MAXPERROUTE = 5;
    int G_CON_POOL_MAXTOTAL = 25;
    int S_CON_POOL_MAXPERROUTE = 3;
    int S_CON_POOL_MAXTOTAL = 60;
    int RDB_SERVICE_PORT = 8892;
    String HTTP_PROTOCAL = "http://";
    String HTTP_PORT_SEPARATOR = ":";
    String RDB_SERVICE = "/rdbservice";
    String RDB_S_REALDATA = "/get_value";
    String RDB_S_GETCONFIG = "/get_point_config";
    String RDB_S_HISDATA = "/get_value_his";

    int DBTYPE_MYSQL = 1;
    int DBTYPE_FDB = 3;
    int DBTYPE_SQLITE = -1;

    String COLON = HTTP_PORT_SEPARATOR;
    String FDB_SRV_FILE = "/home/windos/envision/config/fdb_server.xml";
    String FDB_APP_NAME = "fdb_config";
    String FDB_SEC_NAME = "fdb_param";
    String FDB_REC_NAME = "fdb_path";
}
