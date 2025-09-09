package com.envision.qualityreport.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * SevenZDownloadWS
 * 产品说就用轮询，所以暂停开发这个 websocket
 *
 * @author yangkang
 * @date 2019/10/10
 */
//@ServerEndpoint("/sZDownloadWS/{question_id}")
//@Controller //虽然是spring管理的controller，但是每个websocket连接都会创建不同的类对象
@Slf4j
public class SevenZDownloadWS {
//    private static transient volatile CopyOnWriteArrayList<SevenZDownloadWS>  sevenZContext = new CopyOnWriteArrayList<>();

    //给某个客户端发送数据时需要
//    private Session session;

    //请求下载故障日志的问题 id
//    private Long questionId;

//    @OnOpen
//    public void onOpen(Session session, @PathParam("question_id") Long questionId){
//        this.session = session;
//        this.questionId = questionId;
//        sevenZContext.add(this);
//    }

//    @OnClose
//    public void onClose(){
//        sevenZContext.remove(this);
//    }

//    @OnError
//    public void onError(Session session, Throwable error){
//        log.error("SevenZDownloadWS Wrong: ", error);
//    }
}
