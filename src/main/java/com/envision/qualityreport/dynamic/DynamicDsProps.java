package com.envision.qualityreport.dynamic;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * @author hao.luo
 */
@Configuration
@ConfigurationProperties
//@PropertySource(value = {"file:D:/workfile/yangkang/Idea_new/workspace_svn/DataQuality/quality-report/config/db.yml"}, factory = CustomizeImportConfigFactory.class)
//TODO YK 上面测试！下面待还原！
@PropertySource(value = {"file:config/db.yml"}, factory = CustomizeImportConfigFactory.class)
public class DynamicDsProps {

    @Getter
    @Setter
    private String masterKey = "master_key";

    @Getter
    @Setter
    private Map<String, DBPorp> dbList = new HashMap<>();

    @Getter
    @Setter
    private List<String> dbKeys = new ArrayList<>(32);

    @Data
    public static class DBPorp {
        private String username;
        private String password;
        private String ip;
    }
}
