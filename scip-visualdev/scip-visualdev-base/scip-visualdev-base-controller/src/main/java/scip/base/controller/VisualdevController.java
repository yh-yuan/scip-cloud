package scip.base.controller;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import scip.base.DictionaryDataApi;
import scip.base.ModuleApi;
import scip.base.VisualdevApi;
import scip.base.entity.ModuleEntity;
import scip.base.entity.VisualdevReleaseEntity;
import scip.base.model.VisualDevUpForm;
import scip.base.model.online.VisualMenuModel;
import scip.base.service.ModuleService;
import scip.base.service.VisualdevReleaseService;
import scip.base.vo.PageListVO;
import scip.base.vo.PaginationVO;
import scip.constant.MsgCode;
import scip.entity.FlowFormEntity;
import scip.exception.WorkFlowException;
import scip.form.FlowFormApi;
import scip.model.visualJson.FormCloumnUtil;
import scip.model.visualJson.FormDataModel;
import scip.model.visualJson.analysis.RecursionForm;
import scip.model.visualJson.TableModel;
import scip.onlinedev.model.PaginationModel;
import scip.permission.UserApi;
import scip.permission.entity.AuthorizeEntity;
import scip.permission.entity.RoleEntity;
import scip.permission.entity.UserEntity;
import scip.permission.service.RoleService;
import scip.permission.service.TenantAuthorizeService;
import scip.util.JsonUtil;
import scip.util.JsonUtilEx;
import scip.util.RandomUtil;
import scip.base.ActionResult;
import scip.base.vo.ListVO;
import scip.base.entity.VisualdevEntity;
import scip.base.entity.DictionaryDataEntity;
import scip.base.model.*;
import scip.base.model.Template6.BtnData;
import scip.base.service.VisualdevService;
import scip.base.util.VisualUtil;
import scip.exception.DataException;
import scip.model.visualJson.FieLdsModel;
import scip.onlinedev.service.VisualdevModelDataService;
import scip.util.enums.DictionaryDataEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 可视化基础模块
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Api(tags = "可视化基础模块", value = "Base")
@RestController
@RequestMapping("/Base")
public class VisualdevController implements VisualdevApi {

    @Resource
    private VisualdevService visualdevService;
    @Resource
    private RoleService roleService;
    @Resource
    private TenantAuthorizeService authorizeService;
    @Resource
    private ModuleService moduleService;
    @Resource
    private UserApi userApi;
    @Resource
    private DictionaryDataApi dictionaryDataApi;
    @Resource
    private VisualdevModelDataService visualdevModelDataService;
    @Resource
    private ModuleApi moduleApi;
    @Resource
    private VisualdevReleaseService visualdevReleaseService;
    @Resource
    private FlowFormApi flowFormApi;


