package scip.base.controller;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.TenantEntity;
import scip.base.ActionResult;
import scip.base.ActionResultCode;
import scip.base.DataInterFaceApi;
import scip.base.UserInfo;
import scip.base.entity.DataInterfaceEntity;
import scip.base.entity.DictionaryDataEntity;
import scip.base.entity.InterfaceOauthEntity;
import scip.base.model.datainterface.*;
import scip.base.service.DataInterfaceService;
import scip.base.service.DictionaryDataService;
import scip.base.service.DictionaryTypeService;
import scip.base.service.InterfaceOauthService;
import scip.base.util.interfaceUtil.InterfaceUtil;
import scip.constant.DbSensitiveConstant;
import scip.base.vo.DownloadVO;
import scip.base.vo.ListVO;
import scip.base.vo.PageListVO;
import scip.base.vo.PaginationVO;
import scip.config.ConfigValueUtil;
import scip.constant.MsgCode;
import scip.constant.FileTypeConstant;
import scip.emnus.ModuleTypeEnum;
import scip.exception.DataException;
import scip.exception.LoginException;
import scip.file.FileApi;
import scip.model.ExportModel;
import scip.database.util.*;
import scip.service.TenantService;
import scip.util.*;
import scip.util.data.DataSourceContextHolder;
import scip.util.enums.DictionaryDataEnum;
import scip.util.treeutil.SumTree;
import scip.util.treeutil.TreeDotUtils;
import scip.util.wxutil.HttpUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 数据接口
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Api(tags = "数据接口", value = "DataInterface")
@RestController
@RequestMapping(value = "/DataInterface")
public class DataInterfaceController implements DataInterFaceApi {
    @Autowired
    private DataInterfaceService dataInterfaceService;
    @Autowired
    private DictionaryDataService dictionaryDataService;
    @Autowired
    private DictionaryTypeService dictionaryTypeService;
    @Autowired
    private FileApi fileApi;
    @Autowired
    private UserProvider userProvider;
    @Autowired
    private Props props;
    @Autowired
    private ConfigValueUtil configValueUtil;
    @Autowired
    private InterfaceOauthService interfaceOauthService;
    @Autowired
    private TenantService tenantService;

    /**
     * 获取接口列表(分页)
     *
     * @param pagination
     * @return
     */
    @ApiOperation("获取接口列表(分页)")
    @GetMapping
    public ActionResult getList(PaginationDataInterface pagination) {
        List<DataInterfaceEntity> data = dataInterfaceService.getList(pagination, null);
//        List<UserEntity> userList = userService.getUserName(data.stream().map(t -> t.getCategoryId()).collect(Collectors.toList()));
//        for (DataInterfaceEntity entity : data) {
//            UserEntity userAllVO = userList.stream().filter(t -> t.getId().equals(entity.getCreatorUser())).findFirst().orElse(null);
//            entity.setCreatorUser(userAllVO != null ? userAllVO.getRealName() + "/" + userAllVO.getAccount() : "");
//        }
        List<DataInterfaceListVO> list = JsonUtil.getJsonToList(data, DataInterfaceListVO.class);
        // 添加tenantId字段
        for (DataInterfaceListVO vo : list) {
            if (StringUtil.isNotEmpty(userProvider.get().getTenantId())) {
                vo.setTenantId(userProvider.get().getTenantId());
            }
            // 类别转换
            if ("1".equals(vo.getRequestMethod())) {
                vo.setRequestMethod("增加");
            } else if ("2".equals(vo.getRequestMethod())) {
                vo.setRequestMethod("修改");
            } else if ("3".equals(vo.getRequestMethod())) {
                vo.setRequestMethod("查询");
            } else if ("4".equals(vo.getRequestMethod())) {
                vo.setRequestMethod("删除");
            } else if ("5".equals(vo.getRequestMethod())) {
                vo.setRequestMethod("存储");
            } else if ("6".equals(vo.getRequestMethod())) {
                vo.setRequestMethod("GET");
            } else if ("7".equals(vo.getRequestMethod())) {
                vo.setRequestMethod("POST");
            }
        }
        PaginationVO paginationVO = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
        return ActionResult.page(list, paginationVO);
    }

