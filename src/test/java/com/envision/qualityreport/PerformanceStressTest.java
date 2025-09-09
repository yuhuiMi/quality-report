package com.envision.qualityreport;

import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.junit.Test;

import java.io.IOException;

/**
 * PerformanceStressTest
 * 性能压力测试
 *
 * @author yangkang
 * @date 2019/10/18
 */
public class PerformanceStressTest {
    /**
     * 连续发送40次异常日志的压缩任务请求，利用 jvisualvm 工具以及 top 命令查看CPU和内存、堆栈的占用情况
     */
    @Test
    public void testCompress(){
        CloseableHttpClient client;
        String url = "http://172.16.72.186:6512/DataQualityReport/questionLogCompress?question_id=";
        for (int i=1; i<=40; i++){
            client = HttpClients.createDefault();
            HttpGet httpGet = new HttpGet(url + i);
            try {
                client.execute(httpGet);
                client.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