    @ApiOperation("获取功能列表")
    @GetMapping
    public ActionResult<PageListVO<VisualFunctionModel>> list(PaginationVisualdev paginationVisualdev) {
        List<VisualdevEntity> data = visualdevService.getList(paginationVisualdev);
        List<String> userId = data.stream().map(t -> t.getCreatorUser()).collect(Collectors.toList());
        List<String> lastUserId = data.stream().map(t -> t.getLastModifyUser()).collect(Collectors.toList());
        List<UserEntity> userEntities = userApi.getUserName(userId);
        List<UserEntity> lastUserIdEntities = userApi.getUserName(lastUserId);
        List<DictionaryDataEntity> dictionList = dictionaryDataApi.getListByTypeDataCode(DictionaryDataEnum.getTypeId(paginationVisualdev.getType())).getData();
        List<VisualFunctionModel> modelAll = new LinkedList<>();

        for (VisualdevEntity entity : data) {
            if (entity.getDeleteMark() == null || entity.getDeleteMark() == 0) {
                VisualFunctionModel model = JsonUtil.getJsonToBean(entity, VisualFunctionModel.class);
                // 是否在表单类型中存在，若存在进行装配
                DictionaryDataEntity dataEntity = dictionList.stream().filter(t -> t.getId().equals(entity.getCategory())).findFirst().orElse(null);
                //避免导入的功能丢失
                model.setCategory(dataEntity != null ? dataEntity.getFullName() : null);
                UserEntity creatorUser = userEntities.stream().filter(t -> t.getId().equals(model.getCreatorUser())).findFirst().orElse(null);
                model.setCreatorUser(creatorUser != null ? creatorUser.getRealName() + "/" + creatorUser.getAccount() : "");
                UserEntity lastmodifyuser = lastUserIdEntities.stream().filter(t -> t.getId().equals(model.getLastModifyUser())).findFirst().orElse(null);
                model.setLastModifyUser(lastmodifyuser != null ? lastmodifyuser.getRealName() + "/" + lastmodifyuser.getAccount() : "");
                List<ModuleEntity> moduleList = moduleApi.getModuleList(entity.getId());
                model.setAppIsRelease(0);
                model.setPcIsRelease(0);
                if (moduleList.size() > 0) {
                    ModuleEntity appModuleEntity = moduleList.stream().filter(module -> "app".equalsIgnoreCase(module.getCategory())).findFirst().orElse(null);
                    ModuleEntity pcModuleEntity = moduleList.stream().filter(module -> "web".equalsIgnoreCase(module.getCategory())).findFirst().orElse(null);
                    model.setAppIsRelease(Objects.nonNull(appModuleEntity) ? 1 : 0);
                    model.setPcIsRelease(Objects.nonNull(pcModuleEntity) ? 1 : 0);
                }
                boolean released = visualdevReleaseService.beenReleased(entity.getId()) > 0;
                model.setIsRelease(released ? 1 : 0);
                modelAll.add(model);
            }
        }
        PaginationVO paginationVO = JsonUtil.getJsonToBean(paginationVisualdev, PaginationVO.class);
        return ActionResult.page(modelAll, paginationVO);
    }

    @ApiOperation("获取功能列表下拉框")
    @GetMapping("/Selector")
    public ActionResult selectorList(Integer type) {
        List<VisualdevEntity> list = visualdevService.getList();
        List<DictionaryDataEntity> dataEntityList = new ArrayList<>();
        List<VisualdevTreeVO> voList = new ArrayList<>();
        HashSet<String> cate = new HashSet<>(16);
        if (type != null) {
            list = list.stream().filter(t -> type.equals(t.getType())).collect(Collectors.toList());
            dataEntityList = dictionaryDataApi.getListByTypeDataCode(DictionaryDataEnum.getTypeId(type)).getData();
            // 遍历数据字典得到外部分类
            for (DictionaryDataEntity dataEntity : dataEntityList) {
                List<VisualdevEntity> num = list.stream().filter(t -> dataEntity.getId().equals(t.getCategory())).collect(Collectors.toList());
                if (num.size() <= 0) {
                    continue;
                }
                int i = cate.size();
                cate.add(dataEntity.getId());
                if (cate.size() == i + 1) {
                    VisualdevTreeVO visualdevTreeVO = new VisualdevTreeVO();
                    visualdevTreeVO.setId(dataEntity.getId());
                    visualdevTreeVO.setFullName(dataEntity.getFullName());
                    visualdevTreeVO.setHasChildren(true);
                    voList.add(visualdevTreeVO);
                }
            }
        } else {
            // type为空时
            for (VisualdevEntity entity : list) {
                DictionaryDataEntity dataEntity = dataEntityList.stream().filter(t -> t.getId().equals(entity.getCategory())).findFirst().orElse(null);
                if (dataEntity != null) {
                    int i = cate.size();
                    cate.add(dataEntity.getId());
                    if (cate.size() == i + 1) {
                        VisualdevTreeVO visualdevTreeVO = new VisualdevTreeVO();
                        visualdevTreeVO.setId(entity.getCategory());
                        visualdevTreeVO.setFullName(dataEntity.getFullName());
                        visualdevTreeVO.setHasChildren(true);
                        voList.add(visualdevTreeVO);
                    }
                }

            }
        }
        for (VisualdevTreeVO vo : voList) {
            List<VisualdevTreeChildModel> visualdevTreeChildModelList = new ArrayList<>();
            for (VisualdevEntity entity : list) {
                if (vo.getId().equals(entity.getCategory())) {
                    VisualdevTreeChildModel model = JsonUtil.getJsonToBean(entity, VisualdevTreeChildModel.class);
                    visualdevTreeChildModelList.add(model);
                }
            }
            vo.setChildren(visualdevTreeChildModelList);
        }
        ListVO listVO = new ListVO();
        listVO.setList(voList);
        return ActionResult.success(listVO);
    }

