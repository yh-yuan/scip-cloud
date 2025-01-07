package scip.controller;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import scip.annotation.OrganizeAdminIsTrator;
import scip.base.*;
import scip.base.entity.*;
import scip.base.model.base.SystemBaeModel;
import scip.base.model.button.ButtonModel;
import scip.base.model.column.ColumnModel;
import scip.base.model.dictionarytype.DictionaryTypeCrForm;
import scip.base.model.dictionarytype.DictionaryTypeUpForm;
import scip.base.model.dictionarytype.DictionaryTypeVO;
import scip.base.model.engineForm.EngineFormModel;
import scip.base.model.form.ModuleFormModel;
import scip.base.model.module.ModuleModel;
import scip.base.model.resource.ResourceModel;
import scip.constant.MsgCode;
import scip.entity.TenantEntity;
import scip.exception.DataException;
import scip.intercept.IgnoreTenant;
import scip.permission.TenantAuthorizeApi;
import scip.permission.entity.*;
import scip.permission.mapper.AuthorizeMapper;
import scip.permission.mapper.ProjectMapper;
import scip.permission.model.authorize.*;
import scip.permission.model.columnspurview.ColumnsPurviewUpForm;
import scip.permission.service.*;
import scip.util.*;
import scip.util.treeutil.ListToTreeUtil;
import scip.util.treeutil.SumTree;
import scip.util.treeutil.newtreeutil.TreeDotUtils;

import javax.validation.Valid;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 操作权限
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Api(tags = "租户操作权限", value = "TenantAuthorize")
@RestController
@IgnoreTenant
@RequestMapping("/TenantAuthority")
public class TenantAuthorizeController implements TenantAuthorizeApi {

    @Autowired
    private TenantModuleApi moduleApi;
    @Autowired
    private ModuleButtonApi buttonApi;
    @Autowired
    private ModuleColumnApi columnApi;
    @Autowired
    private ModuleFormApi formApi;
    @Autowired
    private ModuleDataAuthorizeSchemeApi schemeApi;
    @Autowired
    private TenantAuthorizeService authorizeService;
    @Autowired
    private DictionaryDataApi dictionaryDataApi;
    @Autowired
    private RoleService roleService;
    @Autowired
    private OrganizeService organizeService;
    @Autowired
    private PositionService positionService;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRelationService userRelationService;
    @Autowired
    private OrganizeRelationService organizeRelationService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private CacheKeyUtil cacheKeyUtil;
    @Autowired
    private UserProvider userProvider;
    @Autowired
    private ColumnsPurviewService columnsPurviewService;
    @Autowired
    private AuthorizeMapper authorizeMapper;

    @Autowired
    private ProjectMapper projectMapper;

    @Autowired
    private DictionaryTypeApi dictionaryTypeApi;


    /**
     * 权限数据
     *
     * @param objectId 对象主键
     * @return
     */
    @ApiOperation("获取岗位/角色/用户权限树形结构")
    @PostMapping("/Data/{objectId}/Values")
    public ActionResult<AuthorizeDataReturnVO> getValuesData(@PathVariable("objectId") String objectId, @RequestBody DataValuesQuery dataValuesQuery) {
        AuthorizeVO authorizeModel = authorizeService.getAuthorize(false,dataValuesQuery.getTenantId());
        List<AuthorizeEntity> list = authorizeService.list(new QueryWrapper<AuthorizeEntity>().lambda().eq(AuthorizeEntity::getTenantId, dataValuesQuery.getTenantId()));
        if (!StringUtil.isEmpty(dataValuesQuery.getType())) {
            List<String> systemId = new ArrayList<>();
            if (!StringUtil.isEmpty(dataValuesQuery.getModuleIds())) {
                systemId = Arrays.asList(dataValuesQuery.getModuleIds().split(","));
            }
            switch (dataValuesQuery.getType()) {
                case "system":
                    AuthorizeDataReturnVO authorizeDataReturnVO = this.system(list, authorizeModel, dataValuesQuery.getTenantId());
                    return ActionResult.success(authorizeDataReturnVO);

                case "module":
//                    List<ModuleEntity> moduleList = moduleApi.getList().stream().filter(
//                            m -> "1".equals(String.valueOf(m.getEnabledMark()))  && StringUtil.isEmpty(m.getTenantId())
//                    ).collect(Collectors.toList());
                    AuthorizeDataReturnVO dataReturnVO = this.module1(null, null, authorizeModel, systemId, dataValuesQuery.getTenantId());
                    return ActionResult.success(dataReturnVO);

                case "button":
//                    List<ModuleButtonEntity> moduleButtonList = buttonApi.getList().stream().filter(
//                            m -> "1".equals(String.valueOf(m.getEnabledMark()) ) && StringUtil.isEmpty( m.getTenantId())
//                    ).collect(Collectors.toList());
                    AuthorizeDataReturnVO dataReturnVo1 = this.moduleButton(null, null, authorizeModel, systemId, dataValuesQuery.getTenantId());
                    return ActionResult.success(dataReturnVo1);

                case "column":
//                    List<ModuleColumnEntity> moduleColumnList = columnApi.getList().stream().filter(
//                            m -> "1".equals(String.valueOf(m.getEnabledMark())) && StringUtil.isEmpty(m.getTenantId())
//                    ).collect(Collectors.toList());
                    AuthorizeDataReturnVO dataReturnVo2 = this.moduleColumn(null, null, authorizeModel, systemId, dataValuesQuery.getTenantId());
                    return ActionResult.success(dataReturnVo2);

                case "resource":
//                    List<ModuleDataAuthorizeSchemeEntity> moduleDataSchemeList = schemeApi.getList().stream().filter(
//                            m -> "1".equals(String.valueOf(m.getEnabledMark())) && StringUtil.isEmpty(m.getTenantId())
//                    ).collect(Collectors.toList());
                    AuthorizeDataReturnVO dataReturnVo3 = this.resourceData(null, null, authorizeModel, systemId, dataValuesQuery.getTenantId());
                    return ActionResult.success(dataReturnVo3);

                case "form":
//                    List<ModuleFormEntity> moduleFormList = formApi.getList().stream().filter(
//                            m -> "1".equals(String.valueOf(m.getEnabledMark())) && StringUtil.isEmpty( m.getTenantId())
//                    ).collect(Collectors.toList());
                    AuthorizeDataReturnVO dataReturnVo4 = this.moduleForm(null, null, authorizeModel, systemId, dataValuesQuery.getTenantId());
                    return ActionResult.success(dataReturnVo4);

                case "engineForm":
                    AuthorizeDataReturnVO dataReturnForm = this.moduleEngineForm(authorizeModel, systemId, dataValuesQuery.getTenantId());
                    return ActionResult.success(dataReturnForm);

                case "project":
                    List<ProjectEntity> projectEntities = projectMapper.query(true);
                    AuthorizeDataReturnVO dataReturnVo5 = new AuthorizeDataReturnVO();
                    List<AuthorizeDataReturnModel> projectList = new ArrayList<>();
                    for(ProjectEntity projectEntity : projectEntities) {
                        AuthorizeDataReturnModel authorizeDataReturnModel = new AuthorizeDataReturnModel();
                        authorizeDataReturnModel.setId(projectEntity.getProjectCode());
                        authorizeDataReturnModel.setFullName(projectEntity.getProjectName());
                        authorizeDataReturnModel.setIcon("");
                        authorizeDataReturnModel.setSortCode(0L);
                        authorizeDataReturnModel.setChildren(new ArrayList<>());
                        projectList.add(authorizeDataReturnModel);
                    }
                    dataReturnVo5.setList(projectList);
                    dataReturnVo5.setIds(new ArrayList<>());
                    dataReturnVo5.setAll(new ArrayList<>());
                    return ActionResult.success(dataReturnVo5);
                case "dictionary":
                    List<DictionaryTypeVO> dictionaryTypeVOS = authorizeModel.getDictionaryList();
                    List<DictionaryTypeEntity> data = JsonUtil.getJsonToList(dictionaryTypeVOS, DictionaryTypeEntity.class);
                    return authorizeService.treeView(data, dataValuesQuery.getTenantId());
                default:
            }
        }
        return ActionResult.fail("类型不能为空");
    }


