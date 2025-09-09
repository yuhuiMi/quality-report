package com.envision.qualityreport;

import org.junit.Test;
import lombok.extern.slf4j.Slf4j;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.context.web.WebAppConfiguration;


/**
 * 测试类
 */
//@RunWith(SpringRunner.class)
//@SpringBootTest
//@WebAppConfiguration
//@Slf4j
public class QualityReportApplicationTests {

    @Test
    public void contextLoads() {
        double i = 10F/3F;
        int x = 5;
        int y = 2;
        double z = (double)x/(double)y;
        System.out.println(2*5/2);
    }

}

