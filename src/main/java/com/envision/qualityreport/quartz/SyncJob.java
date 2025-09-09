package com.envision.qualityreport.quartz;

import com.envision.qualityreport.service.ClearTmpFileService;
import com.envision.qualityreport.service.SyncService;
import org.joda.time.DateTime;
import org.quartz.CronExpression;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import java.text.ParseException;
import java.util.Date;

/**
 * SyncJob
 *
 * @author yangkang
 * @date 2019/4/28
 */
public class SyncJob {
    private Logger logger = LoggerFactory.getLogger(SyncJob.class);

    private static boolean justStartup = true;

//    @Autowired
//    private SyncService syncService;

    @Autowired
    private ClearTmpFileService clearTmpFileService;

    @Value("${quartz.cron-expression}")
    private String cronExpression;

    /**
     * 程序启动判断是否需要触发一次任务
     */
    private void execute(){
        if (justStartup){
            try {
                CronExpression cron = new CronExpression(cronExpression);
                Date nextValidTimeAfter = cron.getNextValidTimeAfter(new Date());
                if (!new DateTime(nextValidTimeAfter).isBefore(new DateTime().plusDays(1).withTimeAtStartOfDay())) {
                    // 如果定时任务下一次执行时间非当天, 则在启动的时候触发一次;
                    executeAuto();
                }
                logger.info("定时任务下一次执行时间 Quartz Sync Next Time: " + new DateTime(nextValidTimeAfter).toString("yyyy-MM-dd HH:mm:ss"));
            } catch (ParseException e) {
                logger.error("启动时检查、触发当天定时任务执行出错 Quartz Sync Check&Trigger Error!", e);
            }
            justStartup = false;
            return;
        }
    }

    /**
     * 定时任务
     */
    private void executeAuto(){
//        if(!syncService.getEnableExtract()){
//            return;
//        }
//        while (!syncService.processFlag.compareAndSet(false, true)){
//            try {
//                Thread.sleep(300000);
//            } catch (InterruptedException e) {
//                logger.error("定时任务等待获取锁时出错 Quartz Sync Error!", e);
//                return;
//            }
//        }
        logger.info("定时任务开始执行 Quartz Sync Start------" + new DateTime().toString("HH:mm:ss.SSS"));
//        syncService.startSync();
//        syncService.processFlag.set(false);
        //定时删除临时压缩文件在这一起做
        clearTmpFileService.startClear();
        logger.info("定时任务结束执行 Quartz Sync End------" + new DateTime().toString("HH:mm:ss.SSS"));
    }
}