    /**
     * 对象数据
     *
     * @return
     */
    @ApiOperation("获取功能权限数据")
    @GetMapping("/Model/{itemId}/{objectType}")
    public ActionResult getObjectAuth(@PathVariable("itemId") String itemId, @PathVariable("objectType") String objectType) {
        List<AuthorizeEntity> authorizeList = authorizeService.getListByObjectAndItem(itemId, objectType);
        List<String> ids = authorizeList.stream().map(u -> u.getObjectId()).collect(Collectors.toList());
        AuthorizeItemObjIdsVO vo = new AuthorizeItemObjIdsVO();
        vo.setIds(ids);
        return ActionResult.success(vo);
    }

    /**
     * 设置/更新功能权限
     *
     * @param itemId 对象主键
     * @return
     */
    @ApiOperation("设置/更新功能权限")
    @PostMapping("/Model/{itemId}")
    public ActionResult save(@PathVariable("itemId") String itemId, @RequestBody SaveAuthForm saveAuthForm) {
        authorizeService.saveAuth(itemId, saveAuthForm);
        return ActionResult.success(MsgCode.SU005.get());
    }


    /**
     * 保存
     *
     * @param objectId 对象主键
     * @return
     */
    @OrganizeAdminIsTrator
    @ApiOperation("保存权限")
    @PostMapping("/Data/{objectId}")
    public ActionResult save(@PathVariable("objectId") String objectId, @RequestBody AuthorizeDataUpForm authorizeDataUpForm) throws Exception {
        authorizeService.save(objectId, authorizeDataUpForm);
        return ActionResult.success(MsgCode.SU005.get());
    }

    /**
     * 保存批量
     *
     * @return
     */
    @OrganizeAdminIsTrator
    @ApiOperation("批量保存权限")
    @PostMapping("/Data/Batch")
    public ActionResult saveBatch(@RequestBody SaveBatchForm saveBatchForm) throws Exception {
        // TODO 全局角色权限
        authorizeService.saveBatch(saveBatchForm, true);
        return ActionResult.success(MsgCode.SU005.get());
    }

    /**
     * 获取模块列表展示字段
     *
     * @param moduleId 菜单Id
     * @return
     */
    @ApiOperation("获取模块列表展示字段")
    @GetMapping("/GetColumnsByModuleId/{moduleId}")
    public ActionResult getColumnsByModuleId(@PathVariable("moduleId") String moduleId) {
        ColumnsPurviewEntity entity = columnsPurviewService.getInfo(moduleId);
        List<Map<String, Object>> jsonToListMap = null;
        if (entity != null) {
            jsonToListMap = JsonUtil.getJsonToListMap(entity.getFieldList());
        }
        return ActionResult.success(jsonToListMap != null ? jsonToListMap : new ArrayList<>(16));
    }

    /**
     * 配置模块列表展示字段
     *
     * @param columnsPurviewUpForm 修改模型
     * @return
     */
    @ApiOperation("配置模块列表展示字段")
    @PostMapping("/SetColumnsByModuleId")
    public ActionResult setColumnsByModuleId(@RequestBody ColumnsPurviewUpForm columnsPurviewUpForm) {
        ColumnsPurviewEntity entity = JsonUtil.getJsonToBean(columnsPurviewUpForm, ColumnsPurviewEntity.class);
        columnsPurviewService.update(columnsPurviewUpForm.getModuleId(), entity);
        return ActionResult.success(MsgCode.SU005.get());
    }

    /**
     * 功能权限
     *
     * @param authorizeList 已有权限
     * @return
     */
    private AuthorizeDataReturnVO system(List<AuthorizeEntity> authorizeList, AuthorizeVO authorizeModel, String tenantId) {
        AuthorizeDataReturnVO vo = new AuthorizeDataReturnVO();
        List<SystemBaeModel> systemList = authorizeModel.getSystemList();
        //系统库
        List<SystemBaeModel> systemMainList = Optional.ofNullable(systemList).orElse(new ArrayList<>()).stream()
                .filter(a->ObjectUtils.isEmpty(a.getTenantId())
                        && (ObjectUtils.isEmpty(a.getEnabledMark()) || "1".equals(a.getEnabledMark()+""))
                        && ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
        //已选中的系统
        List<SystemBaeModel> systemCheckedList = Optional.ofNullable(systemList).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):tenantId.equals(a.getTenantId()))
                        && (ObjectUtils.isEmpty(a.getDeleteMark()) || "0".equals(a.getDeleteMark()+""))
                        && (ObjectUtils.isEmpty(a.getEnabledMark()) || "1".equals(a.getEnabledMark()+""))
                        && !ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
        Map<String,SystemBaeModel> moduleModelMap = systemCheckedList.stream()
                .collect(Collectors.toMap(SystemBaeModel::getTemplateId,SystemBaeModel->SystemBaeModel));
        List<String> parentIds = new ArrayList<>();
        systemMainList.forEach(t -> {
            SystemBaeModel systemBaeModel = moduleModelMap.get(t.getId());
            t.setNewFullName(systemBaeModel!=null?systemBaeModel.getFullName():null);
            t.setFullName(t.getFullName());
            t.setDeleteMark(systemBaeModel!=null?systemBaeModel.getDeleteMark():null);
            if (systemBaeModel!=null){
                parentIds.add(t.getId());
            }
        });

