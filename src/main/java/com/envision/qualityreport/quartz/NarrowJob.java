package com.envision.qualityreport.quartz;

import com.envision.qualityreport.service.NarrowService;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * NarrowJob
 *
 * @author yangkang
 * @date 2019/9/20
 */
@Slf4j
public class NarrowJob {

//    @Autowired
    private NarrowService narrowService;

    private static boolean justStartup = true;

    public void execute(){
        if (justStartup){
            if (narrowService.needNarrow()){
                executeAuto();
            }
            justStartup = false;
        }
    }

    public void executeAuto(){
        if(narrowService.getNarrowJobEnable()){
            log.info("自动缩小HIT_NUM开始 Auto Narrow Start------" + new DateTime().toString("HH:mm:ss.SSS"));
            narrowService.narrowHitNum();
            log.info("自动缩小HIT_NUM结束 Auto Narrow End------" + new DateTime().toString("HH:mm:ss.SSS"));
        }
    }
}