    /**
     * 获取接口列表(工作流选择时调用)
     *
     * @param pagination 分页参数
     * @return ignore
     */
    @ApiOperation("获取接口列表(工作流选择时调用)")
    @GetMapping("/getList")
    public ActionResult<PageListVO<DataInterfaceGetListVO>> getLists(PaginationDataInterfaceModel pagination) {
        List<DataInterfaceEntity> data = dataInterfaceService.getList(pagination, pagination.getDataType());
        // 判断如果有携带类别选择
        String dataType = pagination.getDataType();
        if (StringUtil.isNotEmpty(dataType)) {
            data = data.stream().filter(t -> dataType.equals(String.valueOf(t.getDataType()))).collect(Collectors.toList());
        }
        List<DataInterfaceGetListVO> list = JsonUtil.getJsonToList(data, DataInterfaceGetListVO.class);
        for (DataInterfaceGetListVO vo : list) {
            // 类别转换
            if ("1".equals(vo.getDataType())) {
                vo.setDataType("SQL操作");
            } else if ("2".equals(vo.getDataType())) {
                vo.setDataType("静态数据");
            } else if ("3".equals(vo.getDataType())) {
                vo.setDataType("Api数据");
            }
            // 类别转换
            if ("1".equals(vo.getRequestMethod())) {
                vo.setRequestMethod("增加");
            } else if ("2".equals(vo.getRequestMethod())) {
                vo.setRequestMethod("修改");
            } else if ("3".equals(vo.getRequestMethod())) {
                vo.setRequestMethod("查询");
            } else if ("4".equals(vo.getRequestMethod())) {
                vo.setRequestMethod("删除");
            } else if ("5".equals(vo.getRequestMethod())) {
                vo.setRequestMethod("存储");
            } else if ("6".equals(vo.getRequestMethod())) {
                vo.setRequestMethod("GET");
            } else if ("7".equals(vo.getRequestMethod())) {
                vo.setRequestMethod("POST");
            }
        }
        PaginationVO paginationVO = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
        return ActionResult.page(list, paginationVO);
    }

    /**
     * 获取接口列表下拉框
     *
     * @return
     */
    @ApiOperation("获取接口列表下拉框")
    @GetMapping("/Selector")
    public ActionResult<List<DataInterfaceTreeVO>> getSelector() {
        List<DataInterfaceTreeModel> tree = new ArrayList<>();
        List<DataInterfaceEntity> data = dataInterfaceService.getList();
        List<DictionaryDataEntity> dataEntityList = dictionaryDataService.getList(dictionaryTypeService.getInfoByEnCode(DictionaryDataEnum.SYSTEM_DATAINTERFACE.getDictionaryTypeId()).getId());
        // 获取数据接口外层菜单
        for (DictionaryDataEntity dictionaryDataEntity : dataEntityList) {
            DataInterfaceTreeModel firstModel = JsonUtil.getJsonToBean(dictionaryDataEntity, DataInterfaceTreeModel.class);
            firstModel.setId(dictionaryDataEntity.getId());
            firstModel.setCategoryId("0");
            long num = data.stream().filter(t -> t.getCategoryId().equals(dictionaryDataEntity.getId())).count();
            if (num > 0) {
                tree.add(firstModel);
            }
        }
        for (DataInterfaceEntity entity : data) {
            DataInterfaceTreeModel treeModel = JsonUtil.getJsonToBean(entity, DataInterfaceTreeModel.class);
            treeModel.setCategoryId("1");
            treeModel.setParentId(entity.getCategoryId());
            treeModel.setId(entity.getId());
            DictionaryDataEntity dataEntity = dictionaryDataService.getInfo(entity.getCategoryId());
            if (dataEntity != null) {
                tree.add(treeModel);
            }
        }
        List<SumTree<DataInterfaceTreeModel>> sumTrees = TreeDotUtils.convertListToTreeDot(tree);
        List<DataInterfaceTreeVO> list = JsonUtil.getJsonToList(sumTrees, DataInterfaceTreeVO.class);
        ListVO<DataInterfaceTreeVO> vo = new ListVO<>();
        vo.setList(list);
        return ActionResult.success(list);
    }