        // 哪些是系统的
//        List<AuthorizeEntity> collect = authorizeList.stream().filter(t -> AuthorizeConst.SYSTEM.equals(t.getItemType())).collect(Collectors.toList());
        vo.setAll(systemMainList.stream().map(SystemBaeModel::getId).collect(Collectors.toList()));
        vo.setIds(parentIds);
        List<AuthorizeDataReturnModel> jsonToList = JsonUtil.getJsonToList(systemMainList, AuthorizeDataReturnModel.class);
        vo.setList(jsonToList);
        return vo;
    }

    /**
     * 功能权限
     *
     * @param moduleListAll  所有功能
     * @param authorizeList  已有权限
     * @param authorizeModel 权限集合
     * @param systemId       系统id
     * @return
     */
    private AuthorizeDataReturnVO module1(List<ModuleEntity> moduleListAll, List<AuthorizeEntity> authorizeList,
                                          AuthorizeVO authorizeModel, List<String> systemId, String tenantId) {
        AuthorizeDataReturnVO vo = new AuthorizeDataReturnVO();
        List<ModuleModel> moduleList = authorizeModel.getModuleList();
        //系统菜单库
        List<ModuleModel> moduleModelMainList = Optional.ofNullable(moduleList).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):
                        (tenantId.equals(a.getTenantId()) || ObjectUtils.isEmpty(a.getTenantId())))
                        && (ObjectUtils.isEmpty(a.getDeleteMark()) || "0".equals(a.getDeleteMark()+""))
                        && ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
        //已选中的系统菜单
        List<ModuleModel> moduleModelCheckedList = Optional.ofNullable(moduleList).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):tenantId.equals(a.getTenantId()))
                        && (ObjectUtils.isEmpty(a.getDeleteMark()) || "0".equals(a.getDeleteMark()+""))
                        && !ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
        Map<String,ModuleModel> moduleModelMap = moduleModelCheckedList.stream()
                .collect(Collectors.toMap(ModuleModel::getTemplateId,ModuleModel->ModuleModel));

        List<String> parentIds = new ArrayList<>();
        // 给顶级菜单设置父级节点
        moduleModelMainList.forEach(t -> {
            if ("-1".equals(t.getParentId())) {
                t.setParentId(t.getSystemId());
            }
            ModuleModel moduleModel = moduleModelMap.get(t.getId());
            t.setItemId(moduleModel!=null?moduleModel.getId():null);
            t.setNewFullName(moduleModel!=null?moduleModel.getFullName():null);
            t.setFullName(t.getFullName());
            t.setDeleteMark(moduleModel!=null?moduleModel.getDeleteMark():null);

            if (moduleModel!=null && moduleModel.getDeleteMark()==0){
                parentIds.add(t.getId());
            }
        });

        // 得到系统信息放到菜单列表树
        List<SystemBaeModel> systemList = authorizeModel.getSystemList();
        systemList = Optional.ofNullable(systemList).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(a.getTenantId()))).collect(Collectors.toList());

        List<SystemBaeModel> collect = systemList.stream().filter(t -> systemId.contains(t.getId())).collect(Collectors.toList());
        List<ModuleModel> jsonToList = JsonUtil.getJsonToList(collect, ModuleModel.class);
        jsonToList.forEach(t -> t.setParentId("-1"));
        // 得到所有的东西
        List<String> collect3 = collect.stream().map(SystemBaeModel::getId).collect(Collectors.toList());
        moduleModelMainList = moduleModelMainList.stream().filter(t -> collect3.contains(t.getSystemId())).collect(Collectors.toList());
        moduleModelMainList.addAll(jsonToList);
        // 得到不同系统的appId数组
        int i = 1;
        List<String> appIds = new ArrayList<>(16);
        for (SystemBaeModel systemBaeModel : collect) {
            int finalI = i;
            moduleModelMainList.forEach(t -> {
                if ("App".equals(t.getCategory()) && systemBaeModel.getId().equals(t.getSystemId()) && "1".equals(String.valueOf(t.getType()))) {
                    t.setParentId("" + finalI);
                }
            });
            ModuleModel appData = new ModuleModel();
            appIds.add("" + i);
            appData.setId("" + i);
            appData.setFullName("App菜单");
            appData.setIcon("jky-custom jky-custom-cellphone");
            appData.setParentId(systemBaeModel.getId());
            moduleModelMainList.add(appData);
            i++;
        }
        List<String> moduleModeId = moduleModelMainList.stream().map(t -> t.getId()).collect(Collectors.toList());
        // 所有有权限的菜单
//        List<AuthorizeEntity> collect1 = authorizeList.stream().filter(t -> "module".equals(t.getItemType())).collect(Collectors.toList());
//        List<String> collect2 = collect1.stream().map(AuthorizeEntity::getItemId).collect(Collectors.toList());

        // 再次验证菜单id是否为当前系统下的
        List<String> list = new ArrayList<>();
//        collect2.forEach(t -> {
//            ModuleEntity info = moduleApi.getModuleByList(t);
//            if (info != null) {
//                if (collect3.contains(info.getSystemId())) {
//                    list.add(t);
//                }
//            }
//        });

        // 系统id也返回
        list.addAll(collect3);
        moduleModeId.addAll(list);
        List<AuthorizeDataModel> treeList = JsonUtil.getJsonToList(moduleModelMainList, AuthorizeDataModel.class);
        List<SumTree<AuthorizeDataModel>> trees = TreeDotUtils.convertListToTreeDot(treeList, "-1");
        List<AuthorizeDataReturnModel> data = JsonUtil.getJsonToList(trees, AuthorizeDataReturnModel.class);
        vo.setAll(moduleModeId.stream().distinct().collect(Collectors.toList()));
        list.addAll(appIds);
        if(CollectionUtil.isNotEmpty(parentIds)){
            list.addAll(parentIds);
        }
        vo.setIds(list.stream().distinct().collect(Collectors.toList()));
        vo.setList(data);
        return vo;
    }

    /**
     * 按钮权限
     *
     * @param moduleButton   按钮
     * @param authorizeList  已有权限
     * @param authorizeModel 权限集合
     * @param systemId       上一步选中ids
     * @return
     */
    AuthorizeDataReturnVO moduleButton(List<ModuleButtonEntity> moduleButton, List<AuthorizeEntity> authorizeList,
                                       AuthorizeVO authorizeModel, List<String> systemId, String tenantId) {

        List<ModuleEntity> moduleList1 = moduleApi.getList().stream()
                .filter(a->(ObjectUtils.isEmpty(a.getTemplateId()))).collect(Collectors.toList());

        //已选的系统菜单
        List<ModuleEntity> moduleSelectList = new ArrayList<>();
        if (!StringUtil.isEmpty(systemId)) {
            List<String> moduleId1 = systemId;
            moduleSelectList = moduleList1.stream().filter(t -> moduleId1.contains(t.getId())).collect(Collectors.toList());
        }

        List<AuthorizeModel> treeList = new ArrayList<>();
        List<String> ids = new ArrayList<>();
        List<ButtonModel> buttonList = authorizeModel.getButtonList();
        //按钮库
        List<ButtonModel> mainList = Optional.ofNullable(buttonList).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):
                        (tenantId.equals(a.getTenantId()) || ObjectUtils.isEmpty(a.getTenantId())))
                        && (ObjectUtils.isEmpty(a.getDeleteMark()) || "0".equals(a.getDeleteMark()+""))
                        && ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
        //已选中的按钮
        List<ButtonModel> checkedList = Optional.ofNullable(buttonList).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):tenantId.equals(a.getTenantId()))
                        && (ObjectUtils.isEmpty(a.getDeleteMark()) || "0".equals(a.getDeleteMark()+""))
                        && !ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());

        Map<String,ButtonModel> modelMap = checkedList.stream()
                .collect(Collectors.toMap(ButtonModel::getTemplateId,ButtonModel->ButtonModel));

        List<String> moduleModeId = moduleSelectList.stream().map(t -> t.getId()).collect(Collectors.toList());
        List<String> buttonModeId = mainList.stream().map(t -> t.getModuleId()).collect(Collectors.toList());
        moduleModeId.addAll(buttonModeId);
