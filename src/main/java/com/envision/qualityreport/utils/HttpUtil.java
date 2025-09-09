package com.envision.qualityreport.utils;

import com.alibaba.fastjson.JSONObject;
import com.envision.qualityreport.exception.ReportException;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.HttpStatus;
import org.apache.http.NameValuePair;
import org.apache.http.NoHttpResponseException;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpRequestRetryHandler;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.conn.ConnectTimeoutException;
import org.apache.http.conn.HttpHostConnectException;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.DefaultHttpRequestRetryHandler;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.protocol.HTTP;
import org.apache.http.protocol.HttpContext;
import org.apache.http.util.EntityUtils;

import javax.annotation.PreDestroy;
import java.io.IOException;
import java.net.NoRouteToHostException;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.envision.qualityreport.enums.ConstantInterface.*;
import static com.envision.qualityreport.enums.RespCodeEnum.*;

/**
 * HttpUtil工具类
 * （暂时POST方式不支持重定向、没有保存cookies、不支持https请求、不支持大文件的上传下载）
 *
 * @author yangkang
 * @date 2019/11/20
 */
@Slf4j
public class HttpUtil {
    //用于处理route比较集中的请求（比如请求集控的服务）
    private static final CloseableHttpClient gatheredClient;
    //用于处理route比较分散的请求（比如请求站端的服务）
    private static final CloseableHttpClient scatteredClient;
    //初始化
    static {
        //连接池配置
        PoolingHttpClientConnectionManager gatheredManager = new PoolingHttpClientConnectionManager();
        //目前只考虑部署在集控的情况，所以连接池最多同时容纳 25/5=5 个集控的路由
        gatheredManager.setDefaultMaxPerRoute(G_CON_POOL_MAXPERROUTE);
        gatheredManager.setMaxTotal(G_CON_POOL_MAXTOTAL);
        //请求重试配置
//        DefaultHttpRequestRetryHandler retryHandler = new DefaultHttpRequestRetryHandler();
        HttpRequestRetryHandler retryHandler = new HttpRequestRetryHandler() {

            @Override
            public boolean retryRequest(IOException exception, int executionCount, HttpContext context) {
                //失败两次（重试一次还是失败）就直接报错，不再重试
                if (executionCount >= 2)
                    return false;
                //第三方服务重启导致连接被动关闭，那么复用之前建立的连接进行第一次请求时会报错（httpclient此时不知道），所以需要重试一次
                if (exception instanceof HttpHostConnectException)
                    return true;
                return false;
            }
        };
        //每个连接配置（从连接池获取连接的超时时间、连接建立时间即三次握手时间、相邻报文间隔时间）
        //因为 C++ 那边的 WebService 并发处理能力不强，所以这边增加握手时间和报文回传等待时间
        RequestConfig requestConfig = RequestConfig.custom().setConnectionRequestTimeout(CON_RST_TIMEOUT_MILLIS)
                .setConnectTimeout(CON_TIMEOUT_MILLIS * 3).setSocketTimeout(SOCKET_TIMEOUT_MILLIS * 30).build();
        //开启后台线程清楚过期连接、开启后台线程清楚闲置5分钟以上连接
        //TODO 查看上面两个线程情况
        gatheredClient = HttpClients.custom().setDefaultRequestConfig(requestConfig)
                .evictExpiredConnections().evictIdleConnections(CON_MAX_IDLETIME, TimeUnit.MINUTES)
                .setConnectionManager(gatheredManager).setRetryHandler(retryHandler).build();


        PoolingHttpClientConnectionManager scatteredManager = new PoolingHttpClientConnectionManager();
        //目前只考虑部署在集控的情况，所以连接池最多同时容纳 60/3=20 个站端的路由
        scatteredManager.setDefaultMaxPerRoute(S_CON_POOL_MAXPERROUTE);
        scatteredManager.setMaxTotal(S_CON_POOL_MAXTOTAL);
        scatteredClient = HttpClients.custom().setDefaultRequestConfig(requestConfig)
                .evictExpiredConnections().evictIdleConnections(CON_MAX_IDLETIME, TimeUnit.MINUTES)
                .setConnectionManager(scatteredManager).setRetryHandler(retryHandler).build();
    }

    /**
     * GET请求
     * @param isGathered ROUTE(IP+PORT)是否比较集中
     * @param uri Request URI
     * @param params Query params
     * @return
     */
    public static String doGet(boolean isGathered, URI uri, List<NameValuePair> params){
        if (isGathered)
            return doGet(gatheredClient, uri, params);
        else
            return doGet(scatteredClient, uri, params);
    }