    /**
     * 获取接口列表下拉框
     *
     * @return ignore
     */
    @ApiOperation("获取接口列表下拉框")
    @GetMapping("/GetParam/{id}")
    public ActionResult getSelector(@PathVariable("id") String id) {
        DataInterfaceEntity info = dataInterfaceService.getInfo(id);
        if (info!=null) {
            String requestParameters = info.getRequestParameters();
            List<DataInterfaceModel> jsonToList = JsonUtil.getJsonToList(requestParameters, DataInterfaceModel.class);
            return ActionResult.success(jsonToList == null ? new ArrayList<>() : jsonToList);
        }
        return ActionResult.fail("数据不存在");
    }

    /**
     * 获取接口数据
     *
     * @param id
     * @return
     */
    @ApiOperation("获取接口数据")
    @GetMapping("/{id}")
    public ActionResult<DataInterfaceVo> getInfo(@PathVariable("id") String id) throws DataException {
        DataInterfaceEntity entity = dataInterfaceService.getInfo(id);
        DataInterfaceVo vo = JsonUtilEx.getJsonToBeanEx(entity, DataInterfaceVo.class);
        if (vo.getCheckType() == null) {
            vo.setCheckType(0);
        }
        return ActionResult.success(vo);
    }

    /**
     * 添加接口
     *
     * @param dataInterfaceCrForm
     * @return
     */
    @ApiOperation("添加接口")
    @PostMapping
    public ActionResult create(@RequestBody @Valid DataInterfaceCrForm dataInterfaceCrForm) throws DataException {
        DataInterfaceEntity entity = JsonUtil.getJsonToBean(dataInterfaceCrForm, DataInterfaceEntity.class);
        // 判断是否有敏感字
        String containsSensitive = containsSensitive(dataInterfaceCrForm.getQuery());
        if (StringUtil.isNotEmpty(containsSensitive)) {
            return ActionResult.fail("存在敏感字：" + containsSensitive);
        }
        if (StringUtil.isEmpty(entity.getQuerySql())) {
            entity.setQuerySql(" ");
        }
        if (dataInterfaceService.isExistByFullName(entity.getFullName(), entity.getId())) {
            return ActionResult.fail("名称不能重复");
        }
        if (dataInterfaceService.isExistByEnCode(entity.getEnCode(), entity.getId())) {
            return ActionResult.fail("编码不能重复");
        }
        dataInterfaceService.create(entity);
        return ActionResult.success("接口创建成功");
    }

    private  boolean containsKeyword(String sql, String keyword) {
        // 构建正则表达式，匹配独立的单词
        String regex = "\\b" + Pattern.quote(keyword.toUpperCase()) + "\\b";
        return Pattern.compile(regex).matcher(sql.toUpperCase()).find();
    }
    /**
     * 判断是否有敏感字
     *
     * @param sql
     * @return
     */
    private String containsSensitive(String sql) {
        if (StringUtil.isNotEmpty(sql)) {
            String[] split = DbSensitiveConstant.SENSITIVE.split(",");
            for (String str : split) {
                boolean contains =    containsKeyword(sql, str.trim());
//                boolean contains = sql.toUpperCase().contains(str.trim());
                if (contains) {
                    return str.trim();
                }
            }
        }
        return "";
    }