//        List<String> ids = authorizeList.stream().filter(t -> "button".equals(t.getItemType())).map(t -> t.getItemId()).collect(Collectors.toList());
        //获取按钮的菜单id
        for (ModuleEntity moduleEntity : moduleSelectList) {
            for (ButtonModel buttonModel : mainList) {
                if (buttonModel.getModuleId().equals(moduleEntity.getId())) {
                    AuthorizeModel treeModel = new AuthorizeModel();
                    treeModel.setId(buttonModel.getId());
                    treeModel.setFullName(buttonModel.getFullName());
                    treeModel.setIcon(buttonModel.getIcon());
                    ButtonModel btnModel = modelMap.get(buttonModel.getId());
                    treeModel.setNewFullName((btnModel!=null?btnModel.getFullName():null));
                    treeModel.setDeleteMark(btnModel!=null?btnModel.getDeleteMark():null);

                    if (btnModel!=null){
                        ids.add(treeModel.getId());
                    }
                    if ("-1".equals(buttonModel.getParentId())) {
                        treeModel.setParentId(moduleEntity.getId());
                    } else {
                        boolean contains = mainList.contains(buttonModel.getParentId());
                        if (!contains) {
                            continue;
                        }
                        treeModel.setParentId(buttonModel.getParentId());
                    }
                    treeList.add(treeModel);
                }
            }
        }
        List<ModuleEntity> list = moduleSelectList.stream().filter(t -> buttonModeId.contains(t.getId())).collect(Collectors.toList());
        List<AuthorizeModel> moduleListAll = JsonUtil.getJsonToList(ListToTreeUtil.treeWhere(list, moduleSelectList), AuthorizeModel.class);
        treeList.addAll(moduleListAll);
        treeList = treeList.stream().sorted(Comparator.comparing(AuthorizeModel::getSortCode)).collect(Collectors.toList());
        List<SumTree<AuthorizeModel>> trees = TreeDotUtils.convertListToTreeDot(treeList);
        List<AuthorizeDataReturnModel> data = JsonUtil.getJsonToList(trees, AuthorizeDataReturnModel.class);
        List<AuthorizeDataReturnModel> dataList = new LinkedList<>();
        List<AuthorizeDataReturnModel> appChildList = new LinkedList<>();
        //appid
        List<String> appId = moduleSelectList.stream().filter(t -> "App".equals(t.getCategory())).map(t -> t.getId()).collect(Collectors.toList());
        for (AuthorizeDataReturnModel model : data) {
            if (appId.contains(model.getId())) {
                appChildList.add(model);
            } else {
                dataList.add(model);
            }
        }
        if (appChildList.size() > 0) {
            AuthorizeDataReturnModel appData = new AuthorizeDataReturnModel();
            appData.setId("1");
            appData.setFullName("App菜单");
            appData.setIcon("jky-custom jky-custom-cellphone");
            appData.setChildren(appChildList);
            dataList.add(appData);
        }
        AuthorizeDataReturnVO vo = new AuthorizeDataReturnVO();
        vo.setAll(moduleModeId);
        vo.setIds(ids);
        vo.setList(dataList);
        return vo;
    }

    /**
     * 列表权限
     *
     * @param moduleColumnList 列表
     * @param authorizeList    已有权限
     * @param authorizeModel   权限集合
     * @param systemId       上一步选中ids
     * @return
     */
    AuthorizeDataReturnVO moduleColumn(List<ModuleColumnEntity> moduleColumnList, List<AuthorizeEntity> authorizeList,
                                       AuthorizeVO authorizeModel, List<String> systemId, String tenantId) {

        List<ModuleEntity> moduleList1 = moduleApi.getList().stream()
                .filter(a->(ObjectUtils.isEmpty(a.getTemplateId()))).collect(Collectors.toList());

        //已选的系统菜单
        List<ModuleEntity> moduleSelectList = new ArrayList<>();
        if (!StringUtil.isEmpty(systemId)) {
            List<String> moduleId1 = systemId;
            moduleSelectList = moduleList1.stream().filter(t -> moduleId1.contains(t.getId())).collect(Collectors.toList());
        }

        List<AuthorizeModel> treeList = new ArrayList<>();
        List<String> ids = new ArrayList<>();
        List<ColumnModel> columnList = authorizeModel.getColumnList();
        //列表库
        List<ColumnModel> mainList = Optional.ofNullable(columnList).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):
                        (tenantId.equals(a.getTenantId()) || ObjectUtils.isEmpty(a.getTenantId())))
                        && (ObjectUtils.isEmpty(a.getDeleteMark()) || "0".equals(a.getDeleteMark()+""))
                        && ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
        //已选中的列表
        List<ColumnModel> checkedList = Optional.ofNullable(columnList).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):tenantId.equals(a.getTenantId()))
                        && (ObjectUtils.isEmpty(a.getDeleteMark()) || "0".equals(a.getDeleteMark()+""))
                        && !ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());

        Map<String,ColumnModel> modelMap = checkedList.stream()
                .collect(Collectors.toMap(ColumnModel::getTemplateId,ColumnModel->ColumnModel));

        List<String> moduleModeId = moduleSelectList.stream().map(t -> t.getId()).collect(Collectors.toList());
        List<String> columnModeId = mainList.stream().map(t -> t.getModuleId()).collect(Collectors.toList());
        moduleModeId.addAll(columnModeId);