    @ApiOperation("获取功能信息")
    @GetMapping("/{id}")
    public ActionResult info(@PathVariable("id") String id) throws DataException {
        VisualdevEntity entity = visualdevService.getInfo(id);
        VisualDevInfoVO vo = JsonUtilEx.getJsonToBeanEx(entity, VisualDevInfoVO.class);
        return ActionResult.success(vo);
    }

    /**
     * 获取表单主表属性下拉框
     *
     * @param id
     * @return
     */
    @ApiOperation("获取表单主表属性下拉框")
    @GetMapping("/{id}/FormDataFields")
    public ActionResult getFormData(@PathVariable("id") String id) {
        List<FormDataField> fieldList = visualdevModelDataService.fieldList(id);
        ListVO<FormDataField> listVO = new ListVO();
        listVO.setList(fieldList);
        return ActionResult.success(listVO);
    }

    /**
     * 关联数据分页数据
     *
     * @param id
     * @param paginationModel
     * @return
     */
    @ApiOperation("关联数据分页数据")
    @GetMapping("/{id}/FieldDataSelect")
    public ActionResult getFormData(@PathVariable("id") String id, PaginationModel paginationModel) {
        VisualdevEntity entity = visualdevService.getInfo(id);
        List<Map<String, Object>> realList = visualdevModelDataService.getPageList(entity, paginationModel);
        PaginationVO paginationVO = JsonUtil.getJsonToBean(paginationModel, PaginationVO.class);
        return ActionResult.page(realList, paginationVO);
    }


    /**
     * 复制功能
     *
     * @param id
     * @return
     */
    @ApiOperation("复制功能")
    @PostMapping("/{id}/Actions/Copy")
    public ActionResult copyInfo(@PathVariable("id") String id) throws WorkFlowException {
        VisualdevReleaseEntity releaseEntity = visualdevReleaseService.getById(id);
        boolean b = releaseEntity != null;
        VisualdevEntity entity;
        //已发布取发布版本
        if (b) {
            entity = JsonUtil.getJsonToBean(releaseEntity, VisualdevEntity.class);
        } else {
            entity = visualdevService.getInfo(id);
        }
        String copyNum = UUID.randomUUID().toString().substring(0, 5);
        entity.setFullName(entity.getFullName() + ".副本" + copyNum);
        entity.setLastModifyTime(null);
        entity.setLastModifyUser(null);
        entity.setCreatorTime(null);
        entity.setId(RandomUtil.uuId());
        entity.setEnCode(entity.getEnCode() + copyNum);
        VisualdevEntity entity1 = JsonUtil.getJsonToBean(entity, VisualdevEntity.class);
        if (entity1.getEnCode().length() > 50 || entity1.getFullName().length() > 50) {
            return ActionResult.fail("已到达该模板复制上限，请复制源模板");
        }
        visualdevService.create(entity1);
        return ActionResult.success("复制功能成功");
    }


