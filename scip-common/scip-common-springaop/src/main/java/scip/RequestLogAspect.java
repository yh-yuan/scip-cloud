package scip;

import com.alibaba.fastjson.JSON;
import org.apache.camel.ProducerTemplate;
import org.springframework.util.ObjectUtils;
import scip.annotation.HandleLog;
import scip.base.LogSortEnum;
import scip.base.UserInfo;
import scip.base.entity.LogEntity;
import scip.database.util.*;
import scip.provider.system.LogProvider;
import scip.util.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.util.Date;
import java.util.Optional;

/**
 * 日志记录
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */

@Slf4j
@Aspect
@Component
@Order(2)
public class  RequestLogAspect {

    @DubboReference(async = true, check = false)
    private LogProvider logProvider;

    @Autowired
    private ProducerTemplate producerTemplate;


    @Pointcut("!execution(* scip.*.LoginController.login(..)) && (execution(* scip.controller.*.*(..))  || execution(* scip.*.controller.*.*(..)))")
    public void requestLog() {
    }

    @Around("requestLog()")
    public Object doAroundService(ProceedingJoinPoint pjp) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object obj = pjp.proceed();
        long costTime = System.currentTimeMillis() - startTime;
        UserInfo userInfo = UserProvider.getUser();
        HttpServletRequest request = ServletUtil.getRequest();
        if (!ObjectUtils.isEmpty(request) && !ObjectUtils.isEmpty(userInfo) && !request.getRequestURI().endsWith(LogWriteUtil.NOTWRITE) && userInfo.getUserId() != null) {
            printLog(userInfo, costTime);
            try {
                // 判断是否需要操作日志
                MethodSignature methodSignature = (MethodSignature) pjp.getSignature();
                // 得到请求参数
                Object[] args = pjp.getArgs();
                // 得到请求方法
                Method method = methodSignature.getMethod();
                HandleLog methodAnnotation = method.getAnnotation(HandleLog.class);
                if (methodAnnotation != null) {
                    String moduleName = methodAnnotation.moduleName();
                    String requestMethod = methodAnnotation.requestMethod();
                    handleLog(userInfo, costTime, obj, moduleName, requestMethod, args);
                }
            } catch (Exception e) {
                log.error("记录操作日志发生错误：" + e.getMessage());
            }
        }
        return obj;
    }

    /**
     * 请求日志
     *
     * @param userInfo
     * @param costTime
     */
    private void printLog(UserInfo userInfo, long costTime) {
        //无需记载日志
        if (LogWriteUtil.NOTWRITETWO.equals(ServletUtil.getRequest().getRequestURI())) {
            return;
        }
        try {
            LogEntity entity = new LogEntity();
            entity.setId(RandomUtil.uuId());
            entity.setCategory(LogSortEnum.Request.getCode());
            entity.setUserId(userInfo.getUserId());
            entity.setUserName(userInfo.getUserName() + "/" + userInfo.getUserAccount());
            //请求耗时
            entity.setRequestDuration((int) costTime);
            entity.setRequestUrl(ServletUtil.getRequest().getServletPath());
            entity.setRequestMethod(ServletUtil.getRequest().getMethod());
            entity.setIpAddress(IpUtil.getIpAddr());
            entity.setCreatorTime(new Date());
            entity.setPlatForm(ServletUtil.getUserAgent());
            entity.setTenantId(userInfo.getTenantId());
//            logProvider.writeLogRequest(entity);
            producerTemplate.asyncSendBody("direct:access-log", JSON.toJSONString(entity));
        } catch (Exception e) {
            log.error(e.getMessage());
        }finally {
            //判断是否记录日志后清空redis
//            if (LogWriteUtil.WRITELOG.equals(ServletUtil.getRequest().getRequestURI())){
//                userProvider.removeCurrent();
//            }
        }
    }

    /**
     * 添加操作日志
     *
     * @param userInfo      用户信息
     * @param costTime      操作耗时
     * @param obj           请求结果
     * @param moduleName    模块名称
     * @param requestMethod 请求方法
     * @param arg           请求参数
     */
    private void handleLog(UserInfo userInfo, long costTime, Object obj, String moduleName, String requestMethod, Object[] arg) {
        LogEntity entity = new LogEntity();
        entity.setId(RandomUtil.uuId());
        entity.setCategory(LogSortEnum.Operate.getCode());
        entity.setUserId(userInfo.getUserId());
        entity.setUserName(userInfo.getUserName() + "/" + userInfo.getUserAccount());
        //请求耗时
        entity.setRequestDuration((int) costTime);
        entity.setRequestMethod(requestMethod);
        entity.setIpAddress(IpUtil.getIpAddr());
        entity.setCreatorTime(new Date());
        // 请求设备
        entity.setPlatForm(ServletUtil.getUserAgent());
        // 操作模块
        entity.setModuleName(moduleName);
        entity.setTenantId(userInfo.getTenantId());
        // 操作记录
        try {
            // 定义字符串
            StringBuilder stringBuilder = new StringBuilder();
            for (Object o : arg) {
                // 如果是MultipartFile则为导入
                if (o instanceof MultipartFile) {
                    stringBuilder.append("{\"originalFilename\":\"" + ((MultipartFile) o).getOriginalFilename() + "\",");
                    stringBuilder.append("\"contentType\":\"" + ((MultipartFile) o).getContentType() + "\",");
                    stringBuilder.append("\"name\":\"" + ((MultipartFile) o).getName() + "\",");
                    stringBuilder.append("\"resource\":\"" + ((MultipartFile) o).getResource() + "\",");
                    stringBuilder.append("\"size\":\"" + ((MultipartFile) o).getSize() + "\"}");
                }
            }
            if (stringBuilder.length() > 0) {
                entity.setJsons(requestMethod + "应用【" + stringBuilder + "】【" + obj + "】" );
            } else {
                entity.setJsons(requestMethod + "应用【" + JsonUtil.getObjectToString(arg) + "】【" + obj + "】" );
            }
            log.info("请求参数: \n" + JSON.toJSONString(arg));
        } catch (Exception e) {
            entity.setJsons(requestMethod + "应用【" + arg + "】【" + obj + "】" );
        }
        producerTemplate.asyncSendBody("direct:operation-log", JSON.toJSONString(entity));
        //logProvider.writeLogRequest(entity);
    }
}

