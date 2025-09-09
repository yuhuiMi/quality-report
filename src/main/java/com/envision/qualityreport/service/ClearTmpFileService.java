package com.envision.qualityreport.service;

import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Date;

import static com.envision.qualityreport.enums.ConstantInterface.MILLIS_ONEDAY;

/**
 * ClearTmpFileService
 *
 * @author yangkang
 * @date 2019/10/12
 */
@Service
@Slf4j
public class ClearTmpFileService {

    //压缩包临时文件夹路径，设置默认值为空字符串，防止单元测试报错
    @Value("${download.tmp:}")
    private String tmpDir;

    public void startClear(){
        try {
            log.info("清理临时文件开始 Clear Start-----" + new DateTime().toString("HH:mm:ss.SSS"));
            Path tmpDirPath = Paths.get(tmpDir);
            Files.walkFileTree(tmpDirPath,
                    new SimpleFileVisitor<Path>(){
                        @Override
                        public FileVisitResult visitFile(Path file, BasicFileAttributes attrs){
                            //Linux下是最后访问时间，Windows下是创建时间
                            long lastVisitOrCreatMillis = attrs.creationTime().toMillis();
                            long nowMillis = new Date().getTime();
                            //超过一天的文件删除
                            if (nowMillis - lastVisitOrCreatMillis > MILLIS_ONEDAY) {
                                try {
                                    Files.delete(file);
                                } catch (IOException e) {
                                    log.error("删除文件" + file.toString() + "出错 Delete File Error!!!!", e);
                                }
                            }
                            return FileVisitResult.CONTINUE;
                        }
                    });
            log.info("清理临时文件结束 Clear End-----" + new DateTime().toString("HH:mm:ss.SSS"));
        } catch (Exception e){
            log.error("清理临时文件出错 Clear Error!!!!", e);
        }
    }
}