    /**
     * 修改接口
     *
     * @param dataInterfaceUpForm
     * @param id
     * @return
     */
    @ApiOperation("修改接口")
    @PostMapping("/Update/{id}")
    public ActionResult update(@RequestBody @Valid DataInterfaceUpForm dataInterfaceUpForm, @PathVariable("id") String id) throws DataException {
        DataInterfaceEntity entity = JsonUtilEx.getJsonToBeanEx(dataInterfaceUpForm, DataInterfaceEntity.class);
        // 判断是否有敏感字
        String containsSensitive = containsSensitive(dataInterfaceUpForm.getQuery());
        if (StringUtil.isNotEmpty(containsSensitive)) {
            return ActionResult.fail(containsSensitive);
        }
        if (dataInterfaceService.isExistByFullName(entity.getFullName(), id)) {
            return ActionResult.fail("名称不能重复");
        }
        if (dataInterfaceService.isExistByEnCode(entity.getEnCode(), id)) {
            return ActionResult.fail("编码不能重复");
        }
        boolean flag = dataInterfaceService.update(entity, id);
        if (flag == false) {
            return ActionResult.fail("接口修改失败，数据不存在");
        }
        return ActionResult.success("接口修改成功");
    }

    /**
     * 删除接口
     *
     * @param id
     * @return
     */
    @ApiOperation("删除接口")
    @GetMapping("/Delete/{id}")
    public ActionResult delete(@PathVariable String id) {
        DataInterfaceEntity entity = dataInterfaceService.getInfo(id);
        if (entity != null) {
            dataInterfaceService.delete(entity);
            return ActionResult.success("删除成功");
        }
        return ActionResult.fail("删除失败，数据不存在");
    }

    /**
     * 更新接口状态
     *
     * @param id
     * @return
     */
    @ApiOperation("更新接口状态")
    @PostMapping("/{id}/Actions/State")
    public ActionResult update(@PathVariable("id") String id) throws DataException {
        DataInterfaceEntity entity = dataInterfaceService.getInfo(id);
        if (entity != null) {
            if (entity.getEnabledMark() == 0) {
                entity.setEnabledMark(1);
            } else {
                entity.setEnabledMark(0);
            }
            dataInterfaceService.update(entity, id);
            return ActionResult.success("更新接口状态成功");
        }
        return ActionResult.fail("更新接口状态失败，数据不存在");
    }

    /**
     * 获取接口分页数据
     *
     * @param id
     * @return
     */
    @ApiOperation("获取接口分页数据")
    @PostMapping("/{id}/Action/List")
    public ActionResult list(@PathVariable("id") String id, @RequestBody DataInterfacePage page) {
        ActionResult result = dataInterfaceService.infoToIdPageList(id, page);
        return result;
    }

    /**
     * 获取接口详情数据
     *
     * @param id
     * @return
     */
    @ApiOperation("获取接口详情数据")
    @GetMapping("/{id}/Action/Info")
    public ActionResult info(@PathVariable("id") String id, DataInterfacePage page) {
        Map<String, Object> data = dataInterfaceService.infoToInfo(id, page);
        return ActionResult.success(data);
    }

    /**
     * 获取接口详情数据
     *
     * @return
     */
    @ApiOperation("获取接口详情数据")
    @PostMapping("/{id}/Action/InfoByIds")
    public ActionResult infoByIds(@PathVariable("id") String id, @RequestBody DataInterfacePage page) {
        List<Map<String, Object>> list = new ArrayList<>(16);
        List<String> idList = new ArrayList<>();
        if (page.getIds() != null) {
            String ids = page.getIds().toString();
            if (ids.contains("[")){
                idList = (List<String>)page.getIds();
            } else {
                idList.add(ids);
            }
            idList.forEach(t->{
                page.setId(t);
                Map<String, Object> data = dataInterfaceService.infoToInfo(id, page);
                list.add(data);
            });
        }
        return ActionResult.success(list);
    }

