package scip.base.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.gson.JsonObject;
import org.springframework.beans.factory.annotation.Qualifier;
import scip.base.ActionResult;
import scip.base.ActionResultCode;
import scip.base.UserInfo;
import scip.base.entity.DataInterfaceEntity;
import scip.base.entity.InterfaceOauthEntity;
import scip.base.mapper.DataInterfaceMapper;
import scip.base.model.datainterface.*;
import scip.base.service.DataInterfaceLogService;
import scip.base.service.DataInterfaceService;
import scip.base.service.DbLinkService;
import scip.base.service.InterfaceOauthService;
import scip.base.util.JScriptUtil;
import scip.base.util.interfaceUtil.InterfaceUtil;
import scip.constant.DbSensitiveConstant;
import scip.base.vo.PaginationVO;
import scip.config.ConfigValueUtil;
import scip.constant.MsgCode;
import scip.database.model.dto.PrepSqlDTO;
import scip.database.util.DataSourceUtil;
import scip.database.util.GetDbInfo;
import scip.database.util.JdbcUtil;
import scip.exception.DataException;
import scip.permission.OrganizeAdminTratorApi;
import scip.permission.OrganizeApi;
import scip.permission.entity.OrganizeAdministratorEntity;
import scip.permission.model.datainterface.DataInterfaceVarEnum;
import scip.util.*;
import scip.util.message.ParameterUtil;
import scip.util.wxutil.HttpUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.sql.DataSource;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Service
@Slf4j
public class DataInterfaceServiceImpl extends ServiceImpl<DataInterfaceMapper, DataInterfaceEntity> implements DataInterfaceService {
    @Autowired
    private UserProvider userProvider;
    @Autowired
    private DbLinkService dblinkService;
    @Autowired
    private DataSourceUtil dataSourceUtils;
    @Autowired
    private DataInterfaceLogService dataInterfaceLogService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private ConfigValueUtil configValueUtil;
    @Autowired
    private DataSource dataSource;
    @Autowired
    private InterfaceOauthService interfaceOauthService;
    @Resource
    private OrganizeApi organizeApi;

    @Resource
    private OrganizeAdminTratorApi organizeAdminTratorApi;

    @Override
    public List<DataInterfaceEntity> getList(PaginationDataInterface pagination, String dataType) {
        // 定义变量判断是否需要使用修改时间倒序
        boolean flag = false;
        QueryWrapper<DataInterfaceEntity> queryWrapper = new QueryWrapper<>();
        //关键字
        if (!StringUtil.isEmpty(pagination.getKeyword())) {
            flag = true;
            queryWrapper.lambda().and(
                    t -> t.like(DataInterfaceEntity::getFullName, pagination.getKeyword())
                            .or().like(DataInterfaceEntity::getEnCode, pagination.getKeyword())
            );
        }
        //分类
        queryWrapper.lambda().eq(DataInterfaceEntity::getCategoryId, pagination.getCategoryId());
        // 类型
        if (StringUtil.isNotEmpty(dataType)) {
            queryWrapper.lambda().eq(DataInterfaceEntity::getDataType, Integer.valueOf(dataType));
        }
        //排序
        queryWrapper.lambda().orderByAsc(DataInterfaceEntity::getSortCode)
                .orderByDesc(DataInterfaceEntity::getCreatorTime);
        if (flag) {
            queryWrapper.lambda().orderByDesc(DataInterfaceEntity::getLastModifyTime);
        }
        queryWrapper.lambda().select(DataInterfaceEntity::getId, DataInterfaceEntity::getCheckType, DataInterfaceEntity::getCreatorTime, DataInterfaceEntity::getDataType,
                DataInterfaceEntity::getEnCode, DataInterfaceEntity::getEnabledMark, DataInterfaceEntity::getFullName, DataInterfaceEntity::getSortCode,
                DataInterfaceEntity::getRequestMethod, DataInterfaceEntity::getRequestParameters);
        Page<DataInterfaceEntity> page = new Page<>(pagination.getCurrentPage(), pagination.getPageSize());
        IPage<DataInterfaceEntity> iPage = this.page(page, queryWrapper);
        return pagination.setData(iPage.getRecords(), iPage.getTotal());
    }