    private static String doGet(CloseableHttpClient client, URI uri, List<NameValuePair> params) {
        URIBuilder uriBuilder;
        HttpGet httpGet = null;
        CloseableHttpResponse httpResponse = null;
        HttpEntity entity = null;
        String respBodyStr = "";
        try {
            uriBuilder = new URIBuilder(uri);
            uriBuilder.setParameters(params);
            httpGet = new HttpGet(uriBuilder.build());
            httpResponse = client.execute(httpGet);
            entity = httpResponse.getEntity();
            if (entity != null)
                respBodyStr = EntityUtils.toString(entity, "UTF-8");
            int statusCode = httpResponse.getStatusLine().getStatusCode();
            if (statusCode == HttpStatus.SC_OK)
                return respBodyStr;
            throw new ReportException(STATUS_NOT_200, new String[]{respBodyStr, "GET " + uri.toString() + " " + statusCode, params.toString()});
        } catch (URISyntaxException e) {
            throw new ReportException(URI_SYNTAX_EXCEPTION, new String[]{uri.toString()});
        } catch (ClientProtocolException e) {
            throw new ReportException(HTTP_PROTOCOL_EXCEPTION, new String[]{"GET " + uri.toString()});
        } catch (IllegalStateException e) {
            throw new ReportException(CONNPOOL_STATE_EXCEPTION, new String[]{uri.getHost()});
        } catch (ConnectTimeoutException e) {
            //子类 ConnectionPoolTimeoutException 一起捕获
            throw new ReportException(LEASE_CONN_EXCEPTION, new String[]{uri.getHost()});
        } catch (NoRouteToHostException e) {
            throw new ReportException(IP_UNREACHABLE, new String[]{uri.getHost()});
        } catch (HttpHostConnectException e) {
            throw new ReportException(ESTABLISH_CONN_EXCEPTION, new String[]{uri.toString()});
        } catch (SocketTimeoutException e) {
            throw new ReportException(SOCKET_TIMEOUT, new String[]{"GET " + uri.toString()});
        } catch (NoHttpResponseException e) {
            throw new ReportException(NO_HTTPRESP_EXCEPTION, new String[]{"GET " + uri.toString()});
        } catch (IOException e) {
            log.error("Http请求第三方服务时出现问题 HttpClient Error!!!!", e);
            throw new ReportException(HTTPCLIENT_OTHER_EXCEPTION, new String[]{e.getMessage(), "GET " + uri.toString(), params.toString()});
        } finally {
            try {
                //如果entity不为null，则能正常回收连接，下面两个不会生效；
                //如果entity为null（说明产生异常），此时执行下面两个中的一个可以保证能关闭连接，防止长期占用连接
                EntityUtils.consume(entity);
                if (httpResponse != null)
                    httpResponse.close();
                if (httpGet != null)
                    httpGet.releaseConnection();
            } catch (IOException e) {
                log.error("严重：释放资源，回收连接出现问题 Close Stream And Release Connection Error!!!!", e);
                throw new ReportException(CLOSESTREAM_RELEASECONN_EXCEPTION, new String[]{e.getMessage(), "GET " + uri.toString(), params.toString()});
            }
        }
    }

    /**
     * POST请求
     * @param isGathered ROUTE(IP+PORT)是否比较集中
     * @param uri Request URI
     * @param jsonBody body
     * @return
     */
    public static String doPost(boolean isGathered, URI uri, JSONObject jsonBody){
        if (isGathered)
            return doPost(gatheredClient, uri, jsonBody);
        else
            return doPost(scatteredClient, uri, jsonBody);
    }

    private static String doPost(CloseableHttpClient client, URI uri, JSONObject jsonBody){
        HttpPost httpPost = null;
        CloseableHttpResponse httpResponse = null;
        HttpEntity entity = null;
        String respBodyStr = "";
        try {
            httpPost = new HttpPost(uri);
            StringEntity stringEntity = new StringEntity(jsonBody.toString(), "UTF-8");
            httpPost.setEntity(stringEntity);
            httpPost.setHeader(HTTP.CONTENT_TYPE, "application/json");
            httpResponse = client.execute(httpPost);
            entity = httpResponse.getEntity();
            if (entity != null)
                respBodyStr = EntityUtils.toString(entity, "UTF-8");
            int statusCode = httpResponse.getStatusLine().getStatusCode();
            if (statusCode == HttpStatus.SC_OK)
                return respBodyStr;
            throw new ReportException(STATUS_NOT_200, new String[]{respBodyStr, "POST " + uri.toString() + " " + statusCode, jsonBody.toString()});
        } catch (ClientProtocolException e) {
            throw new ReportException(HTTP_PROTOCOL_EXCEPTION, new String[]{"POST " + uri.toString()});
        } catch (IllegalStateException e) {
            throw new ReportException(CONNPOOL_STATE_EXCEPTION, new String[]{uri.getHost()});
        } catch (ConnectTimeoutException e) {
            throw new ReportException(LEASE_CONN_EXCEPTION, new String[]{uri.getHost()});
        } catch (NoRouteToHostException e) {
            throw new ReportException(IP_UNREACHABLE, new String[]{uri.getHost()});
        } catch (HttpHostConnectException e) {
            throw new ReportException(ESTABLISH_CONN_EXCEPTION, new String[]{uri.toString()});
        } catch (SocketTimeoutException e) {
            throw new ReportException(SOCKET_TIMEOUT, new String[]{"POST " + uri.toString()});
        } catch (NoHttpResponseException e) {
            throw new ReportException(NO_HTTPRESP_EXCEPTION, new String[]{"POST " + uri.toString()});
        } catch (IOException e) {
            log.error("Http请求第三方服务时出现问题 HttpClient Error!!!!", e);
            throw new ReportException(HTTPCLIENT_OTHER_EXCEPTION, new String[]{e.getMessage(), "POST " + uri.toString(), jsonBody.toString()});
        } finally {
            try {
                //如果entity不为null，则能正常回收连接，下面两个不会生效；
                //如果entity为null（说明产生异常），此时执行下面两个中的一个可以保证能关闭连接，防止长期占用连接
                EntityUtils.consume(entity);
                if (httpResponse != null)
                    httpResponse.close();
                if (httpPost != null)
                    httpPost.releaseConnection();
            } catch (IOException e) {
                log.error("严重：释放资源，回收连接出现问题 Close Stream And Release Connection Error!!!!", e);
                throw new ReportException(CLOSESTREAM_RELEASECONN_EXCEPTION, new String[]{e.getMessage(), "POST " + uri.toString(), jsonBody.toString()});
            }
        }
    }

    @PreDestroy
    public void closeClient(){
        try {
            gatheredClient.close();
            scatteredClient.close();
        } catch (IOException e) {
            log.error("关闭HttpClient客户端出错 Close HttpClient Error!!!!", e);
        }
    }
}