    /**
     * 预览
     *
     * @param id
     * @return
     */
    @ApiOperation("预览")
    @GetMapping("/{id}/Preview")
    public ActionResult Actions(@PathVariable("id") String id) {
        String escape = XSSEscape.escape(id);
        Object preview = dataInterfaceService.preview(escape);
        if (preview instanceof JSONObject) {
            JSONObject jsonObject = (JSONObject) preview;
            if (Objects.nonNull(jsonObject) && "1".equals(jsonObject.get("errorCode"))) {
                return ActionResult.fail(String.valueOf(jsonObject.get("errorMsg")));
            }
        }
        return ActionResult.success(preview);
    }

    /**
     * 测试接口
     *
     * @param id
     * @return
     */
    @ApiOperation("测试接口")
    @PostMapping("/{id}/Actions/Preview")
    @NoDataSourceBind
    public ActionResult callPreview(@PathVariable("id") String id, @RequestBody(required = false) Map<String, Object> objectMap) {
        DataInterfaceParamModel model = JsonUtil.getJsonToBean(objectMap, DataInterfaceParamModel.class);
        Map<String, String> map = null;
        String name = null;
        if (model != null) {
            if (configValueUtil.isMultiTenancy()) {
                // 判断是不是从外面直接请求
                if (StringUtil.isNotEmpty(model.getTenantId())) {
                    //切换成租户库
                    name = model.getTenantId();
                    try{
                        TenantEntity tenantEntity = tenantService.getInfo(model.getTenantId());
                        TenantDataSourceUtil.switchTenant(tenantEntity.getEnCode());
                    }catch (Exception e){
                        return ActionResult.fail(ActionResultCode.SessionOverdue.getMessage());
                    }
                } else {
                    UserInfo userInfo = UserProvider.getUser();
                    if (Objects.isNull(userInfo.getUserId())) {
                        return ActionResult.fail(ActionResultCode.SessionOverdue.getMessage());
                    }
                    name = userInfo.getTenantId();
                    DataSourceContextHolder.setDatasource(userInfo.getTenantId(), userInfo.getTenantDbConnectionString(), userInfo.isAssignDataSource());
                }
            }
            if (model.getParamList() != null) {
                map = new HashMap<>(16);
                List<DataInterfaceModel> jsonToList = JsonUtil.getJsonToList(model.getParamList(), DataInterfaceModel.class);
                for (DataInterfaceModel dataInterfaceModel : jsonToList) {
                    map.put(dataInterfaceModel.getField(), dataInterfaceModel.getDefaultValue());
                }
            }
        }
        ActionResult actionResult = dataInterfaceService.infoToId(id, name, map);
        if (actionResult.getCode() == 200) {
            actionResult.setMessage("接口请求成功");
        }
        return actionResult;
    }

//    /**
//     * 访问接口
//     *
//     * @param id       主键
//     * @param tenantId 租户encode
//     * @return
//     */
//    @ApiOperation("访问接口")
//    @GetMapping("/{id}/Actions/Response")
//    @NoDataSourceBind
//    public ActionResult infoToId(@PathVariable("id") String id, String tenantId) {
//        String name = null;
//        if (configValueUtil.isMultiTenancy()) {
//            // 判断是不是从外面直接请求
//            if (StringUtil.isNotEmpty(tenantId)) {
//                //切换成租户库
//                JSONObject object = HttpUtil.httpRequest(props.getPortUrl() + tenantId, "GET", null);
//                if (object == null || StringUtil.isEmpty(object.getString("data"))) {
//                    return ActionResult.fail(ActionResultCode.SessionOverdue.getMessage());
//                }
//                Map<String, Object> resulList = JsonUtil.stringToMap(object.getString("data"));
//                name = resulList.get("java") != null ? String.valueOf(resulList.get("java")) : resulList.get("dbName") != null ? String.valueOf(resulList.get("dbName")) : "true";
//                DataSourceContextHolder.setDatasource(tenantId, name);
//            } else {
//                if (Objects.isNull(userProvider.get())) {
//                    return ActionResult.fail(ActionResultCode.SessionOverdue.getMessage());
//                }
//                DataSourceContextHolder.setDatasource(userProvider.get().getTenantId(), userProvider.get().getTenantDbConnectionString());
//            }
//        }
//        return dataInterfaceService.infoToId(id, name, null);
//    }
    /**
     * 访问接口GET
     *
     * @param id
     * @return
     */
    @ApiOperation("访问接口GET")
    @GetMapping("/{id}/Actions/Response")
    @NoDataSourceBind
    public ActionResult getResponse(@PathVariable("id") String id,@RequestParam(required = false) Map<String,String> map) {
        DataInterfaceActionModel entity;
        try{
            entity= dataInterfaceService.checkParams(map);
            entity.setInvokType("GET");
        }catch (Exception e){
            return ActionResult.fail(e.getMessage());
        }
        String name = null;
        if (configValueUtil.isMultiTenancy()) {
            // 判断是不是从外面直接请求
            if (StringUtil.isNotEmpty(entity.getTenantId())) {
                //切换成租户库
                try{
                    TenantDataSourceUtil.switchTenant(entity.getTenantId());
                }catch (Exception e){
                    return ActionResult.fail(ActionResultCode.SessionOverdue.getMessage());
                }
            } else {
                UserInfo userInfo = UserProvider.getUser();
                if (Objects.isNull(userInfo.getUserId())) {
                    return ActionResult.fail(ActionResultCode.SessionOverdue.getMessage());
                }
                DataSourceContextHolder.setDatasource(userInfo.getTenantId(), userInfo.getTenantDbConnectionString(), userInfo.isAssignDataSource());
            }
        }
        return dataInterfaceService.infoToIdNew(id, name, entity);
    }
    /**
     * 访问接口POST
     *
     * @param id
     * @return
     */
    @ApiOperation("访问接口POST")
    @PostMapping("/{id}/Actions/Response")
    @NoDataSourceBind
    public ActionResult postResponse(@PathVariable("id") String id, @RequestBody(required = false) Map<String,String> map) {
        DataInterfaceActionModel entity;
        try{
            entity= dataInterfaceService.checkParams(map);
            entity.setInvokType("POST");
        }catch (Exception e){
            return ActionResult.fail(e.getMessage());
        }
        String name = null;
        if (configValueUtil.isMultiTenancy()) {
            // 判断是不是从外面直接请求
            if (StringUtil.isNotEmpty(entity.getTenantId())) {
                //切换成租户库
                try{
                    TenantDataSourceUtil.switchTenant(entity.getTenantId());
                }catch (Exception e){
                    return ActionResult.fail(ActionResultCode.SessionOverdue.getMessage());
                }
            } else {
                UserInfo userInfo = UserProvider.getUser();
                if (Objects.isNull(userInfo.getUserId())) {
                    return ActionResult.fail(ActionResultCode.SessionOverdue.getMessage());
                }
                DataSourceContextHolder.setDatasource(userInfo.getTenantId(), userInfo.getTenantDbConnectionString(), userInfo.isAssignDataSource());
            }
        }
        return dataInterfaceService.infoToIdNew(id, name, entity);
    }

