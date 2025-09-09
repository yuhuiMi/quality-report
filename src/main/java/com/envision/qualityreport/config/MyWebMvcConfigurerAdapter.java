package com.envision.qualityreport.config;

import com.envision.qualityreport.QualityReportApplication;
import com.envision.qualityreport.enums.ExportTypeEnum;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationHome;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurerAdapter;

import java.io.File;

/**
 * MyWebMvcConfigurerAdapter
 *
 * @author yangkang
 * @date 2019/10/9
 */
@Configuration
public class MyWebMvcConfigurerAdapter extends WebMvcConfigurerAdapter{

    //设置默认值为空字符串，防止单元测试报错
    @Value("${download.tmp:}")
    private String tmpDir;

    /**
     * 直接下载生成的故障日志压缩包
     * @param registry
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        if (!StringUtils.isEmpty(tmpDir)){
//            ApplicationHome applicationHome = new ApplicationHome(QualityReportApplication.class);
//            String parentPath = applicationHome.getSource().getParentFile().toString();
            String gzDir = tmpDir + File.separator + ExportTypeEnum.GZ.getSuffix().substring(1);
            registry.addResourceHandler("/download/gz/**").addResourceLocations("file:" + gzDir + File.separator);
        }
        super.addResourceHandlers(registry);
    }
}
