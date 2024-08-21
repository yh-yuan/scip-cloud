package scip.base.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.nacos.api.naming.NamingService;
import com.alibaba.nacos.api.naming.pojo.Instance;
import com.alibaba.nacos.api.naming.pojo.ListView;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import scip.base.entity.BaseDeploymentlog;
import scip.base.entity.BaseTenantResource;
import scip.base.entity.ConfModel;
import scip.base.entity.ServModel;
import scip.base.mapper.BaseTenantResourceMapper;
import scip.base.service.BaseDeploymentlogService;
import scip.base.service.BaseDeploymentsublogService;
import scip.base.service.BaseTenantResourceService;
import scip.base.util.RegistryUtil;
import scip.util.IpUtil;
import scip.util.RandomUtil;
import scip.util.RedisUtil;
import scip.util.UserProvider;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
* @description 针对表【base_tenant_resource】的数据库操作Service实现
*/
@Service
public class BaseTenantResourceServiceImpl extends ServiceImpl<BaseTenantResourceMapper, BaseTenantResource>
    implements BaseTenantResourceService {

    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private BaseDeploymentlogService baseDeploymentlogService;
    @Autowired
    private BaseDeploymentsublogService baseDeploymentsublogService;

    @Value("${spring.cloud.nacos.discovery.server-addr}")
    private String server_addr;
    @Value("${spring.cloud.nacos.discovery.namespace}")
    private String nacos_namespace;
    @Value("${config.RestartDelayTime}")
    private int restart_delay_time;

    /**
     * 热更新
     * @param id 租户资源id
     * @return
     */
    @Async
    public void executeAsyncTask(String id) throws Exception {
        String online = "on"; // 服务上下线状态
        ServModel onlineModel = new ServModel();
        //记录日志
        String taskId = saveMainLogTable("0", null,"1");
        //获取资源信息
        BaseTenantResource tenantResource = RegistryUtil.getResource(id,taskId);
        BaseDeploymentlog changeResourceName = new BaseDeploymentlog();
        changeResourceName.setId(taskId);
        changeResourceName.setRemark(tenantResource.getResourceName());
        baseDeploymentlogService.updateById(changeResourceName);
        System.out.println("json转换JSONObject 开始"+tenantResource.getJson());
        JSONObject obj = JSONObject.parseObject(tenantResource.getJson()+"");
        System.out.println("json转换JSONObject 完成"+obj);
        if(ObjectUtils.isEmpty(obj)){
            log.error(RegistryUtil.recordJson(taskId, "", "0", "获取资源信息json数据为空！")+"");
            throw new Exception("json数据为空！");
        }
        String serviceName = tenantResource.getResourceName()+"";
        String fileName = serviceName + "-" + tenantResource.getResourceVersion() + ".jar";
        String minioUrl = obj.get("minioUrl")+""+ obj.get("bucket") + "/" + fileName;
        String nacosAddr = obj.get("ip") + ":" + obj.get("port");
        JSONArray ftpConfig = (JSONArray) obj.get("ftpConfig");

        //记录ip防止重复点击
        Object accessToken = preventDuplicateClicks(obj.get("namespace").toString());

        try {
            if(ObjectUtils.isEmpty(accessToken)) {
                String httpUrl = "http://"+nacosAddr+"/nacos/v1/auth/users/login?username="+obj.get("userName")+"&password="+obj.get("password");
                //获取nacos登录token
                accessToken = nacosLogin(obj.get("namespace").toString(), httpUrl, taskId);
                if(ObjectUtils.isEmpty(accessToken)){
                    log.error(RegistryUtil.recordJson(taskId, "", "0", serviceName+"nacos登录token获取失败！")+"");
                    throw new Exception(serviceName+"nacos登录token获取失败！");
                }
            }

            Properties properties = new Properties();
            properties.put("serverAddr", nacosAddr);
            properties.put("namespace", obj.get("namespace").toString());
            NamingService naming = NacosFactory.createNamingService(properties); // 创建NamingService实例用于服务查询
            List<Instance> services = naming.getAllInstances(serviceName); // 获取指定服务的所有实例
            if(services.size()==0){
                log.error(RegistryUtil.recordJson(taskId, "", "0", serviceName+"服务未启动！")+"");
                throw new Exception(serviceName+"服务未启动！");
            }
            // 获取指定服务的所有实例
            RegistryUtil.getInstance(nacosAddr, obj.get("namespace").toString(), serviceName, taskId);

            for (Instance instance : services) { // 遍历服务实例，将其信息组织成Map加入到结果列表中
                String ftpUserName = null;
                String ftpPassword = null;
                String ftpIp = null;
                int ftpPort = 0;
                String resourceUrl = null;
                String remoteServiceName = null;
                for(int i=0; i<ftpConfig.size(); i++) {
                    Map row = (Map) ftpConfig.get(i);
                    ftpIp = row.get("ftpIp").toString();
                    ftpPort = Integer.parseInt(row.get("ftpPort").toString());
//                    log.error("ftpIp:"+ftpIp+",,,ftpPort:"+ftpPort);
//                    log.error("ftpIp:"+instance.getIp()+",,,ftpPort:"+instance.getPort());
                    if(ftpIp.equals(instance.getIp()) && ftpPort==instance.getPort()){
                        ftpUserName = row.get("ftpUserName").toString();
                        ftpPassword = row.get("ftpPassword").toString();
                        resourceUrl = row.get("resourceUrl").toString();
                        remoteServiceName = row.get("remoteServiceName").toString();
                        break;
                    }
                }
                if(ObjectUtils.isEmpty(ftpUserName)||ObjectUtils.isEmpty(ftpPassword)||ObjectUtils.isEmpty(ftpIp)||
                        ObjectUtils.isEmpty(obj.get("ftpPort"))||ObjectUtils.isEmpty(remoteServiceName)){
                    log.error(RegistryUtil.recordJson(taskId, "", "0", "ftpConfig配置错误！")+"");
                }
                // ServModel数据填充
                ServModel servModel = RegistryUtil.dataFill(instance, accessToken, serviceName, nacosAddr,
                        obj.get("namespace").toString(), false);
                // 调用下线实例接口
                RegistryUtil.registry(servModel,taskId);
                TimeUnit.SECONDS.sleep(10); // 休眠10秒
                onlineModel = servModel; // 防止下线后异常
                onlineModel.setEnabled(true); // 下线后异常切换上线
                online = "off";
                //1、附件上传 从minio上传jar包到指定目录  2、重启服务
                RegistryUtil.upload(ftpUserName, ftpPassword, ftpIp, Integer.parseInt(obj.get("ftpPort").toString()), minioUrl,
                        resourceUrl, fileName, taskId);
                TimeUnit.SECONDS.sleep(restart_delay_time); // 休眠N秒

                //重启服务
                RegistryUtil.restartService(ftpIp, Integer.parseInt(obj.get("ftpPort").toString()), remoteServiceName,
                        ftpUserName, ftpPassword, taskId);
                // ServModel数据填充
                servModel = RegistryUtil.dataFill(instance, accessToken, serviceName, nacosAddr,
                        obj.get("namespace").toString(), true);
                TimeUnit.SECONDS.sleep(restart_delay_time); // 休眠N秒
                // 调用上线实例接口
                RegistryUtil.registry(servModel,taskId);
                TimeUnit.SECONDS.sleep(5); // 休眠N秒
                online = "on";
                // 长轮询查实力是否已启用
                tableLookUp(serviceName, instance, nacosAddr, obj.get("namespace").toString(), taskId);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception(e.getMessage());
        } finally {
            if(online.equals("off")){
                RegistryUtil.registry(onlineModel,taskId); // 调用上线实例接口
            }
        }
        BaseTenantResource entity = new BaseTenantResource();
        entity.setId(id);
        entity.setLastModifyUserId(UserProvider.getLoginUserId());
        entity.setLastModifyTime(new Date());
        saveOrUpdate(entity);

        BaseDeploymentlog deploymentlog = new BaseDeploymentlog();
        deploymentlog.setId(taskId);
        deploymentlog.setReturnStatus("1");
        baseDeploymentlogService.updateById(deploymentlog);
    }

    public Object preventDuplicateClicks(String namespace) throws Exception {
        String key = "nacos:token:"+namespace;
        Object accessToken = redisUtil.getString(key);
        // 记录ip防止重复点击
        String ip = IpUtil.getIpAddr();
        Object liveTime = redisUtil.getString("nacos:discovery:"+ip);
        if(ObjectUtils.isEmpty(liveTime)){
            redisUtil.insert("nacos:discovery:"+ip, ip, 10); //过期时间10s
        }else{
            throw new Exception("请勿频繁操作！");
        }
        return accessToken;
    }

    public Object nacosLogin(String namespace, String httpUrl, String taskId) throws Exception {
        String key = "nacos:token:"+namespace;
        Object accessToken = null;
        String status = "0";
        String remark = "Nacos登录成功";
        try {
            // 创建HttpClient实例
            HttpClient httpClient = HttpClients.createDefault();
            // 创建HttpGet实例，设置请求的URL
            HttpPost httpPost = new HttpPost(httpUrl);
            // 执行请求并获得响应
            HttpResponse response = httpClient.execute(httpPost);
            // 从响应对象中提取字符串
            String result = EntityUtils.toString(response.getEntity());
            if(result==null) {
                throw new Exception("Nacos登录失败！");
            }
            JSONObject jsonObject = JSONObject.parseObject(result);
            if(jsonObject.get("accessToken")==null && jsonObject.get("tokenTtl")==null) {
                log.error(RegistryUtil.recordJson(taskId, "", "0", "获取accessToken失败！")+"");
                throw new Exception("获取accessToken失败！");
            }
            accessToken = jsonObject.get("accessToken")+"";
            // 获取token时效
            int tokenTtl = Integer.parseInt(jsonObject.get("tokenTtl")+"");
            redisUtil.insert(key, accessToken, tokenTtl); // 18000默认时效
            status = "1";
        } catch (Exception e) {
            e.printStackTrace();
            remark = e.getMessage();
            log.error(RegistryUtil.recordJson(taskId, "", "0", remark)+"");
        } finally {
            baseDeploymentsublogService.saveSubLogTable(taskId,"登录Nacos",status,remark);
        }
        return accessToken;
    }

    public void tableLookUp(String serviceName, Instance instance, String nacosAddr, String namespace, String taskId) throws Exception {
        boolean conditionMet = false;
        int limiter = 0;
        // 长轮询查表
        do {
            if (limiter>20) {
                // 超时未满足条件
                log.error(RegistryUtil.recordJson(taskId, "", "0", "超过最大查询次数！")+"");
                throw new Exception("超过最大查询次数！");
            }
            conditionMet = RegistryUtil.checkCondition(serviceName, instance, nacosAddr, namespace);
            limiter = limiter+1;
            // 如果条件未满足，则休眠一段时间后继续循环
            if (!conditionMet) {
                try {
                    TimeUnit.SECONDS.sleep(5); // 休眠5秒
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break; // 如果被中断，则退出循环
                }
            }
        } while (!conditionMet); // 条件未满足则继续循环

        if (conditionMet) {
//            log.info("满足条件ok！");
        } else {
            // 超时未满足条件
            log.error(RegistryUtil.recordJson(taskId, "", "0", "超时未满足条件，查表失败！")+"");
            throw new Exception("超时未满足条件，查表失败！");
        }
    }

    /**
     * 根据提供的id从Nacos服务器获取服务列表。
     *
     * @param id 用于获取Nacos配置信息的唯一标识。
     * @return 返回一个包含操作状态信息和服务列表的Map对象。
     */
    public Map getList(String id) {
        Map result = new HashMap();
        List<String> list = null;
        try {
            BaseTenantResource tenantResource = RegistryUtil.getResource(id,null);
            JSONObject obj = JSONObject.parseObject(tenantResource.getJson()+"");
            if(ObjectUtils.isEmpty(obj)){
                result.put("msg","json数据为空！");
                return result;
            }
            String namespace = obj.get("namespace")+"";
            String nacosAddr = obj.get("ip") + ":" + obj.get("port");
            // 初始化Nacos客户端属性
            Properties properties = new Properties();
            properties.put("serverAddr", nacosAddr);
            if (namespace != null) {
                properties.put("namespace", namespace);
            }

            // 创建NamingService实例，用于与Nacos服务器交互
            NamingService naming = NacosFactory.createNamingService(properties);

            // 从Nacos服务器获取服务名称列表
            ListView<String> services = naming.getServicesOfServer(1, 50);

            // 将服务名称列表转换为Java List集合
            list = new ArrayList<>();
            for (String serviceName : services.getData()) {
                list.add(serviceName);
            }
        } catch (NacosException e) {
            e.printStackTrace();
            result.put("msg","errorException！");
            return result;
        }
        result.put("msg","ok");
        result.put("list", list);
        return result;
    }

    /**
     * 从Nacos服务发现平台获取指定服务的所有实例信息。
     *
     * @param id 用于从RegistryUtil获取资源信息的标识符。
     * @return 返回一个Map对象，其中包含服务发现的结果信息。
     */
    public Map discovery(String id) {
        Map result = new HashMap();
        BaseTenantResource tenantResource = RegistryUtil.getResource(id,null);
        JSONObject obj = JSONObject.parseObject(tenantResource.getJson()+"");
        String serviceName = tenantResource.getResourceName()+"";
        if(ObjectUtils.isEmpty(obj)){
            result.put("msg","json数据为空！");
            return result;
        }
        String namespace = obj.get("namespace")+"";
        String nacosAddr = obj.get("ip") + ":" + obj.get("port");

        List<String> list = new ArrayList<>();
        // 初始化Nacos客户端属性
        Properties properties = new Properties();
        properties.put("serverAddr", nacosAddr);
        if (namespace != null) {
            properties.put("namespace", namespace);
        }

        try {
            // 创建NamingService实例用于服务查询
            NamingService naming = NacosFactory.createNamingService(properties);

            // 获取指定服务的所有实例
            List<Instance> services = naming.getAllInstances(serviceName);

            // 遍历服务实例，将其信息组织成Map加入到结果列表中
            for (Instance instance : services) {
                String str = "ServiceName: " + serviceName
                        + ", Ip: " + instance.getIp() + ", Port: " + instance.getPort()
                        + ", Ephemeral: " + instance.isEphemeral() + ", Weight: " + instance.getWeight()
                        + ", Healthy: " + instance.isHealthy() + ", Metadata: " + instance.getMetadata()
                        + ", ClusterName: " + instance.getClusterName() + ", ServiceName: " + instance.getServiceName()
                        + ", Enabled: " + instance.isEnabled();
                list.add(str);
            }

            result.put("msg","ok");
            result.put("list", list);
        } catch (NacosException e) {
            e.printStackTrace();
            result.put("msg","errorException！");
            return result;
        }
        return result;
    }

    /**
     * 获取配置信息
     * @param id 资源的唯一标识符
     * @return 返回一个包含配置信息的Map对象。
     */
    public Map getConfigs(String id) {
        Map result = new HashMap();
        BaseTenantResource tenantResource = RegistryUtil.getResource(id,null);
        JSONObject obj = JSONObject.parseObject(tenantResource.getJson()+"");
        if(ObjectUtils.isEmpty(obj)){
            result.put("msg","json数据为空！");
            return result;
        }
        String namespace = obj.get("namespace")+"";
        String nacosAddr = obj.get("ip") + ":" + obj.get("port");

        String key = "nacos:token:"+namespace;
        Object accessToken = redisUtil.getString(key);
        try {
            if(ObjectUtils.isEmpty(accessToken)) {
                // 创建HttpClient实例
                HttpClient httpClient = HttpClients.createDefault();
                // 创建HttpGet实例，设置请求的URL
                HttpPost httpPost = new HttpPost("http://"+nacosAddr+"/nacos/v1/auth/users/login?username=nacos&password=nacos");
                // 执行请求并获得响应
                HttpResponse response = httpClient.execute(httpPost);
                // 从响应对象中提取字符串
                String str = EntityUtils.toString(response.getEntity());
                if(str==null) {
                    result.put("msg","Nacos登录失败！");
                    return result;
                }
                JSONObject jsonObject = JSONObject.parseObject(str);
                if(jsonObject.get("accessToken")==null && jsonObject.get("tokenTtl")==null) {
                    result.put("msg","获取accessToken失败！");
                    return result;
                }
                accessToken = jsonObject.get("accessToken")+"";

                int tokenTtl = Integer.parseInt(jsonObject.get("tokenTtl")+"");

                redisUtil.insert(key, accessToken, tokenTtl); // 18000默认时效
            }

            String url = "http://"+nacosAddr+"/nacos/v1/cs/configs?dataId=&group=&appName=&config_tags=&pageNo=1&pageSize=50&tenant="
                    +namespace+"&search=accurate&accessToken="+accessToken;
            // 创建HttpClient实例
            HttpClient httpClient = HttpClients.createDefault();
            // 创建HttpGet实例，设置请求的URL
            HttpGet httpGet = new HttpGet(url);
            // 执行请求并获得响应
            HttpResponse response = httpClient.execute(httpGet);
            // 从响应对象中提取字符串
            String res = EntityUtils.toString(response.getEntity());
            // 输出结果
            result.put("msg","ok");
            result.put("list", res);
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            result.put("msg","errorException！");
            return result;
        }
    }

    /**
     * 更新配置信息
     *
     * @param confModel 包含配置信息的模型对象，需要包括dataId（配置ID），content（配置内容），id（资源ID）
     * @return 返回一个Map对象，包含操作结果信息
     */
    public Map updateConfig(ConfModel confModel) {
        Map result = new HashMap();
        if(ObjectUtils.isEmpty(confModel) || ObjectUtils.isEmpty(confModel.getDataId())
                || ObjectUtils.isEmpty(confModel.getId()) ){
            result.put("msg","缺少请求参数！");
            return result;
        }
        //记录日志
        String taskId = saveMainLogTable("0", null,"2");
        BaseTenantResource tenantResource = RegistryUtil.getResource(confModel.getId(),taskId);
        BaseDeploymentlog changeResourceName = new BaseDeploymentlog();
        changeResourceName.setId(taskId);
        changeResourceName.setRemark(tenantResource.getResourceName());
        baseDeploymentlogService.updateById(changeResourceName);
        JSONObject obj = JSONObject.parseObject(tenantResource.getJson()+"");
        if(ObjectUtils.isEmpty(obj)){
            result.put("msg","json数据为空！");
            return result;
        }
        String nacosAddr = obj.get("ip") + ":" + obj.get("port");

        try {
            Properties propert = new Properties();
            propert.put("serverAddr", server_addr);
            propert.put("namespace", nacos_namespace);
            // 获取配置服务
            ConfigService configService = NacosFactory.createConfigService(propert);

            Properties properties = new Properties();
            properties.put("serverAddr", nacosAddr);
            properties.put("namespace", obj.get("namespace").toString());
            // 获取配置服务
            ConfigService remoteConfigService = NacosFactory.createConfigService(properties);
            for(String dataId:confModel.getDataId()) {
                String configContent = configService.getConfig(dataId, "DEFAULT_GROUP", 5000); // 5000为超时时间毫秒
                if(!ObjectUtils.isEmpty(configContent)){
                    boolean res = remoteConfigService.publishConfig(dataId,"DEFAULT_GROUP", configContent, "yaml");
                }
            }
        } catch (NacosException e) {
            e.printStackTrace();
            result.put("msg","errorException:修改失败！");
            return result;
        }
        result.put("msg","ok");
        return result;
    }

    /**
     * 保存主日志表信息。
     *
     * 该方法用于创建并保存一个部署日志条目，包括生成任务ID、设置创建时间、关联创建用户、
     * 以及记录操作状态、备注和类型。此方法对于跟踪和审计系统中的部署操作非常有用。
     *
     * @param status 操作状态，表示此次操作的成功与否。
     * @param remark 备注信息，可以是操作的详细说明或者额外的注释。
     * @param type 操作类型，用于区分不同的操作性质，比如部署、更新、回滚等。
     * @return 生成的任务ID，用于唯一标识此次操作。
     */
    public String saveMainLogTable(String status, String remark, String type) {
        String taskId = RandomUtil.uuId();
        BaseDeploymentlog entity=new BaseDeploymentlog();
        entity.setId(taskId);
        entity.setCreatorTime(new Date());
        entity.setCreatorUserId(UserProvider.getLoginUserId());
        entity.setReturnStatus(status);
        entity.setRemark(remark);
        entity.setType(type);
        baseDeploymentlogService.save(entity);
        return taskId;
    }

    @Autowired
    private BaseTenantResourceMapper baseTenantResourceMapper;

    @Override
    public BaseTenantResource selectByPrimaryKey(String id) {
        return baseTenantResourceMapper.selectByPrimaryKey(id);
    }

//    @Override
//    public boolean saveBatch(Collection<BaseTenantResource> entityList, int batchSize) {
//        return false;
//    }
//
//    @Override
//    public boolean saveOrUpdateBatch(Collection<BaseTenantResource> entityList, int batchSize) {
//        return false;
//    }
//
//    @Override
//    public boolean updateBatchById(Collection<BaseTenantResource> entityList, int batchSize) {
//        return false;
//    }
//
//    @Override
//    public boolean saveOrUpdate(BaseTenantResource entity) {
//        return false;
//    }
//
//    @Override
//    public BaseTenantResource getOne(Wrapper<BaseTenantResource> queryWrapper, boolean throwEx) {
//        return null;
//    }
//
//    @Override
//    public Map<String, Object> getMap(Wrapper<BaseTenantResource> queryWrapper) {
//        return null;
//    }
//
//    @Override
//    public <V> V getObj(Wrapper<BaseTenantResource> queryWrapper, Function<? super Object, V> mapper) {
//        return null;
//    }
//
//    @Override
//    public Class<BaseTenantResource> getEntityClass() {
//        return null;
//    }
}