    /**
     * 外部接口获取authorization
     *
     * @param appId
     * @return
     */
    @ApiOperation("外部接口获取authorization")
    @PostMapping("/Actions/GetAuth")
    @NoDataSourceBind
    public ActionResult getAuthorization(@RequestParam("appId") String appId,@RequestParam("intefaceId") String intefaceId, @RequestBody(required = false) Map<String,String> map) {
        InterfaceOauthEntity infoByAppId = interfaceOauthService.getInfoByAppId(appId);
        if(infoByAppId==null){
            return ActionResult.fail("appId参数错误");
        }
        Map<String, String> authorization = InterfaceUtil.getAuthorization(intefaceId,appId,infoByAppId.getAppSecret(), map);
        return ActionResult.success(MsgCode.SU005.get(),authorization);
    }

    @Override
    @GetMapping("/getDataInterfaceInfo")
    @NoDataSourceBind
    public DataInterfaceEntity getDataInterfaceInfo(@RequestParam("id") String id, @RequestParam("tenantId") String tenantId) {
        // 判断是否为多租户
        if (configValueUtil.isMultiTenancy()) {
            // 判断是不是从外面直接请求
            if (StringUtil.isNotEmpty(tenantId)) {
                //切换成租户库
                try {
                    TenantDataSourceUtil.switchTenant(tenantId);
                } catch (LoginException e) {
                    throw new RuntimeException("切换租户失败");
                }
            } else {
                UserInfo userInfo = UserProvider.getUser();
                Assert.notNull(userInfo.getUserId(), "缺少租户信息");
                DataSourceContextHolder.setDatasource(userInfo.getTenantId(), userInfo.getTenantDbConnectionString(), userInfo.isAssignDataSource());
            }
        }
        return dataInterfaceService.getInfo(id);
    }