//        List<String> ids = authorizeList.stream().filter(t -> "column".equals(t.getItemType())).map(t -> t.getItemId()).collect(Collectors.toList());
        //获取按钮的菜单id
        for (ModuleEntity moduleEntity : moduleSelectList) {
            for (ColumnModel columnModel : mainList) {
                if (columnModel.getModuleId().equals(moduleEntity.getId())) {
                    AuthorizeModel treeModel = new AuthorizeModel();
                    treeModel.setId(columnModel.getId());
                    treeModel.setFullName(columnModel.getFullName());
                    treeModel.setIcon("fa fa-tags column");
                    treeModel.setParentId(columnModel.getModuleId());
                    ColumnModel model = modelMap.get(columnModel.getId());
                    treeModel.setNewFullName(treeModel!=null?treeModel.getFullName():null);
                    treeModel.setDeleteMark(model!=null?model.getDeleteMark():null);

                    treeList.add(treeModel);
                    if (model!=null){
                        ids.add(treeModel.getId());
                    }
                }
            }
        }
        List<ModuleEntity> list = moduleSelectList.stream().filter(t -> columnModeId.contains(t.getId())).collect(Collectors.toList());
        List<AuthorizeModel> moduleListAll = JsonUtil.getJsonToList(ListToTreeUtil.treeWhere(list, moduleSelectList), AuthorizeModel.class);
        treeList.addAll(moduleListAll);
        treeList = treeList.stream().sorted(Comparator.comparing(AuthorizeModel::getSortCode)).collect(Collectors.toList());
        List<SumTree<AuthorizeModel>> trees = TreeDotUtils.convertListToTreeDot(treeList);
        List<AuthorizeDataReturnModel> data = JsonUtil.getJsonToList(trees, AuthorizeDataReturnModel.class);
        List<AuthorizeDataReturnModel> dataList = new LinkedList<>();
        List<AuthorizeDataReturnModel> appChildList = new LinkedList<>();
        //appid
        List<String> appId = moduleSelectList.stream().filter(t -> "App".equals(t.getCategory())).map(t -> t.getId()).collect(Collectors.toList());
        for (AuthorizeDataReturnModel model : data) {
            if (appId.contains(model.getId())) {
                appChildList.add(model);
            } else {
                dataList.add(model);
            }
        }
        if (appChildList.size() > 0) {
            AuthorizeDataReturnModel appData = new AuthorizeDataReturnModel();
            appData.setId("1");
            appData.setFullName("App菜单");
            appData.setIcon("jky-custom jky-custom-cellphone");
            appData.setChildren(appChildList);
            dataList.add(appData);
        }
        AuthorizeDataReturnVO vo = new AuthorizeDataReturnVO();
        vo.setAll(moduleModeId);
        vo.setIds(ids);
        vo.setList(dataList);
        return vo;
    }

    /**
     * 表单权限
     *
     * @param moduleFormList 表单列表
     * @param authorizeList  已有权限
     * @param authorizeModel 权限集合
     * @param systemId       上一步选中ids
     * @return
     */
    AuthorizeDataReturnVO moduleForm(List<ModuleFormEntity> moduleFormList, List<AuthorizeEntity> authorizeList,
                                     AuthorizeVO authorizeModel, List<String> systemId, String tenantId) {

        List<ModuleEntity> moduleList1 = moduleApi.getList().stream()
                .filter(a->(ObjectUtils.isEmpty(a.getTemplateId()))).collect(Collectors.toList());

        //已选的系统菜单
        List<ModuleEntity> moduleSelectList = new ArrayList<>();
        if (!StringUtil.isEmpty(systemId)) {
            List<String> moduleId1 = systemId;
            moduleSelectList = moduleList1.stream().filter(t -> moduleId1.contains(t.getId())).collect(Collectors.toList());
        }

        List<AuthorizeModel> treeList = new ArrayList<>();
        List<String> ids = new ArrayList<>();
        List<ModuleFormModel> formList = authorizeModel.getFormsList();

        //表单库
        List<ModuleFormModel> mainList = Optional.ofNullable(formList).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):
                        (tenantId.equals(a.getTenantId()) || ObjectUtils.isEmpty(a.getTenantId())))
                        && (ObjectUtils.isEmpty(a.getDeleteMark()) || "0".equals(a.getDeleteMark()+""))
                        && ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
        //已选中的表单
        List<ModuleFormModel> checkedList = Optional.ofNullable(formList).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):tenantId.equals(a.getTenantId()))
                        && (ObjectUtils.isEmpty(a.getDeleteMark()) || "0".equals(a.getDeleteMark()+""))
                        && !ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());

        Map<String,ModuleFormModel> modelMap = checkedList.stream()
                .collect(Collectors.toMap(ModuleFormModel::getTemplateId,ModuleFormModel->ModuleFormModel));

        List<String> moduleModeId = moduleSelectList.stream().map(t -> t.getId()).collect(Collectors.toList());
        List<String> formModeId = mainList.stream().map(t -> t.getModuleId()).collect(Collectors.toList());
        moduleModeId.addAll(formModeId);
