package scip.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpResponse;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import scip.entity.BaseMessagebusCustomerApi;
import scip.entity.BaseMessagebusInterfaceCustomerRouterApi;
import scip.entity.BaseMessagebusRouterApiDefault;
import scip.entity.BaseMessagebusRouterApiParam;
import scip.mapper.BaseMessagebusCustomerApiMapper;
import scip.mapper.BaseMessagebusInterfaceCustomerRouteApiMapper;
import scip.mapper.BaseMessagebusRouterApiDefaultMapper;
import scip.mapper.BaseMessagebusRouterApiParamMapper;
import scip.service.EsbApiService;
import scip.util.HttpUtils;

import javax.annotation.Resource;
import java.util.*;

/**
 * esb
 * 版本： V3.0.0
 * 版权： 上海建科(https://www.scipsoft.com)
 * 作者： scip
 * 日期： 2020-12-31
 * {"name":"test","id":"512456279222913591","status":1,"methods":["POST"],"priority":0,"labels":{},"plugins":{"proxy-rewrite":{"scheme":"http"}},"vars":[["arg_tenantId","==","1"]],"uri":"/api/v1/epm/analysis/select/t2","upstream":{"type":"roundrobin","pass_host":"pass","scheme":"http","timeout":{"connect":6,"send":6,"read":6},"keepalive_pool":{"size":320,"idle_timeout":60,"requests":1000},"nodes":{"192.168.126.201:9801":1}}}
 *
 * @author ly
 */
@Slf4j
@Service
public class EsbApiServiceImpl extends ServiceImpl<BaseMessagebusCustomerApiMapper, BaseMessagebusCustomerApi> implements EsbApiService {

    @Value("${esb.api.LOGIN_Host}")
    private String LOGIN_Host;

    @Value("${esb.api.PUBLISH_Host}")
    private String PUBLISH_Host;

    @Value("${esb.api.LOGIN_URI}")
    private String LOGIN_URI;

    @Value("${esb.api.PUBLISH_URI}")
    private String PUBLISH_URI;

    @Value("${esb.api.STOP_URI}")
    private String STOP_URI;

    @Value("${esb.api.JWT_URI}")
    private String JWT_URI;

    @Value("${esb.es.addr}")
    private String ES_ADDR;

    @Value("${esb.es.username}")
    private String username;

    @Value("${esb.es.password}")
    private String password;

    private List<Integer> httpStatusSuccess = Arrays.stream(HttpStatus.values()).filter(status -> status.value() >= 200 && status.value() < 300).map(HttpStatus::value).sorted().collect(ArrayList::new, ArrayList::add, ArrayList::addAll);

    @Resource
    private BaseMessagebusCustomerApiMapper baseMessagebusCustomerApiMapper;

    @Resource
    private BaseMessagebusRouterApiDefaultMapper baseMessagebusRouterApiDefaultMapper;

    @Resource
    private BaseMessagebusRouterApiParamMapper baseMessagebusRouterApiParamMapper;

    @Resource
    private BaseMessagebusInterfaceCustomerRouteApiMapper baseMessagebusInterfaceCustomerRouteApiMapper;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void publish(String interfaceId) throws Exception {
        JSONObject jsonObject = setParams(interfaceId);
        if (jsonObject == null) {
            throw new RuntimeException("数据异常，停止发布!");
        }
        String token = login();
        String taskId = publishTask(token, jsonObject);
        jsonObject.put("id", taskId);
        //更新当前xml
        updateRouterInfo(interfaceId, jsonObject, taskId);
    }