    /**
     * 更新功能状态
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("更新功能状态")
    @PostMapping("/{id}/Actions/State")
    public ActionResult update(@PathVariable("id") String id) throws Exception {
        VisualdevEntity entity = visualdevService.getInfo(id);
        if (entity != null) {
            boolean flag = visualdevService.update(entity.getId(), entity);
            if (flag == false) {
                return ActionResult.fail("更新失败，任务不存在");
            }
        }
        return ActionResult.success(MsgCode.SU004.get());
    }


    @ApiOperation("新建功能")
    @PostMapping
    public ActionResult create(@RequestBody VisualDevCrForm visualDevCrForm) throws WorkFlowException {
        VisualdevEntity entity = JsonUtil.getJsonToBean(JsonUtilEx.getObjectToString(visualDevCrForm), VisualdevEntity.class);
        if (visualdevService.getObjByEncode(entity.getEnCode(), entity.getType()) > 0) {
            return ActionResult.fail("编码重复");
        }
        if (visualdevService.getCountByName(entity.getFullName(), entity.getType()) > 0) {
            return ActionResult.fail("名称重复");
        }
        List<TableModel> tableModelList = JsonUtil.getJsonToList(entity.getVisualTables(), TableModel.class);
        FormDataModel formData = JsonUtil.getJsonToBean(entity.getFormData(), FormDataModel.class);
        //判断子表是否复用
        RecursionForm recursionForm = new RecursionForm();
        if (ObjectUtil.isNotNull(formData)) {
            List<FieLdsModel> list = JsonUtil.getJsonToList(formData.getFields(), FieLdsModel.class);
            recursionForm.setList(list);
            recursionForm.setTableModelList(tableModelList);
            if (FormCloumnUtil.repetition(recursionForm, new ArrayList<>())) {
                return ActionResult.fail("子表重复");
            }
        }
        visualdevService.create(entity);
        return ActionResult.success(MsgCode.SU001.get());
    }


    @ApiOperation("修改功能")
    @PostMapping("/Update/{id}")
    public ActionResult update(@PathVariable("id") String id, @RequestBody VisualDevUpForm visualDevUpForm) throws Exception {
        VisualdevEntity visualdevEntity = visualdevService.getInfo(id);
        String enCode = visualdevEntity.getEnCode();
        String fullName = visualdevEntity.getFullName();
        VisualdevEntity entity = JsonUtil.getJsonToBean(JsonUtilEx.getObjectToString(visualDevUpForm), VisualdevEntity.class);
        List<TableModel> tableModelList = JsonUtil.getJsonToList(entity.getVisualTables(), TableModel.class);

        if (!enCode.equals(visualDevUpForm.getEnCode())) {
            if (visualdevService.getObjByEncode(entity.getEnCode(), entity.getType()) > 0) {
                return ActionResult.fail("编码重复");
            }
        }
        if (!fullName.equals(visualDevUpForm.getFullName())) {
            if (visualdevService.getCountByName(entity.getFullName(), entity.getType()) > 0) {
                return ActionResult.fail("名称重复");
            }
        }
        VisualdevReleaseEntity releaseEntity = visualdevReleaseService.getById(id);
        //是否发布
        if (releaseEntity != null) {
            if (tableModelList.size() == 0) {
                return ActionResult.fail(MsgCode.VS408.get());
            }
        }

        //判断子表是否复用
        if (tableModelList.size() > 0) {
            RecursionForm recursionForm = new RecursionForm();
            FormDataModel formData = JsonUtil.getJsonToBean(entity.getFormData(), FormDataModel.class);
            if (ObjectUtil.isNotNull(formData)) {
                List<FieLdsModel> list = JsonUtil.getJsonToList(formData.getFields(), FieLdsModel.class);
                recursionForm.setList(list);
                recursionForm.setTableModelList(tableModelList);
                if (FormCloumnUtil.repetition(recursionForm, new ArrayList<>())) {
                    return ActionResult.fail("子表重复");
                }
            }
        }
        boolean flag = visualdevService.update(id, entity);
        if (flag == false) {
            return ActionResult.fail(MsgCode.FA002.get());
        }
        return ActionResult.success(MsgCode.SU004.get());
    }


    @ApiOperation("删除功能")
    @GetMapping("/Delete/{id}")
    public ActionResult delete(@PathVariable("id") String id) throws WorkFlowException {
        VisualdevEntity entity = visualdevService.getInfo(id);
        if (entity != null) {
            visualdevService.delete(entity);
            visualdevReleaseService.removeById(id);
            return ActionResult.success(MsgCode.SU003.get());
        }
        return ActionResult.fail(MsgCode.FA003.get());
    }

    @ApiOperation("获取模板按钮和列表字段")
    @GetMapping("/ModuleBtn")
    public ActionResult getModuleBtn(String moduleId) {
        VisualdevEntity visualdevEntity = visualdevService.getInfo(moduleId);
        //去除模板中的F_
        VisualUtil.delfKey(visualdevEntity);
        List<BtnData> btnData = new ArrayList<>();
        Map<String, Object> column = JsonUtil.stringToMap(visualdevEntity.getColumnData());
        if (column.get("columnBtnsList") != null) {
            btnData.addAll(JsonUtil.getJsonToList(JsonUtil.getJsonToListMap(column.get("columnBtnsList").toString()), BtnData.class));
        }
        if (column.get("btnsList") != null) {
            btnData.addAll(JsonUtil.getJsonToList(JsonUtil.getJsonToListMap(column.get("btnsList").toString()), BtnData.class));
        }
        return ActionResult.success(btnData);
    }

    @ApiOperation("发布模板")
    @PostMapping("/{id}/Actions/Release")
    public ActionResult publish(@PathVariable("id") String id, @RequestBody VisualDevPubModel visualDevPubModel) throws Exception {
        //草稿
        VisualdevEntity visualdevEntity = visualdevService.getInfo(id);
        List<TableModel> tableModels = JsonUtil.getJsonToList(visualdevEntity.getVisualTables(), TableModel.class);
        String s = VisualUtil.checkPublishVisualModel(visualdevEntity, "发布");
        if (s != null) {
            return ActionResult.fail(s);
        }
        if (tableModels.size() == 0) {
            try {
                visualdevService.createTable(visualdevEntity);
            } catch (WorkFlowException e) {
                e.printStackTrace();
                return ActionResult.fail("无表生成有表失败");
            }
        }
        //线上
        VisualdevEntity clone = new VisualdevEntity();
        BeanUtil.copyProperties(visualdevEntity, clone);

        //将线上版本发布
        VisualMenuModel visual = VisualUtil.getVisual(clone, visualDevPubModel);
        visual.setApp(visualDevPubModel.getApp());
        visual.setPc(visualDevPubModel.getPc());
        visual.setAppModuleParentId(visualDevPubModel.getAppModuleParentId());
        visual.setPcModuleParentId(visualDevPubModel.getPcModuleParentId());
        visual.setPcSystemId(Optional.ofNullable(visualDevPubModel.getPcSystemId()).orElse(visualDevPubModel.getPcModuleParentId()));
        visual.setAppSystemId(Optional.ofNullable(visualDevPubModel.getAppSystemId()).orElse(visualDevPubModel.getAppModuleParentId()));
        Integer integer = moduleApi.pubulish(visual);
        if (integer == 2) {
            return ActionResult.fail("同步失败,检查编码或名称是否重复");
        }
        if (integer == 3) {
            return ActionResult.fail("请选择父级菜单");
        }
        //菜单创建成功后 更新功能
        visualdevService.update(id, visualdevEntity);
        VisualdevReleaseEntity releaseEntity = JsonUtil.getJsonToBean(clone, VisualdevReleaseEntity.class);
        visualdevReleaseService.saveOrUpdate(releaseEntity);
        //菜单创建成功后 更新权限
        LambdaQueryWrapper<ModuleEntity> queryModule = new LambdaQueryWrapper<>();
        queryModule.eq(ModuleEntity::getModuleId, id);
        List<ModuleEntity> moduleList = moduleService.getBaseMapper().selectList(queryModule);
        if (!ObjectUtils.isEmpty(moduleList)) {
//             ModuleEntity module = moduleList.get(0);
            List<AuthorizeEntity> checkList = authorizeService.getListByItemId(id);
            if (checkList.size() == 0) {
                LambdaQueryWrapper<RoleEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                if (StringUtils.hasLength(visualdevEntity.getTenantId())){
                    lambdaQueryWrapper.eq(RoleEntity::getTenantId, visualdevEntity.getTenantId());
                }else {
                    lambdaQueryWrapper.isNull(RoleEntity::getTenantId);
                }
                lambdaQueryWrapper.notIn(RoleEntity::getDeleteMark, Arrays.asList(1));
                lambdaQueryWrapper.eq(RoleEntity::getEnCode, "TENANTADMIN");
                RoleEntity roleEntity = roleService.getBaseMapper().selectOne(lambdaQueryWrapper);
                if (roleEntity == null) {
                    LambdaQueryWrapper<RoleEntity> queryWrapper = new LambdaQueryWrapper<>();
                    queryWrapper.eq(RoleEntity::getEnCode, "TENANTADMIN");
                    List<RoleEntity> list = roleService.getBaseMapper().selectList(queryWrapper);
                    if (CollectionUtil.isNotEmpty(list)) {
                        roleEntity = list.get(0);
                    }
                }
                for(ModuleEntity module : moduleList) {
                    if ((module.getCategory().equals("Web") && visualDevPubModel.getPc() == 1)
                            || (module.getCategory().equals("App") && visualDevPubModel.getApp() == 1)) {
                        AuthorizeEntity authorizeEntity = new AuthorizeEntity();
                        authorizeEntity.setItemId(module.getId());
                        authorizeEntity.setItemType("module");
                        authorizeEntity.setObjectType("Role");
                        authorizeEntity.setObjectId(roleEntity.getId());
                        authorizeEntity.setTenantId(visualdevEntity.getTenantId());
                        authorizeEntity.setCreatorTime(new Date());
                        authorizeEntity.setId(RandomUtil.uuId());
                        authorizeEntity.setSortCode(module.getSortCode());
                        authorizeService.save(authorizeEntity);
                    }
                }
            }
        }
        // 启用流程 在表单新增一条 提供给流程使用
        if (1 == visualdevEntity.getEnableFlow()) {
            FlowFormEntity flowFormEntity = Optional.ofNullable(flowFormApi.getById(clone.getId())).orElse(new FlowFormEntity());
            flowFormEntity.setId(clone.getId());
            flowFormEntity.setEnCode(clone.getEnCode());
            flowFormEntity.setFullName(clone.getFullName());
            flowFormEntity.setFlowType(1);
            flowFormEntity.setFormType(2);
            flowFormEntity.setCategory(clone.getCategory());
            flowFormEntity.setPropertyJson(clone.getFormData());
            flowFormEntity.setDescription(clone.getDescription());
            flowFormEntity.setSortCode(clone.getSortCode());
            flowFormEntity.setEnabledMark(1);
            flowFormEntity.setCreatorTime(clone.getCreatorTime());
            flowFormEntity.setCreatorUserId(clone.getCreatorUser());
            flowFormEntity.setTableJson(clone.getVisualTables());
            flowFormEntity.setDbLinkId(clone.getDbLinkId());
            flowFormApi.saveOrUpdate(flowFormEntity);
        }
        return ActionResult.success("同步成功");
    }

    @ApiOperation("回滚模板")
    @GetMapping("/{id}/Actions/RollbackTemplate")
    public ActionResult RollbackTemplate(@PathVariable("id") String id) {
        VisualdevReleaseEntity releaseEntity = visualdevReleaseService.getById(id);
        boolean b = releaseEntity == null;
        if (b) {
            return ActionResult.fail("回滚失败,暂无线上版本");
        } else {
            VisualdevEntity visualdevEntity = JsonUtil.getJsonToBean(releaseEntity, VisualdevEntity.class);
            visualdevService.updateById(visualdevEntity);
        }
        return ActionResult.success("回滚成功");
    }

    @Override
    @GetMapping("/getInfo/{moduleId}")
    public VisualdevEntity getInfo(@PathVariable("moduleId") String moduleId) {
        return visualdevService.getInfo(moduleId);
    }

}