//        List<String> ids = authorizeList.stream().filter(t -> "form".equals(t.getItemType())).map(t -> t.getItemId()).collect(Collectors.toList());
        //获取按钮的菜单id
        for (ModuleEntity moduleEntity : moduleSelectList) {
            for (ModuleFormModel formModel : mainList) {
                if (formModel.getModuleId().equals(moduleEntity.getId())) {
                    AuthorizeModel treeModel = new AuthorizeModel();
                    treeModel.setId(formModel.getId());
                    treeModel.setFullName(formModel.getFullName());
                    treeModel.setIcon("fa fa-binoculars resource");
                    treeModel.setParentId(formModel.getModuleId());
                    ModuleFormModel model = modelMap.get(treeModel.getId());
                    treeModel.setNewFullName((model!=null?model.getFullName():null));
                    treeModel.setDeleteMark(model!=null?model.getDeleteMark():null);
                    treeList.add(treeModel);
                    if (model!=null){
                        ids.add(treeModel.getId());
                    }
                }
            }
        }
        List<ModuleEntity> list = moduleSelectList.stream().filter(t -> formModeId.contains(t.getId())).collect(Collectors.toList());
        List<AuthorizeModel> moduleListAll = JsonUtil.getJsonToList(ListToTreeUtil.treeWhere(list, moduleSelectList), AuthorizeModel.class);
        treeList.addAll(moduleListAll);
        treeList = treeList.stream().sorted(Comparator.comparing(AuthorizeModel::getSortCode)).collect(Collectors.toList());
        List<SumTree<AuthorizeModel>> trees = TreeDotUtils.convertListToTreeDot(treeList);
        List<AuthorizeDataReturnModel> data = JsonUtil.getJsonToList(trees, AuthorizeDataReturnModel.class);
        List<AuthorizeDataReturnModel> dataList = new LinkedList<>();
        List<AuthorizeDataReturnModel> appChildList = new LinkedList<>();
        //appid
        List<String> appId = moduleSelectList.stream().filter(t -> "App".equals(t.getCategory())).map(t -> t.getId()).collect(Collectors.toList());
        for (AuthorizeDataReturnModel model : data) {
            if (appId.contains(model.getId())) {
                appChildList.add(model);
            } else {
                dataList.add(model);
            }
        }
        if (appChildList.size() > 0) {
            AuthorizeDataReturnModel appData = new AuthorizeDataReturnModel();
            appData.setId("1");
            appData.setFullName("App菜单");
            appData.setIcon("jky-custom jky-custom-cellphone");
            appData.setChildren(appChildList);
            dataList.add(appData);
        }
        AuthorizeDataReturnVO vo = new AuthorizeDataReturnVO();
        vo.setAll(moduleModeId);
        vo.setIds(ids);
        vo.setList(dataList);
        return vo;
    }

    /**
     * 表单设计权限
     *
     * @param authorizeModel 权限集合
     * @param systemId       上一步选中ids
     * @return
     */
    AuthorizeDataReturnVO moduleEngineForm(AuthorizeVO authorizeModel, List<String> systemId, String tenantId) {

        List<ModuleEntity> moduleList1 = moduleApi.getList().stream()
                .filter(a->(ObjectUtils.isEmpty(a.getTemplateId()))).collect(Collectors.toList());

        //已选的系统菜单
        List<ModuleEntity> moduleSelectList = new ArrayList<>();
        if (!StringUtil.isEmpty(systemId)) {
            List<String> moduleId1 = systemId;
            moduleSelectList = moduleList1.stream().filter(t -> moduleId1.contains(t.getId())).collect(Collectors.toList());
        }

        List<AuthorizeModel> treeList = new ArrayList<>();
        List<String> ids = new ArrayList<>();
        List<EngineFormModel> engineFormList = authorizeModel.getEngineFormList();

        //流程表单库，admin创建的所有流程表单
        List<EngineFormModel> mainList = Optional.ofNullable(engineFormList).orElse(new ArrayList<>()).stream()
                .filter(a->ObjectUtils.isEmpty(a.getTenantId())
                        && (a.getFlowType()!=1 || a.getFormType()!=2)
                        && (ObjectUtils.isEmpty(a.getEnabledMark()) || "1".equals(a.getEnabledMark()+""))
                        && (ObjectUtils.isEmpty(a.getDeleteMark()) || "0".equals(a.getDeleteMark()+""))
                        && ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
        //已选中的流程表单
        List<EngineFormModel> checkedList = Optional.ofNullable(engineFormList).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):tenantId.equals(a.getTenantId()))
                        && (ObjectUtils.isEmpty(a.getDeleteMark()) || "0".equals(a.getDeleteMark()+""))
                        && !ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());

        Map<String, EngineFormModel> modelMap = checkedList.stream()
                .collect(Collectors.toMap(EngineFormModel::getTemplateId, ModuleFormModel->ModuleFormModel));
//        List<String> formModeId = mainList.stream().map(t -> t.getModuleId()).collect(Collectors.toList());
        List<String> moduleModeId = moduleSelectList.stream().map(t -> t.getId()).collect(Collectors.toList());
//        moduleModeId.addAll(formModeId);
        //获取流程表单
        for (EngineFormModel item : mainList) {
            AuthorizeModel treeModel = new AuthorizeModel();
            treeModel.setId(item.getId());
            treeModel.setFullName(item.getFullName());
            treeModel.setIcon("fa fa-binoculars resource");
            treeModel.setParentId("-1");
            EngineFormModel model = modelMap.get(treeModel.getId());
            treeModel.setNewFullName((model!=null?model.getFullName():null));
            treeModel.setDeleteMark(model!=null?model.getDeleteMark():null);
            treeList.add(treeModel);
            if (model!=null){
                ids.add(treeModel.getId());
            }
        }
//        List<ModuleEntity> list = moduleSelectList.stream().filter(t -> formModeId.contains(t.getId())).collect(Collectors.toList());
//        List<AuthorizeModel> moduleListAll = JsonUtil.getJsonToList(ListToTreeUtil.treeWhere(list, moduleSelectList), AuthorizeModel.class);
//        treeList.addAll(moduleListAll);
        treeList = treeList.stream().sorted(Comparator.comparing(AuthorizeModel::getSortCode)).collect(Collectors.toList());
        List<SumTree<AuthorizeModel>> trees = TreeDotUtils.convertListToTreeDot(treeList);
        List<AuthorizeDataReturnModel> data = JsonUtil.getJsonToList(trees, AuthorizeDataReturnModel.class);
        List<AuthorizeDataReturnModel> dataList = new LinkedList<>();
        for (AuthorizeDataReturnModel model : data) {
            dataList.add(model);
        }
        AuthorizeDataReturnVO vo = new AuthorizeDataReturnVO();
        vo.setAll(moduleModeId); // 选择的菜单ids
        vo.setIds(ids); // 已选的流程表单ids
        vo.setList(dataList); // 所有流程表单tree
        return vo;
    }

    /**
     * 数据权限
     *
     * @param moduleDataSchemeList 数据方案
     * @param authorizeList        已有权限
     * @param authorizeModel       权限集合
     * @param systemId       上一步选中ids
     * @return
     */
    AuthorizeDataReturnVO resourceData(List<ModuleDataAuthorizeSchemeEntity> moduleDataSchemeList, List<AuthorizeEntity> authorizeList,
                                       AuthorizeVO authorizeModel, List<String> systemId, String tenantId) {

        List<ModuleEntity> moduleList1 = moduleApi.getList().stream()
                .filter(a->(ObjectUtils.isEmpty(a.getTemplateId()))).collect(Collectors.toList());

        //已选的系统菜单
        List<ModuleEntity> moduleSelectList = new ArrayList<>();
        if (!StringUtil.isEmpty(systemId)) {
            List<String> moduleId1 = systemId;
            moduleSelectList = moduleList1.stream().filter(t -> moduleId1.contains(t.getId())).collect(Collectors.toList());
        }

        List<AuthorizeModel> treeList = new ArrayList<>();
        List<String> ids = new ArrayList<>();
        List<ResourceModel> resourceList = authorizeModel.getResourceList();

        //资源库
        List<ResourceModel> mainList = Optional.ofNullable(resourceList).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):
                        (tenantId.equals(a.getTenantId()) || ObjectUtils.isEmpty(a.getTenantId())))
                        && (ObjectUtils.isEmpty(a.getDeleteMark()) || "0".equals(a.getDeleteMark()+""))
                        && ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
        //已选中的资源
        List<ResourceModel> checkedList = Optional.ofNullable(resourceList).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):tenantId.equals(a.getTenantId()))
                        && (ObjectUtils.isEmpty(a.getDeleteMark()) || "0".equals(a.getDeleteMark()+""))
                        && !ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());

        Map<String,ResourceModel> modelMap = checkedList.stream()
                .collect(Collectors.toMap(ResourceModel::getTemplateId,ResourceModel->ResourceModel));

        List<String> moduleModeId = moduleSelectList.stream().map(t -> t.getId()).collect(Collectors.toList());
        List<String> resourceModeId = mainList.stream().map(t -> t.getModuleId()).collect(Collectors.toList());
        moduleModeId.addAll(resourceModeId);
