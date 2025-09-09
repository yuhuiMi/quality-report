package com.envision.qualityreport.config;

import com.envision.qualityreport.quartz.NarrowJob;
import com.envision.qualityreport.quartz.SyncJob;
import org.quartz.JobDetail;
import org.quartz.Scheduler;
import org.quartz.Trigger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.scheduling.quartz.CronTriggerFactoryBean;
import org.springframework.scheduling.quartz.MethodInvokingJobDetailFactoryBean;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;
import org.springframework.scheduling.quartz.SimpleTriggerFactoryBean;

import java.text.ParseException;
import java.util.Properties;

/**
 * QuartzConfig
 * 定时任务配置
 *
 * @author yangkang
 * @date 2019/4/28
 */
@Configuration
public class QuartzConfig {

    @Bean
    public SyncJob syncJob(){
        return new SyncJob();
    }

    @Bean
//    @DependsOn({"yamlProperties", "syncJob"})
    @DependsOn({"syncJob"})
    public JobDetail jobDetail(SyncJob syncJob,
                               @Value("${quartz.jobName}") String jobName,
                               @Value("${quartz.jobGroupName}") String jobGroupName) throws NoSuchMethodException, ClassNotFoundException {
        MethodInvokingJobDetailFactoryBean jobDetail = new MethodInvokingJobDetailFactoryBean();
        jobDetail.setName(jobName);
        jobDetail.setGroup(jobGroupName);
        jobDetail.setTargetObject(syncJob);
        jobDetail.setTargetMethod("executeAuto");
        jobDetail.setConcurrent(false);
        jobDetail.afterPropertiesSet();
        return jobDetail.getObject();
    }

    @Bean
    @DependsOn({"jobDetail"})
    public Trigger trigger(JobDetail jobDetail,
                           @Value("${quartz.triggerName}") String triggerName,
                           @Value("${quartz.triggerGroupName}") String triggerGroupName,
                           @Value("${quartz.cron-expression}") String cronExpression) throws ParseException {
        CronTriggerFactoryBean triggerFactoryBean = new CronTriggerFactoryBean();
        triggerFactoryBean.setName(triggerName);
        triggerFactoryBean.setGroup(triggerGroupName);
        triggerFactoryBean.setJobDetail(jobDetail);
        triggerFactoryBean.setCronExpression(cronExpression);
        triggerFactoryBean.afterPropertiesSet();
        return triggerFactoryBean.getObject();
    }

//    /**
//     * 配置一个启动时(根据情况决定是否触发一次)的任务
//     * @param syncJob
//     * @return
//     * @throws NoSuchMethodException
//     * @throws ClassNotFoundException
//     */
//    @Bean
//    public JobDetail jobHand(SyncJob syncJob) throws NoSuchMethodException, ClassNotFoundException {
//        MethodInvokingJobDetailFactoryBean jobDetail = new MethodInvokingJobDetailFactoryBean();
//        jobDetail.setName("jobHand");
//        jobDetail.setGroup("DEFAULT");
//        jobDetail.setTargetObject(syncJob);
//        jobDetail.setTargetMethod("execute");
//        jobDetail.setConcurrent(false);
//        jobDetail.afterPropertiesSet();
//        return jobDetail.getObject();
//    }
//
//    @Bean
//    @DependsOn({"jobHand"})
//    public Trigger triggerHand(JobDetail jobHand) throws ParseException {
//        SimpleTriggerFactoryBean triggerFactoryBean = new SimpleTriggerFactoryBean();
//        triggerFactoryBean.setName("triggerHand");
//        triggerFactoryBean.setGroup("DEFAULT");
//        triggerFactoryBean.setJobDetail(jobHand);
//        triggerFactoryBean.setRepeatCount(0);
//        triggerFactoryBean.afterPropertiesSet();
//        return triggerFactoryBean.getObject();
//    }
//
//    //配置自动缩小任务
//    @Bean
//    public NarrowJob narrowJob(){
//        return new NarrowJob();
//    }
//
//    @Bean
//    @DependsOn({"narrowJob"})
//    public JobDetail jobDetailNarrow(NarrowJob narrowJob) throws NoSuchMethodException, ClassNotFoundException {
//        MethodInvokingJobDetailFactoryBean jobDetail = new MethodInvokingJobDetailFactoryBean();
//        jobDetail.setName("narrowJob");
//        jobDetail.setGroup("narrowGroup");
//        jobDetail.setTargetObject(narrowJob);
//        jobDetail.setTargetMethod("executeAuto");
//        jobDetail.setConcurrent(false);
//        jobDetail.afterPropertiesSet();
//        return jobDetail.getObject();
//    }
//
//    @Bean
//    @DependsOn({"jobDetailNarrow"})
//    public Trigger triggerNarrow(JobDetail jobDetailNarrow,
//                           @Value("${quartz.cron-expression2}") String cronExpression) throws ParseException {
//        CronTriggerFactoryBean triggerFactoryBean = new CronTriggerFactoryBean();
//        triggerFactoryBean.setName("triggerTwo");
//        triggerFactoryBean.setGroup("triggerGroupNarrow");
//        triggerFactoryBean.setJobDetail(jobDetailNarrow);
//        triggerFactoryBean.setCronExpression(cronExpression);
//        triggerFactoryBean.afterPropertiesSet();
//        return triggerFactoryBean.getObject();
//    }
//
//    /**
//     * 配置一个启动时(根据情况决定是否触发一次)的任务
//     * @param narrowJob
//     * @return
//     * @throws NoSuchMethodException
//     * @throws ClassNotFoundException
//     */
//    @Bean
//    public JobDetail jobHandNarrow(NarrowJob narrowJob) throws NoSuchMethodException, ClassNotFoundException {
//        MethodInvokingJobDetailFactoryBean jobDetail = new MethodInvokingJobDetailFactoryBean();
//        jobDetail.setName("narrowJobHand");
//        jobDetail.setGroup("narrowGroup");
//        jobDetail.setTargetObject(narrowJob);
//        jobDetail.setTargetMethod("execute");
//        jobDetail.setConcurrent(false);
//        jobDetail.afterPropertiesSet();
//        return jobDetail.getObject();
//    }
//
//    @Bean
//    @DependsOn({"jobHandNarrow"})
//    public Trigger triggerHandNarrow(JobDetail jobHandNarrow) throws ParseException {
//        SimpleTriggerFactoryBean triggerFactoryBean = new SimpleTriggerFactoryBean();
//        triggerFactoryBean.setName("triggerTwoHand");
//        triggerFactoryBean.setGroup("triggerGroupNarrow");
//        triggerFactoryBean.setJobDetail(jobHandNarrow);
//        triggerFactoryBean.setRepeatCount(0);
//        triggerFactoryBean.afterPropertiesSet();
//        return triggerFactoryBean.getObject();
//    }

    @Bean(initMethod = "start")
    public Scheduler scheduler(
            Trigger trigger
//            , Trigger triggerHand
//            , Trigger triggerNarrow
//            , Trigger triggerHandNarrow
    ) throws Exception {
        SchedulerFactoryBean schedulerFactoryBean = new SchedulerFactoryBean();
        schedulerFactoryBean.setTriggers(
                trigger
//                , triggerHand
//                , triggerNarrow
//                , triggerHandNarrow
        );
        schedulerFactoryBean.setStartupDelay(30);
        Properties props = new Properties();
        props.setProperty("org.quartz.threadPool.threadCount", "1");
        schedulerFactoryBean.setQuartzProperties(props);
        schedulerFactoryBean.afterPropertiesSet();
        return schedulerFactoryBean.getObject();
    }

}
