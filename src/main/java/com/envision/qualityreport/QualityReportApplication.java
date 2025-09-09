package com.envision.qualityreport;

import com.envision.qualityreport.enums.ExportTypeEnum;
import org.mybatis.spring.boot.autoconfigure.MybatisAutoConfiguration;
import org.springframework.boot.ApplicationHome;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.cache.annotation.EnableCaching;

import java.io.File;
import java.util.HashMap;

//@EnableCaching 不用,暂时关闭
@SpringBootApplication
@EnableAutoConfiguration(exclude = {DataSourceAutoConfiguration.class,DataSourceTransactionManagerAutoConfiguration.class, MybatisAutoConfiguration.class})
public class QualityReportApplication {

	public static void main(String[] args) {
//		SpringApplication.run(QualityReportApplication.class, args);

        //因为springboot项目启动时不一定在工程目录中，所以logback配置中使用“.”代表的是当前执行命令的目录，必须换一种方法获得Jar包所在目录
		SpringApplication application = new SpringApplication(QualityReportApplication.class);

		ApplicationHome applicationHome = new ApplicationHome(QualityReportApplication.class);
		String parentPath = applicationHome.getSource().getParentFile().toString();
		HashMap<String, Object> defaultProperties = new HashMap<>();
		defaultProperties.put("log.filePath", parentPath + File.separator + "log");
		//判断临时目录是否存在，不存在则递归创建
		String tmpDir = parentPath + File.separator + "tmp";
		String gzPath = tmpDir + File.separator + ExportTypeEnum.GZ.getSuffix().substring(1);
		File gzDir = new File(gzPath);
		if (!gzDir.exists() || !gzDir.isDirectory())
			gzDir.mkdirs();
		defaultProperties.put("download.tmp", tmpDir);
		application.setDefaultProperties(defaultProperties);

		application.run(args);
	}

}