    @Override
    @PostMapping("/{id}")
    public ActionResult getDataInterfaceInfo(@PathVariable("id") String id, @RequestBody Map<String, String> parameterMap) {
        return dataInterfaceService.infoToId(id,null, parameterMap);
    }

    @Override
    @PostMapping("/getDataInterfaceInfo/{id}")
    public ActionResult getDataInterfaceInfo(@PathVariable("id") String id) {
        return dataInterfaceService.infoToId(id,null,null);
    }

    @Override
    @PostMapping("/invokeById")
    public ActionResult invokeById(@RequestParam("id") String id, @RequestParam(value = "tenantId", required = false) String tenantId, @RequestBody Map<String, String> map) {
        return dataInterfaceService.infoToId(id,tenantId, map);
    }

    /**
     * 数据接口导出功能
     *
     * @param id 接口id
     */
    @ApiOperation("导出数据接口数据")
    @GetMapping("/{id}/Action/Export")
    public ActionResult exportFile(@PathVariable("id") String id) {
        DataInterfaceEntity entity = dataInterfaceService.getInfo(id);
        DataInterfaceExport dataInterfaceExport = JsonUtil.getJsonToBean(entity, DataInterfaceExport.class);
        //导出文件
        DownloadVO downloadVO = fileApi.exportFile(new ExportModel(dataInterfaceExport, fileApi.getPath(FileTypeConstant.TEMPORARY), userProvider.get() != null ? userProvider.get().getId() : "", entity.getFullName(), ModuleTypeEnum.SYSTEM_DATAINTEFASE.getTableName()));
        return ActionResult.success(downloadVO);
    }

    /**
     * 数据接口导入功能
     *
     * @param multipartFile
     * @return
     * @throws DataException
     */
    @ApiOperation("数据接口导入功能")
    @PostMapping(value = "/Action/Import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ActionResult importFile(@RequestPart("file") MultipartFile multipartFile) throws DataException {
        //判断是否为.json结尾
        if (FileUtil.existsSuffix(multipartFile, ModuleTypeEnum.SYSTEM_DATAINTEFASE.getTableName())) {
            return ActionResult.fail("导入文件格式错误");
        }
        //读取文件内容
        String fileContent = FileUtil.getFileContent(multipartFile);
        try {
            DataInterfaceEntity entity = JsonUtil.getJsonToBean(fileContent, DataInterfaceEntity.class);
            // 验证数据是否正常
            if (dictionaryDataService.getInfo(entity.getCategoryId()) == null) {
                return ActionResult.fail(MsgCode.IMP004.get());
            }
            if (dataInterfaceService.getInfo(entity.getId()) == null &&
                    !dataInterfaceService.isExistByFullName(entity.getFullName(), entity.getId()) &&
                    !dataInterfaceService.isExistByEnCode(entity.getEnCode(), entity.getId())) {
                dataInterfaceService.create(entity);
                return ActionResult.success("导入成功");
            }
        } catch (Exception e) {
            throw new DataException("导入失败，数据有误");
        }
        return ActionResult.fail("数据已存在");
    }

}