    @Override
    public List<DataInterfaceEntity> getList() {
        QueryWrapper<DataInterfaceEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(DataInterfaceEntity::getEnabledMark, 1)
                .orderByAsc(DataInterfaceEntity::getSortCode)
                .orderByDesc(DataInterfaceEntity::getCreatorTime);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public DataInterfaceEntity getInfo(String id) {
        QueryWrapper<DataInterfaceEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(DataInterfaceEntity::getId, id);
        DataInterfaceEntity dataInterfaceEntity = this.getOne(queryWrapper);
        if(dataInterfaceEntity == null) {
            QueryWrapper<DataInterfaceEntity> tenantQueryWrapper = new QueryWrapper<>();
            tenantQueryWrapper.lambda()
                    .eq(DataInterfaceEntity::getTemplateId, id);
            dataInterfaceEntity = this.getOne(tenantQueryWrapper);
        }
        return dataInterfaceEntity;
    }

    @Override
    public void create(DataInterfaceEntity entity) {
        if (entity.getId() == null) {
            entity.setId(RandomUtil.uuId());
            entity.setCreatorUser(userProvider.get().getUserId());
            entity.setCreatorTime(DateUtil.getNowDate());
            entity.setLastModifyTime(DateUtil.getNowDate());
        }
        this.save(entity);
    }

    @Override
    public boolean update(DataInterfaceEntity entity, String id) throws DataException {
        entity.setId(id);
        entity.setLastModifyUser(userProvider.get().getUserId());
        entity.setLastModifyTime(DateUtil.getNowDate());
        return this.updateById(entity);
    }

    @Override
    public void delete(DataInterfaceEntity entity) {
        this.removeById(entity.getId());
    }

    @Override
    public boolean isExistByFullName(String fullName, String id) {
        QueryWrapper<DataInterfaceEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(DataInterfaceEntity::getFullName, fullName);
        if (!StringUtil.isEmpty(id)) {
            queryWrapper.lambda().ne(DataInterfaceEntity::getId, id);
        }
        return this.count(queryWrapper) > 0 ? true : false;
    }

    @Override
    public boolean isExistByEnCode(String enCode, String id) {
        QueryWrapper<DataInterfaceEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(DataInterfaceEntity::getEnCode, enCode);
        if (!StringUtil.isEmpty(id)) {
            queryWrapper.lambda().ne(DataInterfaceEntity::getId, id);
        }
        return this.count(queryWrapper) > 0 ? true : false;
    }

    @Override
    public ActionResult infoToId(String id) {
        return infoToId(id, null, null);
    }

    @Override
    public ActionResult infoToIdPageList(String id, DataInterfacePage page) {
        DataInterfaceEntity entity = getInfo(id);
        String dataProcessing = null;
        if (Objects.nonNull(entity) && StringUtil.isNotEmpty(entity.getDataProcessing())) {
            dataProcessing = entity.getDataProcessing();
        }
        List<Map<String, Object>> dataList = new ArrayList<>();
        int total = 0;
        Map<String, String> map = null;
        if (page.getParamList() != null) {
            map = new HashMap<>();
            List<DataInterfaceModel> jsonToList = JsonUtil.getJsonToList(page.getParamList(), DataInterfaceModel.class);
            for (DataInterfaceModel dataInterfaceModel : jsonToList) {
                if ("".equals(dataInterfaceModel.getDefaultValue()) && "int".equals(dataInterfaceModel.getDataType())) {
                    map.put(dataInterfaceModel.getField(), "0");
                } else {
                    map.put(dataInterfaceModel.getField(), dataInterfaceModel.getDefaultValue());
                }
            }
        }
        ActionResult result = infoToId(id, null, map);
//        DataInterfaceActionVo actionVo = (DataInterfaceActionVo) result.getData();
        if(result.getData() != null) {
            if (result.getData() instanceof List) {
                dataList = (List<Map<String, Object>>) result.getData();
                total = dataList.size();
            }
        }
        if (StringUtil.isNotEmpty(page.getKeyword()) && StringUtil.isNotEmpty(page.getRelationField())) {
            dataList = dataList.stream().filter(t -> String.valueOf(t.get(page.getRelationField())).contains(page.getKeyword())).collect(Collectors.toList());
        }
        PaginationVO pagination = new PaginationVO();
        page.setTotal(dataList.size());
        if (StringUtil.isNotEmpty(page.getKeyword()) && StringUtil.isNotEmpty(page.getColumnOptions())) {
            String[] colOptions = page.getColumnOptions().split(",");
            dataList = dataList.stream().filter(t ->{
                        boolean isFit = false;
                        for (String c : colOptions){
                            if (String.valueOf(t.get(c)).contains(page.getKeyword())){
                                isFit = true;
                                break;
                            }
                        }
                        return isFit;
                    }
            ).collect(Collectors.toList());
        }
        dataList = PageUtil.getListPage((int) page.getCurrentPage(), (int) page.getPageSize(), dataList);
        pagination = JsonUtil.getJsonToBean(page, PaginationVO.class);
        return ActionResult.page(dataList, pagination, dataProcessing);
    }

    @Override
    public Map<String, Object> infoToInfo(String id, DataInterfacePage page) {
        Map<String, Object> dataMap = new HashMap<>();
        Map<String, String> map = null;
        if (page.getParamList() != null) {
            map = new HashMap<>();
            List<DataInterfaceModel> jsonToList = JsonUtil.getJsonToList(page.getParamList(), DataInterfaceModel.class);
            for (DataInterfaceModel dataInterfaceModel : jsonToList) {
                if ("".equals(dataInterfaceModel.getDefaultValue()) && "int".equals(dataInterfaceModel.getDataType())) {
                    map.put(dataInterfaceModel.getField(), "0");
                } else {
                    map.put(dataInterfaceModel.getField(), dataInterfaceModel.getDefaultValue());
                }
            }
        }
        ActionResult result = infoToId(id, null, map);
//        DataInterfaceActionVo actionVo = (DataInterfaceActionVo) result.getData();
        List<Map<String, Object>> dataList = new ArrayList<>();
        if (result.getData() instanceof List) {
            dataList = (List<Map<String, Object>>) result.getData();
        }
        if (StringUtil.isNotEmpty(page.getId())) {
            dataMap = dataList.stream().filter(t -> page.getId().equals(String.valueOf(t.get(page.getPropsValue())))).findFirst().orElse(new HashMap<>());
        }
        return dataMap;
    }

    @Override
    public ActionResult infoToId(String id, String tenantId, Map<String, String> map) {
        DataInterfaceEntity entity = this.getInfo(id);
        if (entity == null) {
            entity = new DataInterfaceEntity();
        }
        List<JSONObject> requestParameters = JSONArray.parseArray(entity.getRequestParameters(), JSONObject.class);
       if(StringUtil.isNotEmpty(map)) {
           for (JSONObject parameter : requestParameters) {
               String field = parameter.getString("field");
               if (StringUtil.isEmpty(map.getOrDefault(field, null))
                       && StringUtil.isNotEmpty(parameter.getString("defaultValue"))) {
                   map.put(field, parameter.getString("defaultValue"));
               }
           }
       }
        //判读验证类型
        int checkType = entity.getCheckType() != null ? entity.getCheckType() : 0;
        //鉴权验证
        if (checkType == 1) {
            //获取token
            if(UserProvider.isLogined()){
                return ActionResult.fail(ActionResultCode.SessionOverdue.getMessage());
            }
        }
        //跨域验证
        if (checkType == 2) {
            //跨域参数获取
            String ipAddress = StringUtil.isNotEmpty(entity.getIpAddress()) ? entity.getIpAddress() : "";
            String ipAddr = IpUtil.getIpAddr();
            String[] ips = ipAddress.split(",");
            boolean isCross = false;
            for (String ip : ips) {
                if (ip.equals(ipAddr)) {
                    isCross = true;
                }
            }
            if (!isCross) {
                return ActionResult.fail("跨域验证失败");
            }
        }
        //开始调用的时间
        LocalDateTime dateTime = LocalDateTime.now();
        //调用时间
        int invokWasteTime = 0;
        // 验证参数必填或类型
        String checkRequestParams = checkRequestParams(entity.getRequestParameters(), map);
        if (StringUtil.isNotEmpty(checkRequestParams)) {
            return ActionResult.fail(checkRequestParams);
        }
        Object callJs = null;
        try {
            //参数默认值替换
            List<Map<String, Object>> jsonToListMap = JsonUtil.getJsonToListMap(entity.getRequestParameters());
            if(ObjectUtils.isNotEmpty(jsonToListMap)){
                if(map == null){
                    map = new HashMap<>(16);
                }
                for (Map<String, Object> stringObjectMap : jsonToListMap) {
                    String field = stringObjectMap.getOrDefault("field", StringUtil.EMPTY).toString();
                    Object defaultValue = stringObjectMap.get("defaultValue");
                    if(!map.containsKey(field) && ObjectUtils.isNotEmpty(defaultValue)){
                        map.put(field, defaultValue.toString());
                    }
                }
            }
            //如果是静态数据
            if (entity.getDataType() == 2) {
                try {
                    Map<String, Object> maps = JsonUtil.stringToMap(entity.getQuerySql());
                    //调用时间
                    invokWasteTime = invokTime(dateTime);
                    //添加调用日志
                    dataInterfaceLogService.create(id, invokWasteTime);
                    return ActionResult.success(maps != null ? maps : new ArrayList<>());
                } catch (Exception e) {
                    try {
                        List<Map<String, Object>> list = JsonUtil.getJsonToListMap(entity.getQuerySql());
                        //调用时间
                        invokWasteTime = invokTime(dateTime);
                        //添加调用日志
                        dataInterfaceLogService.create(id, invokWasteTime);
                        return ActionResult.success(list != null ? list : new ArrayList<>());
                    } catch (Exception exception) {
                        Object obj = entity.getQuerySql() != null ? entity.getQuerySql() : null;
                        //调用时间
                        invokWasteTime = invokTime(dateTime);
                        //添加调用日志
                        dataInterfaceLogService.create(id, invokWasteTime);
                        return ActionResult.success(obj != null ? obj : new ArrayList<>());
                    }
                }
            } else if (entity.getDataType() == 3) {
                //HTTP调用或HTTPS调用
                JSONObject jsonObject = callHTTP(entity, map);
                //调用时间
                invokWasteTime = invokTime(dateTime);
                //添加调用日志
                dataInterfaceLogService.create(id, invokWasteTime);
                if (Objects.nonNull(jsonObject) && "1".equals(jsonObject.get("errorCode"))) {
                    return ActionResult.fail("外部接口暂时只支持HTTP和HTTPS方式");
                }
                // 判断返回参数长度和key是否跟内置的一致
                if (jsonObject == null) {
                    return ActionResult.fail("接口请求失败");
                }
                if (isInternal(jsonObject)) {
                    callJs = JScriptUtil.callJs(entity.getDataProcessing(), jsonObject.get("data") == null ? new ArrayList<>() : jsonObject.get("data"));
                } else {
                    callJs = JScriptUtil.callJs(entity.getDataProcessing(), jsonObject == null ? new ArrayList<>() : jsonObject);
                }
            } else if (entity.getDataType() == 1) {
                List<Map<String, Object>> SQLMapList = executeSql(entity, tenantId, map);
                //调用时间
                invokWasteTime = invokTime(dateTime);
                //添加调用日志
                dataInterfaceLogService.create(id, invokWasteTime);
                callJs = JScriptUtil.callJs(entity.getDataProcessing(), SQLMapList == null ? new ArrayList<>() : SQLMapList);
            }
            if (callJs instanceof Exception) {
                return ActionResult.success("接口请求失败", "JS调用失败,错误：" + ((Exception) callJs).getMessage());
            }
            return ActionResult.success(callJs);
        } catch (Exception e) {
            log.error("错误提示:" + e.getMessage());
            // 本地调试时打印出问题
            e.printStackTrace();
            return ActionResult.fail("接口请求失败");
        }
    }

    /**
     * 判断是不是内部接口
     *
     * @param jsonObject
     * @return
     */
    private boolean isInternal(JSONObject jsonObject) {
        if (jsonObject != null) {
            if (jsonObject.size() == 3 && jsonObject.get("code") != null && jsonObject.get("msg") != null && jsonObject.get("data") != null) {
                return true;
            }
        }
        return false;
    }

    /**
     * 检查参数是够必填或类型是否正确
     *
     * @param requestParameters
     * @param map
     */
    private String checkRequestParams(String requestParameters, Map<String, String> map) {
        if (map == null || StringUtil.isEmpty(requestParameters)) {
            return "";
        }
        StringBuilder message = new StringBuilder();
        List<Map<String, Object>> jsonToListMap = JsonUtil.getJsonToListMap(requestParameters);
        jsonToListMap.stream().anyMatch(t -> {
            DataInterfaceModel model = JsonUtil.getJsonToBean(t, DataInterfaceModel.class);
            // 验证是否必填
            if ("1".equals(String.valueOf(model.getRequired()))) {
                String value = map.get(model.getField());
                if (StringUtil.isEmpty(value)) {
                    message.append(model.getField() + "不能为空");
                }
            }
            if (message.length()==0) {
                // 验证类型
                if (model.getDataType() != null) {
                    // 判断是整形
                    if ("int".equals(model.getDataType())) {
                        String value = map.get(model.getField());
                        if (StringUtil.isNotEmpty(value)) {
                            String[] valueSpilt = value.split(",");
                            for (int i = 0; i < valueSpilt.length; i++) {
                                if (StringUtil.isNotEmpty(valueSpilt[i])) {
                                    try {
                                        Integer.parseInt(valueSpilt[i]);
                                    } catch (Exception e) {
                                        message.append(model.getField() + "类型必须为整型");
                                        break;
                                    }
                                }
                            }
                        }
                    } else if ("datetime".equals(model.getDataType())) {
                        String value = map.get(model.getField());
                        if (StringUtil.isNotEmpty(value)) {
                            try {
                                SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                                formatter.parse(value);
                            } catch (Exception e) {
                                message.append(model.getField() + "类型必须为日期时间型");
                            }
                        }
                    } else if ("decimal".equals(model.getDataType())) {
                        String value = map.get(model.getField());
                        if (StringUtil.isNotEmpty(value)) {
                            try {
                                Double.valueOf(value);
                            } catch (Exception e) {
                                message.append(model.getField() + "类型必须为浮点型");
                            }
                        }
                    }
                }
            }
            return message.length()>0;
        });
        return message.toString();
    }


    @Override
    public ActionResult infoToIdNew(String id, String tenantId, DataInterfaceActionModel model) {
        //鉴权验证
        // 获取token
        String authorSignature = ServletUtil.getRequest().getHeader(Constants.AUTHORIZATION);
        String[] authorSignatureArr = authorSignature.split(":");
        if (authorSignatureArr.length != 3) {
            return ActionResult.fail(ActionResultCode.ValidateError.getMessage());
        }
        String appId = authorSignatureArr[0];
        String author = authorSignatureArr[2];
        Map<String, String> map = model.getMap();
        InterfaceOauthEntity infoByAppId = interfaceOauthService.getInfoByAppId(appId);
        //未提供app相关，接口认证失效，接口不在授权列表时无权访问
        if (infoByAppId == null||infoByAppId.getEnabledMark()==0||!infoByAppId.getDataInterfaceIds().contains(id)) {
            return ActionResult.fail(MsgCode.WF122.get());
        }
        if(infoByAppId.getVerifySignature()==1){//验证开启
            try {
                //验证请求有效期1分钟内
                String jkdateStr = ServletUtil.getRequest().getHeader(InterfaceUtil.JKDATE);
                Date jkdate = new Date(Long.parseLong(jkdateStr));
                Date time = DateUtil.dateAddMinutes(jkdate, 1);
                if (DateUtil.getNowDate().after(time)) {
                    return ActionResult.fail("验证请求超时");
                }
                //验证签名有效性
                boolean flag = InterfaceUtil.verifySignature(infoByAppId.getAppSecret(), author);
                if (!flag) {
                    return ActionResult.fail(ActionResultCode.ValidateError.getMessage());
                }
            } catch (Exception e) {
                e.printStackTrace();
                return ActionResult.fail(ActionResultCode.ValidateError.getMessage());
            }
        }else{//验证未开启，直接使用秘钥进行验证
            if(!infoByAppId.getAppSecret().equals(author)){
                return ActionResult.fail("appSecret错误");
            }
        }
        //验证使用期限
        Date usefulLife = infoByAppId.getUsefulLife();
        if (infoByAppId.getUsefulLife()!=null && usefulLife.before(DateUtil.getNowDate())) {//空值无限期
            return ActionResult.fail("appId使用期限已到期");
        }
        //黑白名单验证
        String ipwhiteList = StringUtil.isNotEmpty(infoByAppId.getWhiteList()) ? infoByAppId.getWhiteList() : "";//ip白名单
        String ipwhiteBlackList = StringUtil.isNotEmpty(infoByAppId.getBlackList()) ? infoByAppId.getBlackList() : "";//ip黑名单
        String ipAddr = IpUtil.getIpAddr();
        if (StringUtil.isNotEmpty(ipwhiteList) && !ipwhiteList.contains(ipAddr)) {//不属于白名单
            return ActionResult.fail(MsgCode.LOG010.get());
        }
//        if (StringUtil.isNotEmpty(ipwhiteBlackList) && ipwhiteBlackList.contains(ipAddr)) {//属于黑名单
//            return ActionResult.fail(ActionResultCode.ValidateError.getMessage());
//        }
        //以下调用接口
        return infoToId(id);
    }


    @Override
    public DataInterfaceActionModel checkParams(Map<String, String> map) {
        String jkDate = ServletUtil.getRequest().getHeader(InterfaceUtil.JKDATE);
        String authorSignature = ServletUtil.getRequest().getHeader(Constants.AUTHORIZATION);
        if (StringUtils.isEmpty(jkDate)) {
            throw new RuntimeException("header参数：JkDate未传值");
        }
        if (StringUtils.isEmpty(authorSignature)) {
            throw new RuntimeException("header参数：" + Constants.AUTHORIZATION + "未传值");
        }
        DataInterfaceActionModel entity = new DataInterfaceActionModel();
        //判断是否多租户，取参数tenantId
        if (InterfaceUtil.checkParam(map, "tenantId")) {
            entity.setTenantId(map.get("tenantId"));
        }
        entity.setMap(map);
        return entity;
    }
    @Override
    public Object preview(String id) {
        return infoToId(id);
    }

    /**
     * 执行SQL
     *
     * @param entity
     * @param tenantId
     * @param map
     * @return
     * @throws DataException
     */
    private List<Map<String, Object>> executeSql(DataInterfaceEntity entity, String tenantId, Map<String, String> map) throws Exception {
        DataSourceUtil linkEntity = dblinkService.getInfo(entity.getDbLinkId());
        String sql = entity.getQuerySql();
        UserInfo userInfo = userProvider.get();
        if(linkEntity == null){
            linkEntity = dataSourceUtils;
        }
        // 系统内置参数替换
//        Map<Double, Object> systemParameter = systemParameter(sql, userInfo);
        Map<Double, Object> systemParameter = systemParameterNew(sql, userInfo);
        if(Objects.nonNull(systemParameter)){
             Object sqlObj= systemParameter.getOrDefault(1.0,null);
             if(sqlObj!=null){
                 sql=sqlObj.toString();
                 systemParameter.remove(1.0);
             }
        }
        // 自定义参数替换
        if (StringUtil.isNotEmpty(sql) && Objects.nonNull(map)) {
            for (String key : map.keySet()) {
                // 验证参数key对比
                List<DataInterfaceModel> jsonToList = JsonUtil.getJsonToList(entity.getRequestParameters(), DataInterfaceModel.class);
                DataInterfaceModel dataInterfaceModel = jsonToList.stream().filter(t -> key.equals(t.getField()) && "int".equals(t.getDataType())).findFirst().orElse(null);
                String tmpValue = map.get(key);
                if(tmpValue != null){
                    //参数前方 上个参数后方的语句中是否有 in
                    String sqlarr1 = sql.split("\\{" + key + "\\}")[0];
                    String[] sqlarr2 = sqlarr1.split("\\}");
                    String sql1 = sqlarr2.length>1?sqlarr2[sqlarr2.length-1]:sqlarr2[0];
                    boolean isInSql = sql1.toLowerCase().contains(" in ");
                    List<String> valueList;
                    if(isInSql){
                        valueList = Arrays.asList(tmpValue.split(","));
                    }else{
                        valueList = Arrays.asList(new String[]{tmpValue});
                    }
                    String placeholder = "?";
                    for (int i = 1; i < valueList.size(); i++) {
                        placeholder += ",?";
                    }
                    String finalSql = sql;
                    if (dataInterfaceModel != null) {
                        valueList.forEach(t -> {
                            GetDbInfo.getParamPosition(systemParameter, finalSql, "{" + key + "}", StringUtil.isNotEmpty(tmpValue) ? Integer.valueOf(t) : 0);
                        });
                    } else {
                        valueList.forEach(t -> {
                            GetDbInfo.getParamPosition(systemParameter, finalSql, "{" + key + "}", t);
                        });
                    }
                    sql = sql.replaceAll("\\{\\s?" + key + "\\s?}", placeholder);

                }
            }
        }


        // 处理SQL
        if (StringUtil.isNotEmpty(sql)) {

            sql = sql.replaceAll(DataInterfaceVarEnum.USER.getCondition(), "?");
//            sql = sql.replaceAll(DataInterfaceVarEnum.ORGANDSUB.getCondition(), "?");
            sql = sql.replaceAll(DataInterfaceVarEnum.USERANDSUB.getCondition(), "?");
            sql = sql.replaceAll(DataInterfaceVarEnum.CHARORG.getCondition(), "?");
            sql = sql.replaceAll(DataInterfaceVarEnum.ORG.getCondition(), "?");
            sql = sql.replaceAll(DataInterfaceVarEnum.CHARORGANDSUB.getCondition(), "?");
        }
        log.info("当前执行SQL：" + sql);
        if ("2".equals(entity.getRequestMethod()) || "1".equals(entity.getRequestMethod()) || "4".equals(entity.getRequestMethod())) {
            JdbcUtil.creUpDe(new PrepSqlDTO(sql, new ArrayList<>(systemParameter.values())).withConn(linkEntity, null));
            return null;
        }
        PrepSqlDTO dto =    new PrepSqlDTO(sql, new ArrayList<>(systemParameter.values())).withConn(linkEntity, null);
        log.info("当前执行最终PrepSqlDTO：" + dto.toString());
        return JdbcUtil.queryList(dto).setIsAlias(true).get();
    }

    /**
     * HTTP调用
     *
     * @param entity
     * @return get
     */
    private JSONObject callHTTP(DataInterfaceEntity entity, Map<String, String> map) {
        JSONObject get = new JSONObject();
        // Post请求拼接参数
        JSONObject jsonObject = new JSONObject();
        String path = entity.getPath();
        // 请求方法
        String requestMethod = entity.getRequestMethod();
        //判断是否为http或https
        if ("https".equalsIgnoreCase(path.substring(0, 5)) || "http".equalsIgnoreCase(path.substring(0, 4))) {
            //请求参数解析
            List<Map<String, Object>> jsonToListMap = JsonUtil.getJsonToListMap(entity.getRequestParameters());
            if (jsonToListMap != null) {
                // 使用正则表达式匹配${...}模式
                Pattern pattern = Pattern.compile("\\$\\{(.+?)\\}");
                Matcher matcher = pattern.matcher(path);
                StringBuffer sb = new StringBuffer();

                // 用来存储已经替换过的key
                Map<String, Boolean> usedKeys = new HashMap<>();

                while(matcher.find()){
                    String key=matcher.group(1);
                    String value = String.valueOf(map.get( key));
                    matcher.appendReplacement(sb,value);
                    usedKeys.put(key, true); // 标记为已使用
                }
                matcher.appendTail(sb);
                if (map != null && usedKeys != null) {
                    map.keySet().removeIf(usedKeys::containsKey);
                }
               path=sb.toString();
                // 判断是否为get，get从url上拼接
                if ("6".equals(requestMethod)) {
                    path = !path.contains("?") ? path += "?" : path + "&";
                    if (Objects.nonNull(map)) {

                        for (String field : map.keySet()) {
                            String value = String.valueOf(map.get(field));
                            path = path + field + "=" + value + "&";
                        }
                    } else {
                        path = parameterHandler(path, jsonToListMap);
                    }
                    requestMethod = "GET";
                } else {
                    jsonObject = new JSONObject();
                    // 判断是否使用默认值
                    if (Objects.nonNull(map)) {
                        for (String field : map.keySet()) {
                            String value = String.valueOf(map.get(field));
                            jsonObject.put(field, value);
                        }
                    } else {
                        for (Map<String, Object> maps : jsonToListMap) {
                            if (Objects.nonNull(maps)) {
                                String field = String.valueOf(maps.get("field"));
                                String value = String.valueOf(maps.get("defaultValue"));
                                jsonObject.put(field, value);
                            }
                        }
                    }
                    requestMethod = "POST";
                }
            }
            //获取token
            String token = UserProvider.getToken();
            String jsonObjects = jsonObject.size() > 0 ? jsonObject.toJSONString() : null;
            // 获取请求头参数
            String requestHeaders = entity.getRequestHeaders();
            if (StringUtil.isNotEmpty(requestHeaders)) {
                List<Map<String, Object>> requestHeader = JsonUtil.getJsonToListMap(requestHeaders);
                for (Map<String, Object> maps : requestHeader) {
                    if (Objects.nonNull(maps)) {
                        String field = String.valueOf(maps.get("field"));
                        String value = String.valueOf(maps.get("defaultValue"));
                        jsonObject.put(field, value);
                    }
                }
            }
            log.debug(path);
            get = HttpUtil.httpRequest(path, requestMethod, jsonObjects, token, jsonObject != null ? JsonUtil.getObjectToString(jsonObject) : null);
            return get;
        } else {
            get.put("errorCode", "1");
            return get;
        }
    }

    /**
     * 处理参数
     *
     * @param path
     * @param jsonToListMap
     * @return
     */
    private String parameterHandler(String path, List<Map<String, Object>> jsonToListMap) {
        for (Map<String, Object> map : jsonToListMap) {
            if (map != null) {
                String field = String.valueOf(map.get("field"));
                String defaultValue = String.valueOf(map.get("defaultValue"));
                try {
                    defaultValue = URLEncoder.encode(defaultValue, "UTF-8");
                    path = path + field + "=" + defaultValue + "&";
                } catch (UnsupportedEncodingException e) {
                    log.error(e.getMessage());
                }
            }
        }
        return path;
    }

//    /**
//     * 处理sql参数
//     *
//     * @param sql
//     * @return
//     */
//    private String systemParameter(String sql, UserInfo userInfo) {
//        if (sql.contains("@user") && StringUtil.isNotEmpty(userInfo.getUserId())) {
//            String userId = userInfo.getUserId();
//            sql = sql.replaceAll("@user", "'" + userId + "'");
//        }
//        if (sql.contains("@department") && StringUtil.isNotEmpty(userInfo.getDepartmentId())) {
//            String departmentId = userInfo.getDepartmentId();
//            sql = sql.replaceAll("@department", "'" + departmentId + "'");
//        }
//        if (sql.contains("@organize") && StringUtil.isNotEmpty(userInfo.getOrganizeId())) {
//            String organizeId = userInfo.getOrganizeId();
//            sql = sql.replaceAll("@organize", "'" + organizeId + "'");
//        }
//        if (sql.contains("@postion") && StringUtil.isNotEmpty(userInfo.getPositionIds())) {
//            String positionId = userInfo.getPositionIds() != null ? userInfo.getPositionIds()[0] : null;
//            sql = sql.replaceAll("@postion", "'" + positionId + "'");
//        }
//        return sql;
//    }
    /**
     * 处理sql参数
     *
     * @param sql
     * @return
     */
    private Map<Double, Object> systemParameter(String sql, UserInfo userInfo) {
        Map<Double, Object> paramValue = new TreeMap<>();
        //当前用户
        if (sql.contains(DataInterfaceVarEnum.USER.getCondition()) && StringUtil.isNotEmpty(userInfo.getUserId())) {
            String userId = userInfo.getUserId();
            GetDbInfo.getParamPosition(paramValue, sql, DataInterfaceVarEnum.USER.getCondition(), userId);
        }
        //当前组织及子组织
        if (sql.contains(DataInterfaceVarEnum.ORGANDSUB.getCondition())) {
            String orgId = userInfo.getOrganizeId();
            if (StringUtil.isNotEmpty(userInfo.getDepartmentId())) {
                orgId = userInfo.getDepartmentId();
            }
            List<String> underOrganizations = organizeApi.getUnderOrganizations(orgId);
            underOrganizations.add(orgId);
//            String placeholders = String.join(",", Collections.nCopies(underOrganizations.size(), "?"));

//            String finalSql = sql;
//            underOrganizations.forEach(id->{
//                GetDbInfo.getParamPosition(paramValue, finalSql, DataInterfaceVarEnum.ORGANDSUB.getCondition(), id);
//            });
//           sql = sql.replaceAll(DataInterfaceVarEnum.ORGANDSUB.getCondition(), placeholders);
            String ids = underOrganizations.stream().map(m -> "\'" + m + "\'").collect(Collectors.joining(","));
            GetDbInfo.getParamPosition(paramValue, sql, DataInterfaceVarEnum.ORGANDSUB.getCondition(), ids);
        }
        //当前用户及下属
        if (sql.contains(DataInterfaceVarEnum.USERANDSUB.getCondition()) && StringUtil.isNotEmpty(userInfo.getSubordinateIds())) {
            List<String> subOrganizeIds = new ArrayList<>();
            if (userInfo.getSubordinateIds().size() > 0) {
                subOrganizeIds = userInfo.getSubordinateIds();
            }
            subOrganizeIds.add(userInfo.getUserId());
            String ids = subOrganizeIds.stream().map(id -> "\'" + id + "\'").collect(Collectors.joining(","));
            GetDbInfo.getParamPosition(paramValue, sql, DataInterfaceVarEnum.USERANDSUB.getCondition(), ids);
        }
        //当前分管组织
        if (sql.contains(DataInterfaceVarEnum.CHARORG.getCondition()) && StringUtil.isNotEmpty(userInfo.getUserId())) {
            List<OrganizeAdministratorEntity> organizeAdministratorEntity = organizeAdminTratorApi.getListByUserID(userInfo.getUserId());
            //子
            List<OrganizeAdministratorEntity> organizeAdministratorEntity1 = new ArrayList<>(organizeAdministratorEntity);
            //父
            List<OrganizeAdministratorEntity> organizeAdministratorEntity2 = new ArrayList<>(organizeAdministratorEntity);

            List<String> allIdList = new ArrayList<>();

            //子
            List<String> childList = organizeAdministratorEntity1.stream().filter(orgAdmin -> orgAdmin.getSubLayerSelect() == 1).map(orgAdmin -> orgAdmin.getOrganizeId()).collect(Collectors.toList());
            //父
            List<String> fathetList = organizeAdministratorEntity2.stream().filter(orgAdmin -> orgAdmin.getThisLayerSelect() == 1).map(orgAdmin -> orgAdmin.getOrganizeId()).collect(Collectors.toList());

            for (String org : childList) {
                List<String> underOrganizations = organizeApi.getUnderOrganizations(org);
                if (underOrganizations.size() > 0) {
                    allIdList.addAll(underOrganizations);
                }
            }

            if (fathetList.size() > 0) {
                allIdList.addAll(fathetList);
            }
            String ids = allIdList.stream().map(id -> "\'" + id + "\'").collect(Collectors.joining(","));
            GetDbInfo.getParamPosition(paramValue, sql, DataInterfaceVarEnum.CHARORG.getCondition(), ids);
        }
        //当前组织
        if (sql.contains(DataInterfaceVarEnum.ORG.getCondition())) {
            String orgId = userInfo.getOrganizeId();
            if (StringUtil.isNotEmpty(userInfo.getDepartmentId())) {
                orgId = userInfo.getDepartmentId();
            }
            GetDbInfo.getParamPosition(paramValue, sql, DataInterfaceVarEnum.ORG.getCondition(), orgId);
        }
        //当前分管组织及子组织
        if (sql.contains(DataInterfaceVarEnum.CHARORGANDSUB.getCondition()) && StringUtil.isNotEmpty(userInfo.getUserId())) {
            List<OrganizeAdministratorEntity> organizeAdministratorEntity = organizeAdminTratorApi.getListByUserID(userInfo.getUserId());

            List<OrganizeAdministratorEntity> organizeAdministratorEntity1 = new ArrayList<>(organizeAdministratorEntity);

            List<OrganizeAdministratorEntity> organizeAdministratorEntity2 = new ArrayList<>(organizeAdministratorEntity);

            List<String> allIdList = new ArrayList<>();
            //需要子集
            List<String> childList = new ArrayList<>();

            List<String> thisList = organizeAdministratorEntity1.stream().filter(orgAdmin -> orgAdmin.getThisLayerSelect() == 1)
                    .map(orgAdmin -> orgAdmin.getOrganizeId()).collect(Collectors.toList());

            List<String> subList = organizeAdministratorEntity2.stream().filter(orgAdmin -> orgAdmin.getSubLayerSelect() == 1)
                    .map(orgAdmin -> orgAdmin.getOrganizeId()).collect(Collectors.toList());

            if (thisList.size() > 0) {
                allIdList.addAll(thisList);
                childList.addAll(thisList);
            }
            if (subList.size() > 0) {
                childList.addAll(subList);
            }

            for (String orgID : childList) {
                List<String> underOrganizations = organizeApi.getUnderOrganizations(orgID);
                if (underOrganizations.size() > 0) {
                    allIdList.addAll(underOrganizations);
                }
            }
            List<String> orgAndSub = allIdList.stream().distinct().collect(Collectors.toList());
            String ids = orgAndSub.stream().map(id -> "\'" + id + "\'").collect(Collectors.joining(","));
            GetDbInfo.getParamPosition(paramValue, sql, DataInterfaceVarEnum.CHARORGANDSUB.getCondition(), ids);
        }
        return paramValue;
    }


    /**
     * 处理sql参数
     *
     * @param sql
     * @return
     */
    private Map<Double, Object> systemParameterNew(String sql, UserInfo userInfo) {
        Map<Double, Object> paramValue = new TreeMap<>();

        //当前用户
        if (sql.contains(DataInterfaceVarEnum.USER.getCondition()) && StringUtil.isNotEmpty(userInfo.getUserId())) {
            String userId = userInfo.getUserId();
            GetDbInfo.getParamPosition(paramValue, sql, DataInterfaceVarEnum.USER.getCondition(), userId);
        }
        //当前组织及子组织
        if (sql.contains(DataInterfaceVarEnum.ORGANDSUB.getCondition())) {
            String orgId = userInfo.getOrganizeId();
            if (StringUtil.isNotEmpty(userInfo.getDepartmentId())) {
                orgId = userInfo.getDepartmentId();
            }
            List<String> underOrganizations = organizeApi.getUnderOrganizations(orgId);
            underOrganizations.add(orgId);
//            String placeholders = String.join(",", Collections.nCopies(underOrganizations.size(), "?"));
            String placeholders = String.join(",", Collections.nCopies(underOrganizations.size()>50?50: underOrganizations.size(), "?"));
            final int[] sizeNum = {50};
            underOrganizations.forEach(id->{
                sizeNum[0] = sizeNum[0] -1;
                if(sizeNum[0] >0) {
                    GetDbInfo.getParamPosition(paramValue, sql, DataInterfaceVarEnum.ORGANDSUB.getCondition(), "\'" + id + "\'");
                }
            });
            log.info("组织及下属数量：" + underOrganizations.size());
            paramValue.put(1.0,sql.replaceAll(DataInterfaceVarEnum.ORGANDSUB.getCondition(), placeholders));

//            String ids = underOrganizations.stream().map(m -> "\'" + m + "\'").collect(Collectors.joining(","));
//            GetDbInfo.getParamPosition(paramValue, sql, DataInterfaceVarEnum.ORGANDSUB.getCondition(), ids);
        }
        //当前用户及下属
        if (sql.contains(DataInterfaceVarEnum.USERANDSUB.getCondition()) && StringUtil.isNotEmpty(userInfo.getSubordinateIds())) {
            List<String> subOrganizeIds = new ArrayList<>();
            if (userInfo.getSubordinateIds().size() > 0) {
                subOrganizeIds = userInfo.getSubordinateIds();
            }
            subOrganizeIds.add(userInfo.getUserId());
            String ids = subOrganizeIds.stream().map(id -> "\'" + id + "\'").collect(Collectors.joining(","));
            GetDbInfo.getParamPosition(paramValue, sql, DataInterfaceVarEnum.USERANDSUB.getCondition(), ids);
        }
        //当前分管组织
        if (sql.contains(DataInterfaceVarEnum.CHARORG.getCondition()) && StringUtil.isNotEmpty(userInfo.getUserId())) {
            List<OrganizeAdministratorEntity> organizeAdministratorEntity = organizeAdminTratorApi.getListByUserID(userInfo.getUserId());
            //子
            List<OrganizeAdministratorEntity> organizeAdministratorEntity1 = new ArrayList<>(organizeAdministratorEntity);
            //父
            List<OrganizeAdministratorEntity> organizeAdministratorEntity2 = new ArrayList<>(organizeAdministratorEntity);

            List<String> allIdList = new ArrayList<>();

            //子
            List<String> childList = organizeAdministratorEntity1.stream().filter(orgAdmin -> orgAdmin.getSubLayerSelect() == 1).map(orgAdmin -> orgAdmin.getOrganizeId()).collect(Collectors.toList());
            //父
            List<String> fathetList = organizeAdministratorEntity2.stream().filter(orgAdmin -> orgAdmin.getThisLayerSelect() == 1).map(orgAdmin -> orgAdmin.getOrganizeId()).collect(Collectors.toList());

            for (String org : childList) {
                List<String> underOrganizations = organizeApi.getUnderOrganizations(org);
                if (underOrganizations.size() > 0) {
                    allIdList.addAll(underOrganizations);
                }
            }

            if (fathetList.size() > 0) {
                allIdList.addAll(fathetList);
            }
            String ids = allIdList.stream().map(id -> "\'" + id + "\'").collect(Collectors.joining(","));
            GetDbInfo.getParamPosition(paramValue, sql, DataInterfaceVarEnum.CHARORG.getCondition(), ids);
        }
        //当前组织
        if (sql.contains(DataInterfaceVarEnum.ORG.getCondition())) {
            String orgId = userInfo.getOrganizeId();
            if (StringUtil.isNotEmpty(userInfo.getDepartmentId())) {
                orgId = userInfo.getDepartmentId();
            }
            GetDbInfo.getParamPosition(paramValue, sql, DataInterfaceVarEnum.ORG.getCondition(), orgId);
        }
        //当前分管组织及子组织
        if (sql.contains(DataInterfaceVarEnum.CHARORGANDSUB.getCondition()) && StringUtil.isNotEmpty(userInfo.getUserId())) {
            List<OrganizeAdministratorEntity> organizeAdministratorEntity = organizeAdminTratorApi.getListByUserID(userInfo.getUserId());

            List<OrganizeAdministratorEntity> organizeAdministratorEntity1 = new ArrayList<>(organizeAdministratorEntity);

            List<OrganizeAdministratorEntity> organizeAdministratorEntity2 = new ArrayList<>(organizeAdministratorEntity);

            List<String> allIdList = new ArrayList<>();
            //需要子集
            List<String> childList = new ArrayList<>();

            List<String> thisList = organizeAdministratorEntity1.stream().filter(orgAdmin -> orgAdmin.getThisLayerSelect() == 1)
                    .map(orgAdmin -> orgAdmin.getOrganizeId()).collect(Collectors.toList());

            List<String> subList = organizeAdministratorEntity2.stream().filter(orgAdmin -> orgAdmin.getSubLayerSelect() == 1)
                    .map(orgAdmin -> orgAdmin.getOrganizeId()).collect(Collectors.toList());

            if (thisList.size() > 0) {
                allIdList.addAll(thisList);
                childList.addAll(thisList);
            }
            if (subList.size() > 0) {
                childList.addAll(subList);
            }

            for (String orgID : childList) {
                List<String> underOrganizations = organizeApi.getUnderOrganizations(orgID);
                if (underOrganizations.size() > 0) {
                    allIdList.addAll(underOrganizations);
                }
            }
            List<String> orgAndSub = allIdList.stream().distinct().collect(Collectors.toList());
            String ids = orgAndSub.stream().map(id -> "\'" + id + "\'").collect(Collectors.joining(","));
            GetDbInfo.getParamPosition(paramValue, sql, DataInterfaceVarEnum.CHARORGANDSUB.getCondition(), ids);
        }

        return paramValue;
    }

    /**
     * 判断如果是内部接口的话直接返回
     *
     * @param jsonObject
     * @return
     */
    private ActionResult returnAction(JSONObject jsonObject) {
        if (jsonObject.size() == 3 && jsonObject.get("code") != null && jsonObject.get("msg") != null && jsonObject.get("data") != null) {
            ActionResult result = JsonUtil.getJsonToBean(jsonObject, ActionResult.class);
            // code和msg存在则默认为内部接口
            if (Objects.nonNull(result) && result.getCode() != null && StringUtil.isNotEmpty(result.getMessage())) {
                return result;
            }
        }
        return null;
    }

    /**
     * 计算执行时间
     *
     * @param dateTime
     * @return
     */
    public int invokTime(LocalDateTime dateTime) {
        //调用时间
        int invokWasteTime = Integer.valueOf((int) (System.currentTimeMillis() - dateTime.toInstant(ZoneOffset.of("+8")).toEpochMilli()));
        return invokWasteTime;
    }

}
