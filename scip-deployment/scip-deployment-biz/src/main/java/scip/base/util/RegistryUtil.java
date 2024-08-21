package scip.base.util;

import cn.hutool.json.JSONObject;
import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.nacos.api.naming.NamingService;
import com.alibaba.nacos.api.naming.pojo.Instance;
import com.jcraft.jsch.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import scip.base.entity.BaseDeploymentsublog;
import scip.base.entity.BaseTenantResource;
import scip.base.entity.ServModel;
import scip.base.mapper.BaseDeploymentsublogMapper;
import scip.base.mapper.BaseTenantResourceMapper;
import scip.database.util.ToBase64Utils;
import scip.util.RandomUtil;
import scip.util.UserProvider;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.io.*;
import java.util.*;

@Slf4j
@Component
public class RegistryUtil {

    @Resource
    private BaseDeploymentsublogMapper subLogMapper;
    @Resource
    private BaseTenantResourceMapper baseTenantResourceMapper;

    private static RegistryUtil registryUtil;

    @PostConstruct
    public void init(){
        registryUtil = this;
    }

    public static void getInstance(String nacosAddr, String namespace, String serviceName, String taskId) throws Exception {
        String status = "0";
        String remark = "成功";
        Properties properties = new Properties();
        List<Instance> services = null;
        try {
            properties.put("serverAddr", nacosAddr);
            if (namespace != null) {
                properties.put("namespace", namespace);
            }
            NamingService naming = NacosFactory.createNamingService(properties); // 创建NamingService实例用于服务查询
            services = naming.getAllInstances(serviceName); // 获取指定服务的所有实例
            if(services.size()==0){
                remark = serviceName+"服务未启动！";
            }else{
                status = "1";
            }
        } catch (NacosException e) {
            e.printStackTrace();
            remark = e.getMessage();
            log.error(RegistryUtil.recordJson(taskId, "", "0", remark)+"");
        } finally {
            registryUtil.subLogMapper.insertDeploymentsublog(dataFill(taskId,"获取服务实例",status,remark));
        }
        if(status.equals("0")){
            throw new Exception(remark);
        }
    }

    public static BaseTenantResource getResource(String id, String taskId) {
        String status = "0";
        String remark = "成功";
        BaseTenantResource tenantResource = new BaseTenantResource();
        try {
            BaseTenantResource btr = registryUtil.baseTenantResourceMapper.selectByPrimaryKey(id);
            if(!ObjectUtils.isEmpty(btr)) {
                tenantResource = btr;
                status = "1";
            }else{
                remark = "未查到该资源信息！";
            }
        } catch (Exception e) {
            e.printStackTrace();
            remark = e.getMessage();
            log.error(RegistryUtil.recordJson(taskId, "", "0", remark)+"");
        } finally {
            if(!ObjectUtils.isEmpty(taskId)){
                registryUtil.subLogMapper.insertDeploymentsublog(dataFill(taskId,"获取资源表信息",status,remark));
            }
        }
        return tenantResource;
    }