//        List<String> ids = authorizeList.stream().filter(t -> "resource".equals(t.getItemType())).map(t -> t.getItemId()).collect(Collectors.toList());
        //获取按钮的菜单id
        for (ModuleEntity moduleEntity : moduleSelectList) {
            for (ResourceModel resourceModel : mainList) {
                if (resourceModel.getModuleId().equals(moduleEntity.getId())) {
                    AuthorizeModel treeModel = new AuthorizeModel();
                    treeModel.setId(resourceModel.getId());
                    treeModel.setFullName(resourceModel.getFullName());
                    treeModel.setIcon("fa fa-binoculars resource");
                    treeModel.setParentId(resourceModel.getModuleId());
                    ResourceModel model = modelMap.get(treeModel.getId());
                    treeModel.setNewFullName((model!=null?model.getFullName():null));
                    treeModel.setDeleteMark(model!=null?model.getDeleteMark():null);
                    treeList.add(treeModel);
                    if (model!=null){
                        ids.add(treeModel.getId());
                    }
                }
            }
        }
        List<ModuleEntity> list = moduleSelectList.stream().filter(t -> resourceModeId.contains(t.getId())).collect(Collectors.toList());
        List<AuthorizeModel> moduleListAll = JsonUtil.getJsonToList(ListToTreeUtil.treeWhere(list, moduleSelectList), AuthorizeModel.class);
        treeList.addAll(moduleListAll);
        treeList = treeList.stream().sorted(Comparator.comparing(AuthorizeModel::getSortCode)).collect(Collectors.toList());
        List<SumTree<AuthorizeModel>> trees = TreeDotUtils.convertListToTreeDot(treeList);
        List<AuthorizeDataReturnModel> data = JsonUtil.getJsonToList(trees, AuthorizeDataReturnModel.class);
        List<AuthorizeDataReturnModel> dataList = new LinkedList<>();
        List<AuthorizeDataReturnModel> appChildList = new LinkedList<>();
        //appid
        List<String> appId = moduleSelectList.stream().filter(t -> "App".equals(t.getCategory())).map(t -> t.getId()).collect(Collectors.toList());
        for (AuthorizeDataReturnModel model : data) {
            if (appId.contains(model.getId())) {
                appChildList.add(model);
            } else {
                dataList.add(model);
            }
        }
        if (appChildList.size() > 0) {
            AuthorizeDataReturnModel appData = new AuthorizeDataReturnModel();
            appData.setId("1");
            appData.setFullName("App菜单");
            appData.setIcon("jky-custom jky-custom-cellphone");
            appData.setChildren(appChildList);
            dataList.add(appData);
        }
        AuthorizeDataReturnVO vo = new AuthorizeDataReturnVO();
        vo.setAll(moduleModeId);
        vo.setIds(ids);
        vo.setList(dataList);
        return vo;
    }

    /**
     * 角色信息
     *
     * @param data 数据
     * @return
     */
    AuthorizeDataReturnVO roleTree(List<RoleEntity> data) {
        List<AuthorizeDataModel> treeList = new ArrayList<>();
        List<DictionaryDataEntity> typeData = dictionaryDataApi.getList("4501f6f26a384757bce12d4c4b03342c");
        for (DictionaryDataEntity entity : typeData) {
            AuthorizeDataModel dictionary = new AuthorizeDataModel();
            dictionary.setId(entity.getEnCode());
            dictionary.setFullName(entity.getFullName());
            dictionary.setShowcheck(false);
            dictionary.setParentId("-1");
            treeList.add(dictionary);
        }
        for (RoleEntity entity : data) {
            AuthorizeDataModel role = new AuthorizeDataModel();
            role.setId(entity.getId());
            role.setFullName(entity.getFullName());
            role.setParentId(entity.getType());
            role.setShowcheck(true);
            role.setIcon("fa fa-umbrella");
            treeList.add(role);
        }
        AuthorizeDataReturnVO vo = new AuthorizeDataReturnVO();
        vo.setList(JsonUtil.getJsonToList(TreeDotUtils.convertListToTreeDot(treeList), AuthorizeDataReturnModel.class));
        return vo;
    }

    /**
     * 岗位信息
     *
     * @param organizeData 机构
     * @param positionData 岗位
     * @return
     */
    AuthorizeDataReturnVO positionTree(List<OrganizeEntity> organizeData, List<PositionEntity> positionData) {
        List<AuthorizeDataModel> treeList = new ArrayList<>();
        for (OrganizeEntity entity : organizeData) {
            AuthorizeDataModel organize = new AuthorizeDataModel();
            organize.setId(entity.getId());
            organize.setShowcheck(false);
            organize.setFullName(entity.getFullName());
            organize.setParentId(entity.getParentId());
            treeList.add(organize);
        }
        for (PositionEntity entity : positionData) {
            AuthorizeDataModel position = new AuthorizeDataModel();
            position.setId(entity.getId());
            position.setFullName(entity.getFullName());
            position.setTitle(entity.getEnCode());
            position.setParentId(entity.getOrganizeId());
            position.setShowcheck(true);
            position.setIcon("fa fa-briefcase");
            treeList.add(position);
        }
        AuthorizeDataReturnVO vo = new AuthorizeDataReturnVO();
        vo.setList(JsonUtil.getJsonToList(TreeDotUtils.convertListToTreeDot(treeList), AuthorizeDataReturnModel.class));
        return vo;
    }

    /**
     * 用户信息
     *
     * @param organizeData 机构
     * @param userData     用户
     * @return
     */
    private AuthorizeDataReturnVO userTree(List<OrganizeEntity> organizeData, List<UserEntity> userData) {
        List<AuthorizeDataModel> treeList = new ArrayList<>();
        for (OrganizeEntity entity : organizeData) {
            AuthorizeDataModel organize = new AuthorizeDataModel();
            organize.setId(entity.getId());
            organize.setShowcheck(false);
            organize.setFullName(entity.getFullName());
            organize.setParentId(entity.getParentId());
            treeList.add(organize);
        }
        for (UserEntity entity : userData) {
            AuthorizeDataModel user = new AuthorizeDataModel();
            user.setId(entity.getId());
            user.setFullName(entity.getRealName() + "/" + entity.getAccount());
            user.setParentId(entity.getOrganizeId());
            user.setShowcheck(true);
            user.setIcon("fa fa-user");
            treeList.add(user);
        }
        AuthorizeDataReturnVO vo = new AuthorizeDataReturnVO();
        vo.setList(JsonUtil.getJsonToList(TreeDotUtils.convertListToTreeDot(treeList), AuthorizeDataReturnModel.class));
        return vo;
    }

    //API调用接口，勿删！！！---------

    /**
     * 根据对象Id获取列表
     *
     * @param objectId 对象主键
     * @return
     */
    @Override
    @GetMapping("/GetListByObjectId/{objectId}")
    public List<AuthorizeEntity> getListByObjectId(@PathVariable("objectId") String objectId) {
        return authorizeService.getListByObjectId(objectId);
    }

    /**
     * 根据对象Id获取列表
     *
     * @param objectId 对象主键
     * @param type     类型
     * @return
     */
    @Override
    @GetMapping("/GetListByObjectId/{objectId}/{type}")
    public List<AuthorizeEntity> getListByObjectId(@PathVariable("objectId") String objectId, @PathVariable("type") String type) {
        return authorizeService.getListByObjectId(objectId, type);
    }

    /**
     * 将查出来的某个对象删除
     *
     * @param queryWrapper
     * @return
     */
    @Override
    @GetMapping("/remove")
    public void remove(QueryWrapper<AuthorizeEntity> queryWrapper) {
        authorizeService.remove(queryWrapper);
    }

    @Override
    @GetMapping("/getAuthorize")
    public AuthorizeVO getAuthorize(boolean isCache,String tenantId) {
        return authorizeService.getAuthorize(isCache,tenantId);
    }

    @Override
    @PostMapping("/getConditionSql")
    public byte[] getConditionSql(@RequestBody AuthorizeConditionModel conditionModel) {

        return null;
    }

    @Override
    @PostMapping("/getCondition")
    public byte[] getCondition(@RequestBody AuthorizeConditionModel conditionModel) {
        return authorizeService.getCondition(conditionModel);
    }

    @Override
    @PostMapping("/systemListByRoleIds")
    public List<SystemBaeModel> systemListByRoleIds(@RequestBody List<String> roleIds) {
        return authorizeService.systemListByRoleIds(roleIds);
    }

    @Override
    @PostMapping("/findSystem")
    public List<SystemBaeModel> findSystem(@RequestBody List<String> roleIds) {
        List<String> roleId = new ArrayList<>(roleIds.size());
        roleIds.forEach(t -> {
            roleId.add("'" + t + "'");
        });
        String join = String.join(",", roleId);
        return authorizeMapper.findSystem(join);
    }

    @Override
    @GetMapping("/findModule")
    public List<ModuleModel> findModule(String objectId) {
        return authorizeService.findModule(objectId);
    }

    @Override
    @GetMapping("/findButton")
    public List<ButtonModel> findButton(String objectId) {
        return authorizeService.findButton(objectId);
    }

    @Override
    @GetMapping("/findColumn")
    public List<ColumnModel> findColumn(String objectId) {
        return authorizeService.findColumn(objectId);
    }

    @Override
    @GetMapping("/findResource")
    public List<ResourceModel> findResource(String objectId) {
        return authorizeService.findResource(objectId);
    }

    @Override
    @GetMapping("/findForms")
    public List<ModuleFormModel> findForms(String objectId) {
        return authorizeService.findForms(objectId);
    }

    @Override
    @GetMapping("/findSystem")
    public List<SystemBaeModel> findSystem(String objectId) {
        return authorizeService.findSystem(objectId);
    }

    @Override
    @GetMapping("/findModuleAdmin")
    public List<ModuleModel> findModuleAdmin(Integer mark) {
        return authorizeService.findModuleAdmin(mark);
    }

    @Override
    @GetMapping("/findButtonAdmin")
    public List<ButtonModel> findButtonAdmin(Integer mark) {
        return authorizeService.findButtonAdmin(mark);
    }

    @Override
    @GetMapping("/findColumnAdmin")
    public List<ColumnModel> findColumnAdmin(Integer mark) {
        return authorizeService.findColumnAdmin(mark);
    }

    @Override
    @GetMapping("/findResourceAdmin")
    public List<ResourceModel> findResourceAdmin(Integer mark) {
        return authorizeService.findResourceAdmin(mark);
    }

    @Override
    @GetMapping("/findFormsAdmin")
    public List<ModuleFormModel> findFormsAdmin(Integer mark) {
        return authorizeService.findFormsAdmin(mark);
    }


    /**
     * 获取字典分类信息
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("获取字典分类信息")
    @GetMapping("/{id}")
    ActionResult info(@PathVariable("id") String id) throws DataException{
        return dictionaryTypeApi.info(id);
    }

    /**
     * 添加字典分类
     *
     * @param dictionaryTypeCrForm 实体对象
     * @return
     */
    @ApiOperation("添加字典分类")
    @PostMapping
    ActionResult create(@RequestBody @Valid DictionaryTypeCrForm dictionaryTypeCrForm){
        return dictionaryTypeApi.create(dictionaryTypeCrForm);
    }


    /**
     * 修改字典分类
     *
     * @param dictionaryTypeUpForm 实体对象
     * @param id                   主键值
     * @return
     */
    @ApiOperation("修改字典分类")
    @PostMapping("/Update/{id}")
    ActionResult update(@PathVariable("id") String id, @RequestBody @Valid DictionaryTypeUpForm dictionaryTypeUpForm){
        return dictionaryTypeApi.update(id,dictionaryTypeUpForm);
    }


    /**
     * 删除字典分类
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("删除字典分类")
    @GetMapping("/Delete/{id}")
    ActionResult delete(@PathVariable("id") String id){
        return dictionaryTypeApi.delete(id);
    }

    /**
     * 通过租户id 保存数据
     *
     * @param
     * @return
     */
    @ApiOperation("获取模块列表展示字段")
    @PostMapping("/saveByTenant")
    public ActionResult saveByTenant(@RequestBody TenantEntity tenantEntity) {
        authorizeService.saveByTenant(tenantEntity);
        return ActionResult.success("保存成功");
    }


    /**
     * 通过租户id 保存数据
     *
     * @param
     * @return
     */
    @ApiOperation("获取模块列表展示字段")
    @PostMapping("/saveOrganizationAdminByTenant")
    public ActionResult saveOrganizationAdminByTenant(@RequestBody UserEntity userEntity) {
        authorizeService.saveOrganizationAdminByTenant(userEntity);
        return ActionResult.success("保存成功");
    }

}
