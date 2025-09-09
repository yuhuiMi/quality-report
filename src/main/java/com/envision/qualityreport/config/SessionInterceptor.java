package com.envision.qualityreport.config;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.envision.qualityreport.entity.RespBean;
import com.envision.qualityreport.enums.RespCodeEnum;
import com.envision.qualityreport.utils.UscadaClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;

/**
 * SessionInterceptor
 *
 * @author yangkang
 * @date 2020/6/17
 */
@Component
@Slf4j
public class SessionInterceptor implements HandlerInterceptor {

    @Value("${uscadaIp:}")
    private String uscadaIp;

    @Value("${browserScadawebUrl:}")
    private String browserScadawebUrl;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (StringUtils.isBlank(browserScadawebUrl) || StringUtils.isBlank(uscadaIp)) {
            //若配置为空，则不校验session
            return true;
        }
        Object sessionId = request.getHeader("authToken");
        String msg = "Check session failed";
        if (sessionId != null) {
            String sessionIdStr = String.valueOf(sessionId);
            if (StringUtils.isNotBlank(sessionIdStr)) {
                try {
                    JSONObject respJson = UscadaClient.checkSession(uscadaIp, sessionIdStr);
                    if (respJson != null) {
                        if ("10000".equals(respJson.getString("code"))) {
                            return true;
                        } else {
                            msg = respJson.getString("message");
                        }
                    }
                } catch (Exception e) {
                    log.error(e.getMessage(), e);
                    msg = e.getMessage();
                }
            }
        }
        response.reset();
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(401);
        RespBean respBean = new RespBean(RespCodeEnum.NOLOGIN.getCode(), msg, null);
        PrintWriter writer = response.getWriter();
        writer.write(JSON.toJSONString(respBean, SerializerFeature.WriteMapNullValue));
        writer.flush();
        writer.close();
        return false;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {

    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception e) throws Exception {

    }
}