    public static boolean checkCondition(String serviceName, Instance instance, String nacosAddr, String namespace) {
        try {
            Properties properties = new Properties();
            properties.put("serverAddr", nacosAddr);
            if (namespace != null) {
                properties.put("namespace", namespace);
            }
            // 创建NamingService实例用于服务查询
            NamingService naming = NacosFactory.createNamingService(properties);
            // 查询特定服务的所有实例
            List<Instance> healths = naming.selectInstances(serviceName, true);
            // 输出实例信息
            for (Instance healthy : healths) {
                if ((instance.getIp() + ":" + instance.getPort()).equals(healthy.getIp() + ":" + healthy.getPort())) {
                    return true;
                }
            }
        } catch (NacosException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * 重启远程服务。
     * 通过执行命令行指令来重启指定的远程服务，并通过FTP密码授权。
     * 使用Runtime.getRuntime().exec()执行命令，并捕获命令执行的结果。
     *
     * @param ftpAddr 远程服务器地址。
     * @param remoteServiceName 需要重启的远程服务名称。
     * @param ftpUserName FTP用户名，用于sudo权限验证。
     * @param ftpPassword FTP密码，用于sudo权限验证。
     * @param taskId 任务ID，用于日志记录和问题追踪。
     * @throws Exception 如果服务重启失败或出现其他异常。
     */
    public static void restartService(String ftpAddr, int port, String remoteServiceName, String ftpUserName, String ftpPassword, String taskId) throws Exception {
        String status = "0";
        String remark = "成功";
//        int port = 22; // SSH 端口，默认是22
        String command = "echo "+ftpPassword+" | sudo -S systemctl restart "+remoteServiceName+".service";
        System.out.println(ftpAddr+" "+port+"重启服务"+remoteServiceName);
        try {
            JSch jsch = new JSch();
            Session session = jsch.getSession(ftpUserName, ftpAddr, port);
            session.setPassword(ftpPassword);
            session.setConfig("StrictHostKeyChecking", "no");
            session.connect();

            // 执行命令
            StringBuffer output = new StringBuffer();
            ChannelExec exec = (ChannelExec) session.openChannel("exec");
            exec.setCommand(command);
            exec.setErrStream(System.err);
            exec.setOutputStream(System.out);
            exec.setInputStream(null);
            exec.connect();

            // 等待命令执行完毕
            while (!exec.isClosed()) {
                Thread.sleep(100);
            }
            status="1";
            exec.disconnect();
            session.disconnect();

        } catch (Exception e) {
            e.printStackTrace();
            remark = e.getMessage();
            log.error(RegistryUtil.recordJson(taskId, "", "0", remark)+"");
        } finally {
            registryUtil.subLogMapper.insertDeploymentsublog(dataFill(taskId,ftpAddr+" "+port+"重启服务",status,remark));
        }
        if(status.equals("0")){
            throw new Exception(ftpAddr+" "+port+"服务重启失败！");
        }

    }

    public static ServModel dataFill(Instance instance, Object accessToken, String serviceName, String nacosAddr, String namespace, boolean enabled) {
        ServModel servModel = new ServModel();
        servModel.setIp(instance.getIp());
        servModel.setPort(instance.getPort());
        servModel.setAccessToken(accessToken+"");
        servModel.setServiceName(serviceName);
        servModel.setEnabled(enabled); // 上下线
        servModel.setNacosAddr(nacosAddr);
        servModel.setNamespace(namespace);
        servModel.setAccessToken(accessToken+"");
        return servModel;
    }

    /**
     * 服务注册与注销接口
     * 通过接收ServModel，将服务上线或下线
     *
     * @param
     * @return 成功返回操作结果
     */
    public static void registry(ServModel servModel,String taskId) throws IOException {
        String status = "0";
        String remark = "成功";
        if(ObjectUtils.isEmpty(servModel) || ObjectUtils.isEmpty(servModel.getServiceName())
                || ObjectUtils.isEmpty(servModel.getIp()) || ObjectUtils.isEmpty(servModel.getPort())
                || ObjectUtils.isEmpty(servModel.getAccessToken()) || ObjectUtils.isEmpty(servModel.getEnabled())
                || ObjectUtils.isEmpty(servModel.getNacosAddr()) || ObjectUtils.isEmpty(servModel.getNamespace()) ){
            log.error(RegistryUtil.recordJson(taskId, "", "0", "缺少请求参数")+"");
            registryUtil.subLogMapper.insertDeploymentsublog(dataFill(taskId,"服务上线或下线",status,"缺少请求参数"));
            throw new IOException("缺少请求参数");
        }
        String url = "http://"+servModel.getNacosAddr()+"/nacos/v1/ns/instance?&accessToken="+servModel.getAccessToken();
        String result = null;
        try {
            MultipartEntityBuilder builder = MultipartEntityBuilder.create();
            builder.addTextBody("serviceName",servModel.getServiceName());
            builder.addTextBody("clusterName","DEFAULT");
            builder.addTextBody("groupName","DEFAULT_GROUP");
            builder.addTextBody("ip",servModel.getIp());
            builder.addTextBody("port",servModel.getPort()+"");
            builder.addTextBody("ephemeral","true");
            builder.addTextBody("namespaceId",servModel.getNamespace());
            if(servModel.getEnabled()){
                builder.addTextBody("enabled", "true");
            }else{
                builder.addTextBody("enabled", "false");
            }
            System.out.println(servModel.getIp()+" "+servModel.getPort()+" "+servModel.getServiceName()+"服务"+(servModel.getEnabled()?"上线":"下线"));

//            result = "";
            //不需要手动关闭httpClient
            HttpClient httpClient = HttpClientBuilder.create().build();
            HttpPut httpPut = new HttpPut(url);

            // 构建form-data请求体
            HttpEntity entity = builder.build();
            httpPut.setEntity(entity);

            // 发送请求并获取响应
            HttpResponse response = httpClient.execute(httpPut);
            HttpEntity responseEntity = response.getEntity();
            result = EntityUtils.toString(responseEntity); // 成功返回ok
            if(!result.equals("ok")){
                remark = "发送请求获取响应失败";
                throw new IOException(remark);
            }else{
                status = "1";
            }
        } catch (IOException e) {
            e.printStackTrace();
            remark = e.getMessage();
            log.error(RegistryUtil.recordJson(taskId, "", "0", remark)+"");
        } finally {
            registryUtil.subLogMapper.insertDeploymentsublog(dataFill(taskId,servModel.getIp()+" "+servModel.getPort()+" "+servModel.getServiceName()+"服务"+(servModel.getEnabled()?"上线":"下线"),status,remark));
        }
    }

    /**
     * 附件上传接口
     *
     * @param
     * @return ActionResult
     */
    public static void upload(String user, String password, String host, int port, String minioUrl, String remoteDir,
                                String fileName, String taskId) throws Exception {
        File file = ToBase64Utils.urlToFile(minioUrl); // 转文件
        String status = "0";
        String remark = "附件上传成功";
        String errorMsg = "";
        if(ObjectUtils.isEmpty(file)){
            errorMsg = errorMsg +host+"缺少请求参数 file，地址：" + minioUrl + "没获取到文件 ";
        }
        if(ObjectUtils.isEmpty(remoteDir)){
            errorMsg = errorMsg +host+"缺少请求参数 remoteDir ";
        }
        if(ObjectUtils.isEmpty(fileName)){
            errorMsg = errorMsg +host+"缺少请求参数 fileName ";
        }
        if(ObjectUtils.isEmpty(user) || ObjectUtils.isEmpty(password) || ObjectUtils.isEmpty(host) || ObjectUtils.isEmpty(port)
                || ObjectUtils.isEmpty(file) || ObjectUtils.isEmpty(remoteDir) || ObjectUtils.isEmpty(fileName)) {
            log.error(RegistryUtil.recordJson(taskId, "", "0", errorMsg)+"");
            registryUtil.subLogMapper.insertDeploymentsublog(dataFill(taskId,host+"上传附件", status, errorMsg));
            throw new Exception(errorMsg);
        }

        JSch jsch = new JSch();
        Session session = null;
        Channel channel = null;
        ChannelSftp sftpChannel = null;
        try {
//            File file = new File(localFile);
            // 封装Base64编码为InputStream
            InputStream inputStream = new FileInputStream(file);
            log.info("{user:"+user+"，host:"+host+"，port:"+port+"，remoteDir:"+remoteDir+"}，开始上传附件...");
            // 建立SSH会话
            session = jsch.getSession(user, host, port);
            session.setConfig("StrictHostKeyChecking", "no");
            session.setPassword(password);
            session.connect();
            // 开启SFTP通道
            channel = session.openChannel("sftp");
            channel.connect();
            sftpChannel = (ChannelSftp) channel;

            sftpChannel.cd(remoteDir);
//            sftpChannel.put(localFile, new File(localFile).getName());
            // 上传文件
            sftpChannel.put(inputStream, fileName);

            status = "1";

        } catch (Exception e) {
            e.printStackTrace();
            remark = e.getMessage();
            log.error(RegistryUtil.recordJson(taskId, "", "0", remark)+"");
        } finally {
            // Close the channels and the session.
            if (sftpChannel != null) {
                sftpChannel.exit();
            }
            if (channel != null) {
                channel.disconnect();
            }
            if (session != null) {
                session.disconnect();
            }
            registryUtil.subLogMapper.insertDeploymentsublog(dataFill(taskId,host+"附件上传",status,remark));
        }

        if(status.equals("0")){
            throw new Exception(host+"附件上传失败" + remark);
        }
    }

    public static BaseDeploymentsublog dataFill(String taskId, String messageBody, String status, String remark){
        BaseDeploymentsublog entity=new BaseDeploymentsublog();
        entity.setId(RandomUtil.uuId());
        entity.setCreatorTime(new Date());
        entity.setCreatorUserId(UserProvider.getLoginUserId());
        entity.setTaskId(taskId);
        entity.setMessageBody(messageBody);
        entity.setReturnStatus(status);
        entity.setRemark(remark);
        return entity;
    }

    public static JSONObject recordJson(String taskId, String id, String status, String remark) {
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("taskId", taskId);
        map.put("id", id);
        map.put("status", status);
        map.put("remark", remark);
        JSONObject json = new JSONObject(map);
        return json;
    }

}