    @Override
    public void apiSixUpdate(String interfaceId) throws Exception {
        QueryWrapper<BaseMessagebusInterfaceCustomerRouterApi> baseMessagebusInterfaceCustomerRouterApiQueryWrapper = new QueryWrapper();
        baseMessagebusInterfaceCustomerRouterApiQueryWrapper.lambda().eq(BaseMessagebusInterfaceCustomerRouterApi::getFId, interfaceId);
        BaseMessagebusInterfaceCustomerRouterApi baseMessagebusInterfaceCustomerRouterApi = baseMessagebusInterfaceCustomerRouteApiMapper.selectOne(baseMessagebusInterfaceCustomerRouterApiQueryWrapper);
        if (baseMessagebusInterfaceCustomerRouterApi == null) {
            log.info("无接口路由数据，停止发布!");
            throw new RuntimeException("无接口路由数据，停止发布!");
        }

        if (baseMessagebusInterfaceCustomerRouterApi.getFPublish() == null) {
            // 创建路由
            publish(interfaceId);
        } else {
            // 修改路由
            update(interfaceId);
        }

        QueryWrapper<BaseMessagebusCustomerApi> baseMessagebusRouterApiQueryWrapper = new QueryWrapper();
        baseMessagebusRouterApiQueryWrapper.lambda().eq(BaseMessagebusCustomerApi::getFId, baseMessagebusInterfaceCustomerRouterApi.getFCustomerId());
        BaseMessagebusCustomerApi baseMessagebusCustomerApi = baseMessagebusCustomerApiMapper.selectOne(baseMessagebusRouterApiQueryWrapper);
        //如果启动了JWT鉴权 则需要现行配置消费者列表数据
        if (StrUtil.isNotEmpty(baseMessagebusCustomerApi.getFJwtKey())) {
            //填写了  则开启 JWT
            enableJWT(baseMessagebusCustomerApi.getFJwtKey());
        }
    }

