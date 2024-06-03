package scip.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpResponse;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import scip.entity.BaseMessagebus;
import scip.entity.BaseMessagebusRouter;
import scip.mapper.BaseMessagebusMapper;
import scip.mapper.BaseMessagebusRouterMapper;
import scip.service.EsbXmlService;
import scip.util.FileDownloadUtil;
import scip.util.HttpUtils;
import scip.vo.FileVO;
import scip.vo.HawtioRouteMessageVO;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * esb
 * 版本： V3.0.0
 * 版权： 上海建科(https://www.scipsoft.com)
 * 作者： scip
 * 日期： 2020-12-31
 *
 * @author ly
 */
@Slf4j
@Service
public class EsbXmlServiceImpl extends ServiceImpl<BaseMessagebusRouterMapper, BaseMessagebusRouter> implements EsbXmlService {

    @Value("${esb.xml.loginUriHost}")
    private String loginUriHost;

    @Value("${esb.xml.hawtio}")
    private String hawtio;

    @Value("${esb.xml.hawtioLogin}")
    private String hawtioLogin;

    @Value("${esb.xml.authorization}")
    private String authorization;

    @Value("${esb.xml.mbean}")
    private String mbean;

    /**
     * 均为绝对路径
     */
    @Value("${esb.xml_path}")
    private String esbXmlPath;

    /**
     * 均为绝对路径
     */
    @Value("${esb.source_path}")
    private String esbSourcePath;

    /**
     * 均为绝对路径
     */
    @Value("${esb.log_path}")
    private String esbLogPath;

    @Resource
    private BaseMessagebusMapper baseMessagebusMapper;

    @Resource
    private BaseMessagebusRouterMapper baseMessagebusRouterMapper;

    @Override
    public void publish(String id) {
        if (StrUtil.isEmpty(id)) {
            throw new RuntimeException("参数错误!");
        }
        QueryWrapper<BaseMessagebus> baseMessagebusQueryWrapper = new QueryWrapper();
        baseMessagebusQueryWrapper.lambda().eq(BaseMessagebus::getFId, id);
        BaseMessagebus baseMessagebus = baseMessagebusMapper.selectOne(baseMessagebusQueryWrapper);
        if (baseMessagebus == null) {
            log.info("数据不存在，请检查");
            throw new RuntimeException("数据不存在，请检查!");
        }

        QueryWrapper<BaseMessagebusRouter> query = new QueryWrapper();
        query.lambda().eq(BaseMessagebusRouter::getFBusId, id);
        List<BaseMessagebusRouter> baseMessagebusRouters = baseMessagebusRouterMapper.selectList(query);
        if (CollectionUtil.isEmpty(baseMessagebusRouters)) {
            log.info("暂无数据，不做任何操作！");
            return;
        }

        //目标文件 需要操作的文件
        String xmlPath = esbXmlPath + "/" + baseMessagebus.getFEnCode() + ".xml";
        //先删除旧文件
        FileUtil.del(xmlPath);

        //源文件模板路径
        String xmlSourcePath = esbSourcePath + "/" + "esb_source.xml";

        //复制源模板到新文件下
        FileUtil.copyFile(xmlSourcePath, xmlPath);

        //读取目标文件  准备写入
        File touch = FileUtil.touch(xmlPath);
        StringBuffer stringBuffer = new StringBuffer();

        //读取路由
        stringBuffer.append("\n");
        for (BaseMessagebusRouter baseMessagebusRouter : baseMessagebusRouters) {
            String fXml = baseMessagebusRouter.getFXml();
            String camelContextName = fXml.replace("camelContextName", baseMessagebusRouter.getFEnCode());
            String routeName = camelContextName.replace("routeName", baseMessagebusRouter.getFEnCode());
            stringBuffer.append(routeName).append("\n");
        }
        stringBuffer.append("</blueprint>");
        //写入数据 追加模式
        FileUtil.appendString(stringBuffer.toString(), touch, "UTF-8");
        List<BaseMessagebusRouter> updateTime = new ArrayList<>();
        for (BaseMessagebusRouter baseMessagebusRouter : baseMessagebusRouters) {
            BaseMessagebusRouter modify = new BaseMessagebusRouter();
            modify.setFId(baseMessagebusRouter.getFId());
            modify.setFCreatorTime(new Date());
            modify.setFLastModifyTime(new Date());
            baseMessagebusRouterMapper.updateById(modify);
        }
    }

    @Override
    public String readFile(String fileName) {
        String xmlPath = esbXmlPath + "/" + fileName + ".xml";
        boolean exist = FileUtil.exist(xmlPath);
        if (!exist) {
            throw new RuntimeException("文件不存在，请检查!");
        }
        String fileText = FileUtil.readUtf8String(xmlPath);
        return fileText;
    }

    @Override
    public void publishUpdate(FileVO fileVO) {
        //目标文件 需要操作的文件
        String xmlPath = esbXmlPath + "/" + fileVO.getFileName() + ".xml";
        //先删除旧文件
        FileUtil.del(xmlPath);

        //读取目标文件  准备写入
        File touch = FileUtil.touch(xmlPath);

        //源文件模板路径
        String xmlSourcePath = esbSourcePath + "/" + "esb_source.xml";
        String str = FileUtil.readUtf8String(xmlSourcePath);
        StringBuffer stringBuffer = new StringBuffer();
        // 源文件XML根目录
        stringBuffer.append(str);
        stringBuffer.append("\n");
        stringBuffer.append(fileVO.getText());
        stringBuffer.append("</blueprint>");
        stringBuffer.append("\n");
        //写入数据 覆盖模式
        FileUtil.writeString(stringBuffer.toString(), touch, "UTF-8");
    }

    @Override
    public void upload(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            log.error("文件为空");
            throw new RuntimeException("文件为空");
        }

        String xmlPath = esbXmlPath + "/" + file.getOriginalFilename();
        boolean exist = FileUtil.exist(xmlPath);
        if (exist) {
            throw new RuntimeException("文件已存在，请检查!");
        }

        //目标文件 需要操作的文件
        FileUtil.writeBytes(file.getBytes(), xmlPath);
    }

    @Override
    public void download(String fileName) {
        String xmlPath = esbXmlPath + "/" + fileName + ".xml";
        boolean exist = FileUtil.exist(xmlPath);
        if (!exist) {
            throw new RuntimeException("文件不存在，请检查!");
        }
        byte[] bytes = FileUtil.readBytes(xmlPath);
        FileDownloadUtil.downloadFile(bytes, fileName + ".xml", null);
    }

    @Override
    public String readLog() {
        boolean exist = FileUtil.exist(esbLogPath);
        if (!exist) {
            return null;
        }
        return FileUtil.readUtf8String(esbLogPath);
    }

    @Override
    public void downloadLog() {
        boolean exist = FileUtil.exist(esbLogPath);
        if (!exist) {
            throw new RuntimeException("文件不存在，请检查!");
        }
        byte[] bytes = FileUtil.readBytes(esbLogPath);
        FileDownloadUtil.downloadFile(bytes, "servicemix.log", null);
    }

    @Override
    public HawtioRouteMessageVO message(String fBusId, String routeId, String type) throws Exception {
        JSONArray body = setParams(fBusId, routeId, null, type);
        List<JSONObject> response = responseMessage(body);

        if (CollectionUtil.isEmpty(response)) {
            throw new RuntimeException("数据不存在，请检查!");
        }
        JSONObject jsonObject = response.get(0);
        JSONObject value = jsonObject.getJSONObject("value");
        if (value == null) {
            throw new RuntimeException("数据不存在，请检查!");
        }

        QueryWrapper<BaseMessagebusRouter> query = new QueryWrapper();
        query.lambda().eq(BaseMessagebusRouter::getFId, routeId);
        BaseMessagebusRouter baseMessagebusRouters = baseMessagebusRouterMapper.selectOne(query);

        if (baseMessagebusRouters == null) {
            return null;
        }
        return setInfo(baseMessagebusRouters.getFEnCode(), value);
    }

    /**
     * SET CAMEL 返回信息
     *
     * @param routeCode
     * @param jsonObject
     * @return
     */
    HawtioRouteMessageVO setInfo(String routeCode, JSONObject jsonObject) {
        QueryWrapper<BaseMessagebusRouter> query = new QueryWrapper();
        query.lambda().eq(BaseMessagebusRouter::getFEnCode, routeCode);
        BaseMessagebusRouter baseMessagebusRouters = baseMessagebusRouterMapper.selectOne(query);

        if (baseMessagebusRouters == null) {
            return null;
        }

        HawtioRouteMessageVO hawtioRouteMessageVO = new HawtioRouteMessageVO();
        hawtioRouteMessageVO.setOperationalStatus(jsonObject.getString("State").equalsIgnoreCase("Started") ? "启动" : "停止");
        QueryWrapper<BaseMessagebus> baseMessagebusQueryWrapper = new QueryWrapper();
        baseMessagebusQueryWrapper.lambda().eq(BaseMessagebus::getFId, baseMessagebusRouters.getFBusId());
        BaseMessagebus baseMessagebus = baseMessagebusMapper.selectOne(baseMessagebusQueryWrapper);
        hawtioRouteMessageVO.setServiceName(baseMessagebus.getFName());
        hawtioRouteMessageVO.setFBusId(baseMessagebus.getFId());
        hawtioRouteMessageVO.setRouteName(baseMessagebusRouters.getFName());
        hawtioRouteMessageVO.setRegistrationTime(DateUtil.formatDateTime(baseMessagebus.getFCreatorTime()));
        hawtioRouteMessageVO.setSuccess(jsonObject.getString("ExchangesCompleted"));
        hawtioRouteMessageVO.setFailed(jsonObject.getString("ExchangesFailed"));
        hawtioRouteMessageVO.setNum(jsonObject.getString("ExchangesTotal"));
        hawtioRouteMessageVO.setMeanProcessingTime(jsonObject.getString("MeanProcessingTime"));
        return hawtioRouteMessageVO;
    }

    @Override
    public IPage<HawtioRouteMessageVO> messagePage(HawtioRouteMessageVO hawtioRouteMessageVO) throws Exception {

        QueryWrapper<BaseMessagebus> baseMessagebusQueryWrapper = new QueryWrapper();
        if (StrUtil.isNotEmpty(hawtioRouteMessageVO.getServiceName())) {
            baseMessagebusQueryWrapper.lambda().like(BaseMessagebus::getFName, hawtioRouteMessageVO.getServiceName());
        }
        if (StrUtil.isNotEmpty(hawtioRouteMessageVO.getRegistrationTimeStart())) {
            baseMessagebusQueryWrapper.lambda().between(BaseMessagebus::getFCreatorTime, hawtioRouteMessageVO.getRegistrationTimeStart(), hawtioRouteMessageVO.getRegistrationTimeEnd());
        }
        List<BaseMessagebus> baseMessagebuses = baseMessagebusMapper.selectList(baseMessagebusQueryWrapper);
        List<String> serviceIds = baseMessagebuses.stream().map(BaseMessagebus::getFId).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(serviceIds)) {
            return new Page<>();
        }

        QueryWrapper<BaseMessagebusRouter> query = new QueryWrapper();
        if (StrUtil.isNotEmpty(hawtioRouteMessageVO.getRouteName())) {
            query.lambda().like(BaseMessagebusRouter::getFName, hawtioRouteMessageVO.getRouteName());
        }

        if (CollectionUtil.isNotEmpty(serviceIds)) {
            query.lambda().in(BaseMessagebusRouter::getFBusId, serviceIds);
        }

        Page<BaseMessagebusRouter> page = new Page<>(hawtioRouteMessageVO.getPageNum(), hawtioRouteMessageVO.getPageSize());
        IPage<BaseMessagebusRouter> baseMessagebusRouterPage = baseMessagebusRouterMapper.selectPage(page, query);

        if (baseMessagebusRouterPage.getRecords() == null) {
            return new Page<>();
        }

        JSONArray jsonArray = new JSONArray();
        for (BaseMessagebusRouter record : baseMessagebusRouterPage.getRecords()) {
            JSONObject jsonObject = setJson(record.getFBusId(), record.getFId(), null, "read");
            jsonArray.add(jsonObject);
        }
        List<JSONObject> response = responseMessage(jsonArray);

        if (CollectionUtil.isEmpty(response)) {
            return new Page<>();
        }

        List<HawtioRouteMessageVO> data = new ArrayList<>();
        for (JSONObject jsonObject : response) {
            JSONObject value = jsonObject.getJSONObject("value");
            if (value == null) {
                throw new RuntimeException("数据不存在，请检查!");
            }
            HawtioRouteMessageVO info = setInfo(value.getString("CamelId"), value);
            data.add(info);
        }
        data.removeIf(info -> info == null);
        IPage<HawtioRouteMessageVO> info = new Page<>();
        if (StrUtil.isNotEmpty(hawtioRouteMessageVO.getOperationalStatus())) {
            data = data.stream().filter(v -> v.getOperationalStatus().equalsIgnoreCase(hawtioRouteMessageVO.getOperationalStatus())).collect(Collectors.toList());
        }
        info.setPages(baseMessagebusRouterPage.getPages());
        info.setSize(baseMessagebusRouterPage.getSize());
        info.setCurrent(baseMessagebusRouterPage.getCurrent());
        info.setRecords(data);
        info.setTotal(data.size());
        return info;
    }

    @Override
    public void put(String busId, String routeId, String status, String type) throws Exception {
        JSONArray body = setParams(busId, routeId, status, type);
        System.out.println(body.toJSONString());
        response(body);
    }

    /**
     * 组装查询参数
     *
     * @param fBusId
     * @param routeId
     * @param type
     * @return
     */
    JSONArray setParams(String fBusId, String routeId, String status, String type) {
        JSONObject jsonObject = setJson(fBusId, routeId, status, type);
        JSONArray jsonArray = new JSONArray();
        jsonArray.add(jsonObject);
        return jsonArray;
    }

    /**
     * 组装单个参数
     *
     * @param fBusId
     * @param routeId
     * @param status
     * @param type
     * @return
     */
    JSONObject setJson(String fBusId, String routeId, String status, String type) {
        QueryWrapper<BaseMessagebus> baseMessagebusQueryWrapper = new QueryWrapper();
        baseMessagebusQueryWrapper.lambda().eq(BaseMessagebus::getFId, fBusId);
        BaseMessagebus baseMessagebus = baseMessagebusMapper.selectOne(baseMessagebusQueryWrapper);
        if (baseMessagebus == null) {
            log.info("数据不存在，请检查");
            throw new RuntimeException("数据不存在，请检查!");
        }

        QueryWrapper<BaseMessagebusRouter> query = new QueryWrapper();
        query.lambda().eq(BaseMessagebusRouter::getFId, routeId);
        query.lambda().eq(BaseMessagebusRouter::getFBusId, baseMessagebus.getFId());
        BaseMessagebusRouter baseMessagebusRouters = baseMessagebusRouterMapper.selectOne(query);
        if (baseMessagebusRouters == null) {
            log.info("暂无数据，不做任何操作！");
            throw new RuntimeException("数据不存在，请检查!");
        }

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("type", type);

        String mbeanCopy = mbean;
        mbeanCopy = mbeanCopy.replace("#xmlName", baseMessagebus.getFEnCode());
        mbeanCopy = mbeanCopy.replace("#routName", baseMessagebusRouters.getFEnCode());

        if (StrUtil.isNotEmpty(status)) {
            jsonObject.put("operation", status + "()");
            jsonObject.put("arguments", new JSONArray());
            mbeanCopy = mbeanCopy.replace("#type", "context");
        } else {
            mbeanCopy = mbeanCopy.replace("#type", "routes");
        }
        jsonObject.put("mbean", mbeanCopy);
        return jsonObject;
    }

    /**
     * 返回信息处理
     *
     * @param param
     * @return
     * @throws Exception
     */
    List<JSONObject> responseMessage(JSONArray param) throws Exception {
        Map<String, String> headers = new HashMap<>(16);
        headers.put("Content-Type", "application/json; charset=UTF-8");
        headers.put("Authorization", authorization);
        System.out.println("请求参数：" + param.toJSONString());
        HttpResponse httpResponse = HttpUtils.doPost(loginUriHost, hawtio, headers, new HashMap<>(16), param.toJSONString());
        if (httpResponse.getStatusLine().getStatusCode() == HttpStatus.OK.value()) {
            String responseBody = EntityUtils.toString(httpResponse.getEntity());
            List<JSONObject> jsonObjects = JSONArray.parseArray(responseBody, JSONObject.class);
            return jsonObjects;
        } else {
            throw new RuntimeException("登录失败，停止发布!");
        }
    }

    /**
     * 路由启动/停止 请求
     *
     * @param param
     * @throws Exception
     */
    void response(JSONArray param) throws Exception {
        Map<String, String> headers = new HashMap<>(16);
        headers.put("Content-Type", "application/json; charset=UTF-8");
        headers.put("Authorization", authorization);
        headers.put("Cookie", "JSESSIONID=node01lw3kozydqbfv1ct7lqfy2ezcm4.node0; JSESSIONID=node01lw3kozydqbfv1ct7lqfy2ezcm4.node0");
        HttpResponse httpResponse = HttpUtils.doPost(loginUriHost, hawtio, headers, new HashMap<>(16), param.toJSONString());
        if (httpResponse.getStatusLine().getStatusCode() != HttpStatus.OK.value()) {
            throw new RuntimeException("服务异常，停止操作!");
        }
    }

    /**
     * 登录服务 -- 暂时不用
     *
     * @return
     * @throws Exception
     */
    String login() throws Exception {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("username", "karaf");
        jsonObject.put("password", "karaf");
        Map<String, String> headers = new HashMap<>(16);
        headers.put("Content-Type", "application/json; charset=UTF-8");
        HttpResponse httpResponse = HttpUtils.doPost(loginUriHost, hawtioLogin, headers, new HashMap<>(16), jsonObject.toJSONString());
        if (httpResponse.getStatusLine().getStatusCode() == HttpStatus.OK.value()) {
            String body = EntityUtils.toString(httpResponse.getEntity());
            return body;
        } else {
            throw new RuntimeException("登录失败，停止发布!");
        }
    }


}