    /**
     * 创建JWT 消费者
     *
     * @param jwtKey
     * @throws Exception
     */
    void enableJWT(String jwtKey) throws Exception {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("username", jwtKey);
        JSONObject plugins = new JSONObject();

        JSONObject jwtKeyStr = new JSONObject();
        jwtKeyStr.put("key", jwtKey);
        jwtKeyStr.put("header", "jwt");

        plugins.put("jwt-auth", jwtKeyStr);
        jsonObject.put("plugins", plugins);

        Map<String, String> headers = new HashMap<>(16);
        headers.put("Content-Type", "application/json; charset=UTF-8");
        HttpResponse httpResponse = HttpUtils.doPut(PUBLISH_Host, JWT_URI, headers, new HashMap<>(16), jsonObject.toJSONString());
        if (!httpStatusSuccess.contains(httpResponse.getStatusLine().getStatusCode())) {
            throw new RuntimeException("创建消费者JWT失败!");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(String interfaceId) throws Exception {
        JSONObject jsonObject = setParams(interfaceId);
        if (jsonObject == null) {
            throw new RuntimeException("数据异常，停止发布!");
        }

        QueryWrapper<BaseMessagebusInterfaceCustomerRouterApi> baseMessagebusInterfaceCustomerRouterApiQueryWrapper = new QueryWrapper();
        baseMessagebusInterfaceCustomerRouterApiQueryWrapper.lambda().eq(BaseMessagebusInterfaceCustomerRouterApi::getFId, interfaceId);
        BaseMessagebusInterfaceCustomerRouterApi baseMessagebusInterfaceCustomerRouterApi = baseMessagebusInterfaceCustomerRouteApiMapper.selectOne(baseMessagebusInterfaceCustomerRouterApiQueryWrapper);
        if (baseMessagebusInterfaceCustomerRouterApi == null) {
            log.info("无接口路由数据，停止发布!");
            throw new RuntimeException("无接口路由数据，停止发布!");
        }

        jsonObject.put("id", baseMessagebusInterfaceCustomerRouterApi.getFApiSixId());
        String token = login();
        String apiSixId = updateTask(token, jsonObject, baseMessagebusInterfaceCustomerRouterApi.getFApiSixId());
        jsonObject.put("id", apiSixId);
        //更新当前xml
        updateRouterInfo(interfaceId, jsonObject, apiSixId);
    }

    /**
     * 更新路由状态  xml 字符串等信息
     *
     * @param id
     * @param jsonObject
     */
    void updateRouterInfo(String id, JSONObject jsonObject, String apiSixId) {
        //更新当前xml
        BaseMessagebusInterfaceCustomerRouterApi baseMessagebusInterfaceCustomerRouterApi = new BaseMessagebusInterfaceCustomerRouterApi();
        baseMessagebusInterfaceCustomerRouterApi.setFId(id);
        baseMessagebusInterfaceCustomerRouterApi.setFConfigJson(jsonObject.toJSONString());
        baseMessagebusInterfaceCustomerRouterApi.setFStatus(jsonObject.getInteger("status"));
        baseMessagebusInterfaceCustomerRouterApi.setFPublish(1);
        baseMessagebusInterfaceCustomerRouterApi.setFApiSixId(apiSixId);
        baseMessagebusInterfaceCustomerRouteApiMapper.updateById(baseMessagebusInterfaceCustomerRouterApi);
    }

    @Override
    public void put(String interfaceId, String type, Integer status) throws Exception {
        QueryWrapper<BaseMessagebusInterfaceCustomerRouterApi> baseMessagebusInterfaceCustomerRouterApiQueryWrapper = new QueryWrapper();
        baseMessagebusInterfaceCustomerRouterApiQueryWrapper.lambda().eq(BaseMessagebusInterfaceCustomerRouterApi::getFId, interfaceId);
        BaseMessagebusInterfaceCustomerRouterApi baseMessagebusInterfaceCustomerRouterApi = baseMessagebusInterfaceCustomerRouteApiMapper.selectOne(baseMessagebusInterfaceCustomerRouterApiQueryWrapper);
        if (baseMessagebusInterfaceCustomerRouterApi == null || baseMessagebusInterfaceCustomerRouterApi.getFPublish() == null) {
            log.info("无接口路由数据或未发布，停止操作！");
            if ("delete".equals(type)) {
                QueryWrapper<BaseMessagebusInterfaceCustomerRouterApi> delete = new QueryWrapper();
                delete.lambda().eq(BaseMessagebusInterfaceCustomerRouterApi::getFId, interfaceId);
                baseMessagebusInterfaceCustomerRouteApiMapper.delete(delete);
            }
            return;
        }

        String token = login();
        stopOrDeleteRoutes(token, baseMessagebusInterfaceCustomerRouterApi.getFApiSixId(), type, status);
        baseMessagebusInterfaceCustomerRouterApi = new BaseMessagebusInterfaceCustomerRouterApi();
        baseMessagebusInterfaceCustomerRouterApi.setFId(interfaceId);
        baseMessagebusInterfaceCustomerRouterApi.setFStatus(status == null ? 0 : status);
        baseMessagebusInterfaceCustomerRouteApiMapper.updateById(baseMessagebusInterfaceCustomerRouterApi);

        if ("delete".equals(type)) {
            QueryWrapper<BaseMessagebusInterfaceCustomerRouterApi> delete = new QueryWrapper();
            delete.lambda().eq(BaseMessagebusInterfaceCustomerRouterApi::getFId, interfaceId);
            baseMessagebusInterfaceCustomerRouteApiMapper.delete(delete);
        }
    }

    /**
     * 组装JSON参数
     *
     * @param interfaceId
     * @return
     */
    JSONObject setParams(String interfaceId) {
        QueryWrapper<BaseMessagebusInterfaceCustomerRouterApi> baseMessagebusInterfaceCustomerRouterApiQueryWrapper = new QueryWrapper();
        baseMessagebusInterfaceCustomerRouterApiQueryWrapper.lambda().eq(BaseMessagebusInterfaceCustomerRouterApi::getFId, interfaceId);
        BaseMessagebusInterfaceCustomerRouterApi baseMessagebusInterfaceCustomerRouterApi = baseMessagebusInterfaceCustomerRouteApiMapper.selectOne(baseMessagebusInterfaceCustomerRouterApiQueryWrapper);
        if (baseMessagebusInterfaceCustomerRouterApi == null) {
            log.info("无接口路由数据，停止操作");
            throw new RuntimeException("无接口路由数据，停止操作!");
        }

        QueryWrapper<BaseMessagebusCustomerApi> baseMessagebusRouterApiQueryWrapper = new QueryWrapper();
        baseMessagebusRouterApiQueryWrapper.lambda().eq(BaseMessagebusCustomerApi::getFId, baseMessagebusInterfaceCustomerRouterApi.getFCustomerId());
        BaseMessagebusCustomerApi baseMessagebusCustomerApi = baseMessagebusCustomerApiMapper.selectOne(baseMessagebusRouterApiQueryWrapper);
        if (baseMessagebusCustomerApi == null) {
            log.info("无上游数据，停止发布");
            throw new RuntimeException("无接口路由数据，停止操作!");
        }

        QueryWrapper<BaseMessagebusRouterApiDefault> baseMessagebusRouterApiDefaultQueryWrapper = new QueryWrapper();
        List<BaseMessagebusRouterApiDefault> baseMessagebusRouterApiDefaults = baseMessagebusRouterApiDefaultMapper.selectList(baseMessagebusRouterApiDefaultQueryWrapper);
        BaseMessagebusRouterApiDefault baseMessagebusRouterApiDefault = baseMessagebusRouterApiDefaults.get(0);

        //开始组装BODY
        JSONObject jsonObject = new JSONObject();
        apiSixBody(jsonObject, baseMessagebusInterfaceCustomerRouterApi, baseMessagebusRouterApiDefault, baseMessagebusCustomerApi, interfaceId);
        return jsonObject;
    }

    /**
     * 登录服务
     *
     * @return
     * @throws Exception
     */
    String login() throws Exception {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("username", "admin");
        jsonObject.put("password", "admin");
        Map<String, String> headers = new HashMap<>(16);
        headers.put("Content-Type", "application/json; charset=UTF-8");
        HttpResponse httpResponse = HttpUtils.doPost(LOGIN_Host, LOGIN_URI, headers, new HashMap<>(16), jsonObject.toJSONString());
        if (httpResponse.getStatusLine().getStatusCode() == HttpStatus.OK.value()) {
            String body = EntityUtils.toString(httpResponse.getEntity());
            JSONObject token = JSONObject.parseObject(body);
            JSONObject data = token.getJSONObject("data");
            String tokenStr = data.getString("token");
            if (StrUtil.isBlank(tokenStr)) {
                log.info("登录失败，停止发布");
                throw new RuntimeException("登录失败，停止发布!");
            }
            return tokenStr;
        } else {
            throw new RuntimeException("登录失败，停止发布!");
        }
    }

    /**
     * 执行发布任务
     *
     * @param token
     * @param jsonObject
     * @throws Exception
     */
    String publishTask(String token, JSONObject jsonObject) throws Exception {
        log.info("*********************************PUBLISH_Host：" + PUBLISH_Host);
        log.info("*********************************PUBLISH_URI：" + PUBLISH_URI);
        log.info("*********************************LOGIN_URI：" + LOGIN_URI);
        log.info("*********************************LOGIN_Host：" + LOGIN_Host);
        Map<String, String> headers = new HashMap<>(16);
        headers.put("Content-Type", "application/json; charset=UTF-8");
        headers.put("Authorization", token);
        System.out.println(jsonObject.toJSONString());
        HttpResponse httpResponse = HttpUtils.doPost(PUBLISH_Host, PUBLISH_URI, headers, new HashMap<>(16), jsonObject.toJSONString());
        if (!httpStatusSuccess.contains(httpResponse.getStatusLine().getStatusCode())) {
            throw new RuntimeException("发布失败!");
        }
        String body = EntityUtils.toString(httpResponse.getEntity());
        JSONObject data = JSONObject.parseObject(body);
        JSONObject value = data.getJSONObject("value");
        if (value == null) {
            throw new RuntimeException("发布失败!");
        }
        String id = value.getString("id");
        if (StrUtil.isEmpty(id)) {
            throw new RuntimeException("发布失败!");
        }
        return id;
    }

    String updateTask(String token, JSONObject jsonObject, String sixId) throws Exception {
        System.out.println(jsonObject.toJSONString());
        Map<String, String> headers = new HashMap<>(16);
        headers.put("Content-Type", "application/json; charset=UTF-8");
        headers.put("Authorization", token);
        HttpResponse httpResponse = HttpUtils.doPut(PUBLISH_Host, STOP_URI + sixId, headers, new HashMap<>(), jsonObject.toJSONString());
        if (!httpStatusSuccess.contains(httpResponse.getStatusLine().getStatusCode())) {
            throw new RuntimeException("发布失败!");
        }
        String body = EntityUtils.toString(httpResponse.getEntity());
        JSONObject data = JSONObject.parseObject(body);
        JSONObject value = data.getJSONObject("value");
        if (value == null) {
            throw new RuntimeException("发布失败!");
        }
        String id = value.getString("id");
        if (StrUtil.isEmpty(id)) {
            throw new RuntimeException("发布失败!");
        }
        return id;
    }

    /**
     * 停止路由
     *
     * @param token
     * @throws Exception
     */
    void stopOrDeleteRoutes(String token, String sixId, String type, Integer status) throws Exception {
        Map<String, String> headers = new HashMap<>(16);
        headers.put("Content-Type", "application/json; charset=UTF-8");
        headers.put("Authorization", token);
        JSONObject jsonObject = new JSONObject();
        HttpResponse httpResponse;
        if ("delete".equals(type)) {
            // 删除路由
            jsonObject.put("status", 0);
            httpResponse = HttpUtils.doDelete(PUBLISH_Host, STOP_URI + sixId, headers, new HashMap<>());
        } else {
            jsonObject.put("status", status);
            httpResponse = HttpUtils.doPatch(PUBLISH_Host, STOP_URI + sixId, headers, new HashMap<>(), jsonObject.toJSONString());
        }
        if (httpResponse.getStatusLine().getStatusCode() != HttpStatus.OK.value()) {
            throw new RuntimeException("delete".equals(type) ? "删除路由" : status == 0 ? "下线路由" : "启动路由" + "操作失败!");
        }
        log.info("delete".equals(type) ? "删除路由" : status == 0 ? "下线路由" : "启动路由" + "成功！");
    }

    /**
     * ES插件绑定
     *
     * @return
     */
    JSONObject elasticsearch() {
        JSONObject elasticsearch = new JSONObject();
        elasticsearch.put("endpoint_addr", ES_ADDR);
        JSONObject field = new JSONObject();
        //ES日志索引  固定索引名称 apisix_logger  如果需要改  则还需要改另一个服务  log_service  全局替换即可
        field.put("index", "apisix_logger");
        field.put("type", "collector");
        elasticsearch.put("field", field);
        elasticsearch.put("ssl_verify", false);
        elasticsearch.put("timeout", 60);
        elasticsearch.put("retry_delay", 1);
        elasticsearch.put("buffer_duration", 60);
        elasticsearch.put("max_retry_count", 0);
        elasticsearch.put("batch_max_size", 1000);
        elasticsearch.put("inactive_timeout", 5);
        elasticsearch.put("timeout", 60);
        elasticsearch.put("name", "elasticsearch-logger");
        elasticsearch.put("include_req_body", true);
        elasticsearch.put("include_resp_body", true);

        JSONObject auth = new JSONObject();
        auth.put("username", username);
        auth.put("password", password);
        elasticsearch.put("auth", auth);
        log.info("ES账号登录：{}，{}，{}", elasticsearch.toJSONString(), username, password);
        return elasticsearch;
    }

    /**
     * JWT
     *
     * @param jwtKey
     * @return
     */
    JSONObject jwt(String jwtKey) {
        if (StrUtil.isNotBlank(jwtKey)) {
            JSONObject jwt = new JSONObject();
            jwt.put("header", "jwt");
            jwt.put("key", jwtKey);
            //JWT 鉴权插件
            return jwt;
        }
        return null;
    }

    /**
     * 限流
     *
     * @param baseMessagebusRouterTraffic
     * @param plugins
     * @return
     */
    JSONObject traffic(BaseMessagebusInterfaceCustomerRouterApi baseMessagebusRouterTraffic, JSONObject plugins) {

        JSONObject limitConn = new JSONObject();
        limitConn.put("conn", baseMessagebusRouterTraffic.getFLimitConn());
        limitConn.put("burst", baseMessagebusRouterTraffic.getFLimitBurst());
        limitConn.put("default_conn_delay", baseMessagebusRouterTraffic.getFDefaultConnDelay());
        limitConn.put("rejected_code", 503);
        limitConn.put("key_type", "var");
        limitConn.put("key", "remote_addr");
        plugins.put("limit-conn", limitConn);

        JSONObject limitCount = new JSONObject();
        limitCount.put("count", baseMessagebusRouterTraffic.getFLimitCount());
        limitCount.put("time_window", baseMessagebusRouterTraffic.getFTimeWindow());
        limitCount.put("rejected_code", 503);
        limitCount.put("key_type", "var");
        limitCount.put("key", "remote_addr");
        plugins.put("limit-count", limitCount);

        JSONObject apiBreaker = new JSONObject();
        apiBreaker.put("break_response_code", 502);

        JSONObject unhealthy = new JSONObject();
        Integer[] codes = new Integer[1];
        codes[0] = 500;
        unhealthy.put("failures", 3);
        unhealthy.put("http_statuses", codes);
        apiBreaker.put("unhealthy", unhealthy);

        JSONObject healthy = new JSONObject();
        Integer[] healthyCode = new Integer[1];
        healthyCode[0] = 200;
        healthy.put("successes", 1);
        healthy.put("http_statuses", healthyCode);
        apiBreaker.put("healthy", healthy);
        plugins.put("api-breaker", apiBreaker);
        return apiBreaker;
    }

    /**
     * SET服务提供者信息
     *
     * @param baseMessagebusRouterApiDefault
     * @param baseMessagebusCustomerApi
     * @param upstream
     */
    void upstream(BaseMessagebusRouterApiDefault baseMessagebusRouterApiDefault, BaseMessagebusCustomerApi baseMessagebusCustomerApi, JSONObject upstream, BaseMessagebusInterfaceCustomerRouterApi baseMessagebusInterfaceCustomerRouterApi) {
        JSONObject timeout = new JSONObject();
        timeout.put("connect", baseMessagebusRouterApiDefault.getFUpstreamTimeoutConnect());
        timeout.put("send", baseMessagebusRouterApiDefault.getFUpstreamTimeoutSend());
        timeout.put("read", baseMessagebusRouterApiDefault.getFUpstreamTimeoutRead());
        if (baseMessagebusInterfaceCustomerRouterApi.getFWebSocket() != null && baseMessagebusInterfaceCustomerRouterApi.getFWebSocket() == 1 && baseMessagebusInterfaceCustomerRouterApi.getFTimeOut() != null){
            timeout.put("read", baseMessagebusInterfaceCustomerRouterApi.getFTimeOut());
        }

        upstream.put("timeout", timeout);

        JSONObject keepalivePool = new JSONObject();
        keepalivePool.put("size", baseMessagebusRouterApiDefault.getFKeepalivePoolSize());
        keepalivePool.put("idle_timeout", baseMessagebusRouterApiDefault.getFKeepalivePoolIdleTimeout());
        keepalivePool.put("requests", baseMessagebusRouterApiDefault.getFKeepalivePoolIdleRequests());
        upstream.put("keepalive_pool", keepalivePool);

        JSONObject nodes = new JSONObject();
        String[] node = baseMessagebusCustomerApi.getFIpPort().split(",");
        for (int i = 0; i < node.length; i++) {
            // i 负载权重
            nodes.put(node[i], i);
        }
        upstream.put("nodes", nodes);
        if (StrUtil.isNotEmpty(baseMessagebusCustomerApi.getFScheme()) && baseMessagebusCustomerApi.getFScheme().equalsIgnoreCase("https")) {
            JSONObject tls = new JSONObject();
            tls.put("client_cert", baseMessagebusCustomerApi.getFClientCert());
            tls.put("client_key", baseMessagebusCustomerApi.getFClientKey());
            upstream.put("tls", tls);
        }
    }

    /**
     * 组装BODY
     *
     * @param jsonObject
     * @param baseMessagebusInterfaceCustomerRouterApi
     * @param baseMessagebusRouterApiDefault
     * @param baseMessagebusCustomerApi
     * @param interfaceId
     */
    void apiSixBody(JSONObject jsonObject, BaseMessagebusInterfaceCustomerRouterApi baseMessagebusInterfaceCustomerRouterApi, BaseMessagebusRouterApiDefault baseMessagebusRouterApiDefault, BaseMessagebusCustomerApi baseMessagebusCustomerApi, String interfaceId) {
        JSONObject upstream = new JSONObject();
        jsonObject.put("name", baseMessagebusInterfaceCustomerRouterApi.getFEnCode());
        jsonObject.put("desc", baseMessagebusInterfaceCustomerRouterApi.getFName());
        jsonObject.put("status", 1);
        jsonObject.put("priority", baseMessagebusRouterApiDefault.getFPriority());
        jsonObject.put("uri", baseMessagebusInterfaceCustomerRouterApi.getFRequestUri());
        upstream.put("type", baseMessagebusRouterApiDefault.getFUpstreamType());
        upstream.put("pass_host", baseMessagebusRouterApiDefault.getFUpstreamPassHost());

        if (StrUtil.isNotEmpty(baseMessagebusRouterApiDefault.getFMethods())) {
            String[] split = baseMessagebusRouterApiDefault.getFMethods().split(",");
            ArrayList<String> methods = Lists.newArrayList(split);
            // 只有当填写了请求类型  且不包含 ALL 类型时 才需要指定类型  如果未填写请求类型或是类型为ALL   则请求six时可以不填写类型 默认为全部类型
            if (!methods.contains("ALL")) {
                jsonObject.put("methods", split);
            } else {
                jsonObject.put("methods", new JSONArray());
            }
        } else {
            jsonObject.put("methods", new JSONArray());
        }

        if (baseMessagebusInterfaceCustomerRouterApi.getFWebSocket() != null && baseMessagebusInterfaceCustomerRouterApi.getFWebSocket() == 1) {
            //接口是否是websocket代理
            jsonObject.put("enable_websocket", true);
        }

        JSONObject plugins = new JSONObject();
        JSONObject proxyRewrite = new JSONObject();
        plugins.put("proxy-rewrite", proxyRewrite);
        plugins.put("elasticsearch-logger", elasticsearch());

        if (baseMessagebusCustomerApi.getFScheme().equalsIgnoreCase("webservice")) {
            // 如果是http 或者是https 才需要改写请求地址 否则就是WEBSERVICE 接口   不需要改写地址  就直接访问  WEBSERVICE 代理插件
            JSONObject bodyTransformer = bodyTransformer(baseMessagebusInterfaceCustomerRouterApi);
            plugins.put("body-transformer", bodyTransformer);

            JSONObject headers = new JSONObject();
            JSONObject set = new JSONObject();
            set.put("Accept-Encoding", "identity");
            set.put("Content-Type", "text/xml");
            headers.put("set", set);
            proxyRewrite.put("headers", headers);

            JSONObject responseRewrite = new JSONObject();
            JSONObject headersResponseRewrite = new JSONObject();
            JSONObject setResponseRewrite = new JSONObject();
            setResponseRewrite.put("Content-Type", "application/json");
            headersResponseRewrite.put("set", setResponseRewrite);
            responseRewrite.put("headers", headersResponseRewrite);
            //WEBSERVICE 绑定插件
            plugins.put("response-rewrite", responseRewrite);
            upstream.put("scheme", "http");
        } else {
            // http https 需要改写地址
            proxyRewrite.put("uri", baseMessagebusInterfaceCustomerRouterApi.getFProxyRewrite());
            upstream.put("scheme", baseMessagebusCustomerApi.getFScheme());
            plugins.put("proxy-rewrite", proxyRewrite);
            upstream.put("scheme", baseMessagebusCustomerApi.getFScheme());
        }

        JSONObject jwt = jwt(baseMessagebusCustomerApi.getFJwtKey());
        if (jwt != null) {
            plugins.put("jwt-auth", jwt);
        }

        // 是否启用限流
        if (baseMessagebusInterfaceCustomerRouterApi.getFTrafficEnable() != null && baseMessagebusInterfaceCustomerRouterApi.getFTrafficEnable() == 1) {
            plugins.put("api-breaker", traffic(baseMessagebusInterfaceCustomerRouterApi, plugins));
        }

        JSONObject defaultParam = setDefaultParam(baseMessagebusInterfaceCustomerRouterApi);
        if (defaultParam != null && !baseMessagebusCustomerApi.getFScheme().equalsIgnoreCase("webservice")) {
            // webservice已存在body-transformer插件  用于XML解析
            plugins.put("body-transformer", defaultParam);
            JSONObject responseRewrite = new JSONObject();
            JSONObject headersResponseRewrite = new JSONObject();
            JSONObject setResponseRewrite = new JSONObject();
            setResponseRewrite.put("Content-Type", "application/json");
            headersResponseRewrite.put("set", setResponseRewrite);
            responseRewrite.put("headers", headersResponseRewrite);
            //WEBSERVICE 绑定插件
            plugins.put("response-rewrite", responseRewrite);
        }

        // TODO 如果还需要其他插件  创建方法   返回JSONObject  put plugins 即可
        jsonObject.put("plugins", plugins);
        upstream(baseMessagebusRouterApiDefault, baseMessagebusCustomerApi, upstream,baseMessagebusInterfaceCustomerRouterApi);
        jsonObject.put("upstream", upstream);
        setVars(jsonObject, interfaceId);
    }

    /**
     * SET 如果携带了默认参数 会放在param中  作为匹配规则  目前这个规则可以用于接口对某个用户授权
     *
     * @param jsonObject
     * @param interfaceId
     */
    void setVars(JSONObject jsonObject, String interfaceId) {
        QueryWrapper<BaseMessagebusRouterApiParam> baseMessagebusRouterApiParamQueryWrapper = new QueryWrapper();
        baseMessagebusRouterApiParamQueryWrapper.lambda().eq(BaseMessagebusRouterApiParam::getFCustomerRouterApiId, interfaceId);
        List<BaseMessagebusRouterApiParam> baseMessagebusRouterApiParams = baseMessagebusRouterApiParamMapper.selectList(baseMessagebusRouterApiParamQueryWrapper);
        if (CollectionUtil.isEmpty(baseMessagebusRouterApiParams)) {
            return;
        }
        //设置接口前置参数 符合参数校验  再转发到对应服务
        JSONArray jsonArray = new JSONArray();
        for (BaseMessagebusRouterApiParam baseMessagebusRouterApiParam : baseMessagebusRouterApiParams) {
            Object[] param = new Object[3];
            param[0] = "arg_" + baseMessagebusRouterApiParam.getFParamName();
            param[1] = baseMessagebusRouterApiParam.getFParamOperator();
            if (baseMessagebusRouterApiParam.getFParamOperator().equalsIgnoreCase("IN")) {
                param[2] = JSONArray.parseArray(baseMessagebusRouterApiParam.getFParamValue(), String.class);
            } else {
                param[2] = baseMessagebusRouterApiParam.getFParamValue();
            }

            jsonArray.add(param);
        }
        jsonObject.put("vars", jsonArray);
    }

    /**
     * WEBSERVICE-XML
     *
     * @param baseMessagebusInterfaceCustomerRouterApi
     * @return
     */
    JSONObject bodyTransformer(BaseMessagebusInterfaceCustomerRouterApi baseMessagebusInterfaceCustomerRouterApi) {
        JSONObject bodyTransformer = new JSONObject();
        JSONObject request = new JSONObject();
        JSONObject response = new JSONObject();
        request.put("template", baseMessagebusInterfaceCustomerRouterApi.getFRequestTemplate()
                .replaceAll("\t", "")
                .replaceAll("\r", "")
                .replaceAll("\n", ""));
        response.put("template", baseMessagebusInterfaceCustomerRouterApi.getFResponseTemplate()
                .replaceAll("\t", "")
                .replaceAll("\r", "")
                .replaceAll("\n", ""));

        bodyTransformer.put("request", request);
        bodyTransformer.put("response", response);
        return bodyTransformer;
    }

    /**
     * 如果填写了默认请求参数  会带给服务端  放BODY中
     *
     * @return
     */
    JSONObject setDefaultParam(BaseMessagebusInterfaceCustomerRouterApi baseMessagebusInterfaceCustomerRouterApi) {
        if (StrUtil.isEmpty(baseMessagebusInterfaceCustomerRouterApi.getFDefaultParam()) && StrUtil.isEmpty(baseMessagebusInterfaceCustomerRouterApi.getFReturnParam())) {
            return null;
        }
        JSONObject bodyTransformer = new JSONObject();

        if (StrUtil.isNotEmpty(baseMessagebusInterfaceCustomerRouterApi.getFDefaultParam())) {
            JSONObject request = new JSONObject();
            // 校验 格式异常 直接报异常
            try {
                JSONObject check = JSONObject.parseObject(baseMessagebusInterfaceCustomerRouterApi.getFDefaultParam());
            } catch (Exception e) {
                throw new RuntimeException("JSON格式异常，停止发布!");
            }

            request.put("template", baseMessagebusInterfaceCustomerRouterApi.getFDefaultParam()
                    .replaceAll("\t", "")
                    .replaceAll("\r", "")
                    .replaceAll("\n", ""));
            bodyTransformer.put("request", request);
        }

        if (StrUtil.isNotEmpty(baseMessagebusInterfaceCustomerRouterApi.getFReturnParam())) {
            JSONObject response = new JSONObject();
            response.put("template", baseMessagebusInterfaceCustomerRouterApi.getFReturnParam()
                    .replaceAll("\t", "")
                    .replaceAll("\r", "")
                    .replaceAll("\n", ""));
            bodyTransformer.put("response", response);
        }
        return bodyTransformer;
    }
}
