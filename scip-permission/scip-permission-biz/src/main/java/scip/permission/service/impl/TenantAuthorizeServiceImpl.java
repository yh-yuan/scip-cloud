package scip.permission.service.impl;


import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;
import org.mybatis.dynamic.sql.SqlBuilder;
import org.mybatis.dynamic.sql.SqlColumn;
import org.mybatis.dynamic.sql.SqlTable;
import org.mybatis.dynamic.sql.VisitableCondition;
import org.mybatis.dynamic.sql.select.QueryExpressionDSL;
import org.mybatis.dynamic.sql.select.SelectModel;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import scip.base.ActionResult;
import scip.base.SystemApi;
import scip.base.UserInfo;
import scip.base.entity.*;
import scip.base.model.advancedquery.OnlineDynamicSqlModel;
import scip.base.model.base.SystemBaeModel;
import scip.base.model.button.ButtonModel;
import scip.base.model.column.ColumnModel;
import scip.base.model.dictionarydata.DictionaryDataInfoVO;
import scip.base.model.dictionarytype.DictionaryTypeListVO;
import scip.base.model.dictionarytype.DictionaryTypeModel;
import scip.base.model.dictionarytype.DictionaryTypeVO;
import scip.base.model.dictionarytype.DictonaryTypeReturnVO;
import scip.base.model.engineForm.EngineFormModel;
import scip.base.model.form.ModuleFormModel;
import scip.base.model.module.ModuleModel;
import scip.base.model.resource.ResourceModel;
import scip.base.service.*;
import scip.database.model.entity.DbLinkEntity;
import scip.database.util.DataSourceUtil;
import scip.database.util.DbTypeUtil;
import scip.emnus.SearchMethodEnum;
import scip.entity.FlowFormEntity;
import scip.entity.TenantEntity;
import scip.permission.entity.*;
import scip.permission.mapper.AuthorizeMapper;
import scip.permission.model.authorize.*;
import scip.permission.service.*;
import scip.service.FlowFormService;
import scip.util.*;
import scip.util.treeutil.SumTree;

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
@Slf4j
@Service
@DSTransactional
public class TenantAuthorizeServiceImpl extends ServiceImpl<AuthorizeMapper, AuthorizeEntity> implements TenantAuthorizeService {

    @Autowired
    private UserRelationService userRelationService;
    @Autowired
    private DataSourceUtil dataSourceUtils;
    @Autowired
    private UserProvider userProvider;
    @Autowired
    private CacheKeyUtil cacheKeyUtil;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private RoleService roleService;
    @Autowired
    private OrganizeService organizeService;
    @Autowired
    private OrganizeAdministratorService organizeAdminIsTratorService;
    @Autowired
    private SystemApi systemApi;

    @Autowired
    TenantAuthorizeService authorizeService;

    @Autowired
    private ModuleService moduleService;

    @Autowired
    private ModuleButtonService moduleButtonService;

    @Autowired
    private ModuleColumnService moduleColumnService;

    @Autowired
    private ModuleFormService moduleFormService;

    @Autowired
    private FlowFormService flowFormService;

    @Autowired
    private SystemService systemService;

    @Autowired
    private ModuleDataAuthorizeSchemeService moduleDataAuthorizeSchemeService;

    @Autowired
    private DictionaryTypeService dictionaryTypeService;

    @Autowired
    private DictionaryDataService dictionaryDataService;

    @Autowired
    private SysconfigService sysconfigService;

    @Autowired
    private OrganizeRelationService organizeRelationService;

    @Autowired
    private DbLinkService dbLinkService;
    @Autowired
    private VisualdevService visualdevService;
    @Autowired
    private VisualdevReleaseService visualdevReleaseService;
    @Autowired
    private DataInterfaceService dataInterfaceService;


    @Override
    public AuthorizeVO getAuthorize(boolean isCache,String tenantId) {
        // 是否从缓冲里面获取权限
        if (isCache) {
            return getCacheAuthor(userProvider.get(),tenantId);
        } else {
            return getAuthorize(userProvider.get(), tenantId);
        }
    }

    private AuthorizeVO getCacheAuthor(UserInfo userInfo,String tenantId) {
        // 是否从缓冲里面获取权限
        String cacheKey = cacheKeyUtil.getUserAuthorize() + userInfo.getUserId()+"tenant";
        if (!redisUtil.exists(cacheKey)) {
            AuthorizeVO authorizeModel = getAuthorize(userInfo,tenantId);
            if (authorizeModel.getModuleList().size() != 0) {
                redisUtil.insert(cacheKey, authorizeModel, 60);
            }
            return authorizeModel;
        } else {
            return JsonUtil.getJsonToBean(redisUtil.getString(cacheKey).toString(), AuthorizeVO.class);
        }
    }


    @Override
    public AuthorizeVO getAuthorize(UserInfo userInfo,String tenantId) {
        List<ModuleModel> moduleList = new ArrayList<>();
        List<ButtonModel> buttonList = new ArrayList<>();
        List<ColumnModel> columnList = new ArrayList<>();
        List<ResourceModel> resourceList = new ArrayList<>();
        List<ModuleFormModel> formsList = new ArrayList<>();
        List<EngineFormModel> engineFormList = new ArrayList<>();
        List<SystemBaeModel> systemList = new ArrayList<>();
        List<DictionaryTypeVO> dictionaryTypeList = new ArrayList<>();
//        List<DictionaryDataInfoVO> dictionaryDataInfoVOs = new ArrayList<>();


//        Boolean isAdmin = userInfo.getIsAdministrator();
//        if (!isAdmin) {
//            List<String> roleIds = new ArrayList<>();
//            roleService.getRoleIdsBybuilder.addTextBodyser(userInfo.getOrganizeId()).forEach(role -> {
//                RoleEntity info = roleService.getInfo(role);
//                //判断角色状态是否为有效，显示当前组织内角色的并集
//                if (info != null && info.getEnabledMark() == 1) {
//                    roleIds.add("'" + role + "'");
//                }
//            });
//            if (roleIds.size() != 0) {
//                String roleIdsStr = String.join(",", roleIds);
//                systemList = this.baseMapper.findSystemByTenant(roleIdsStr,tenantId);
//                moduleList = this.baseMapper.findModuleByTenant(roleIdsStr,tenantId);
//                buttonList = this.baseMapper.findButtonByTenant(roleIdsStr,tenantId);
//                columnList = this.baseMapper.findColumnByTenant(roleIdsStr,tenantId);
//                resourceList = this.baseMapper.findResourceByTenant(roleIdsStr,tenantId);
//                formsList = this.baseMapper.findFormsByTenant(roleIdsStr,tenantId);
//                dictionaryTypeList = this.baseMapper.findDictionarytypeByTenant("1",tenantId);
//
//                //        projectList = this.baseMapper.findProject(roleIdsStr);
//            }

//        } else {
            moduleList = this.baseMapper.findModuleAdminByTenant("1",tenantId);
            buttonList = this.baseMapper.findButtonAdminByTenant("1",tenantId);
            columnList = this.baseMapper.findColumnAdminByTenant("1",tenantId);
            resourceList = this.baseMapper.findResourceAdminByTenant("1",tenantId);
            formsList = this.baseMapper.findFormsAdminByTenant("1",tenantId);
            engineFormList = this.baseMapper.findEngineFormAdminByTenant("1",tenantId);
            systemList = this.baseMapper.findSystemAdminByTenant("1",tenantId);
            dictionaryTypeList = this.baseMapper.findDictionarytypeByTenant("1",tenantId);
//        }
        return new AuthorizeVO(moduleList, buttonList, columnList, resourceList, formsList, engineFormList, systemList, null,dictionaryTypeList);
    }

    @Override
    public void save(String objectId, AuthorizeDataUpForm authorizeList) throws Exception {
        SaveBatchForm form = JsonUtil.getJsonToBean(authorizeList, SaveBatchForm.class);
        form.setRoleIds(new String[]{objectId});
        this.saveBatch(form, false);
    }

    @Override
    public void saveBatch(SaveBatchForm saveBatchForm, boolean isBatch) throws Exception {
        try {
            //todo 批量插入
//            AuthorizeVO authorizeModel = authorizeService.getAuthorize(true,saveBatchForm.getTenantId());
//            List<ModuleModel> moduleList = this.baseMapper.findModuleAdminByTenant("1",saveBatchForm.getTenantId());
//            List<ButtonModel> buttonList = this.baseMapper.findButtonAdminByTenant("1",saveBatchForm.getTenantId());
//            List<ColumnModel> columnList = this.baseMapper.findColumnAdminByTenant("1",saveBatchForm.getTenantId());
//            List<ResourceModel> resourceList = this.baseMapper.findResourceAdminByTenant("1",saveBatchForm.getTenantId());
//            List<ModuleFormModel> formsList = this.baseMapper.findFormsAdminByTenant("1",saveBatchForm.getTenantId());
//            List<SystemBaeModel> systemList = this.baseMapper.findSystemAdminByTenant("1",saveBatchForm.getTenantId());
//            List<DictionaryTypeVO> dictionaryTypeList = this.baseMapper.findDictionarytypeByTenant("1",saveBatchForm.getTenantId());
//            List<DictionaryDataInfoVO> dictionaryDataList = this.baseMapper.findDictionarydataByTenant("1",saveBatchForm.getTenantId());
            LambdaQueryWrapper<RoleEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(RoleEntity::getTenantId,saveBatchForm.getTenantId());
            lambdaQueryWrapper.eq(RoleEntity::getEnCode,"TENANTADMIN");
            RoleEntity roleEntity = roleService.getBaseMapper().selectOne(lambdaQueryWrapper);
            if (roleEntity==null){
                LambdaQueryWrapper<RoleEntity> queryWrapper = new LambdaQueryWrapper<>();
//                queryWrapper.eq(RoleEntity::getTenantId,null);
                queryWrapper.eq(RoleEntity::getEnCode,"TENANTADMIN");
                List<RoleEntity> list = roleService.getBaseMapper().selectList(queryWrapper);
                if (CollectionUtil.isNotEmpty(list)){
                    roleEntity = list.get(0);
                    roleEntity.setTenantId(saveBatchForm.getTenantId());
                    roleEntity.setId(RandomUtil.uuId());
                    roleService.getBaseMapper().insert(roleEntity);

                    List<OrganizeEntity> orgList = organizeService.getListByFullName("顶级组织", roleEntity.getTenantId());
                    for(OrganizeEntity org: orgList){
                        OrganizeRelationEntity organizeRelation = new OrganizeRelationEntity();
                        organizeRelation.setOrganizeId(org.getId());
                        organizeRelation.setObjectType("Role");
                        organizeRelation.setObjectId(roleEntity.getId());
                        organizeRelation.setTenantId(roleEntity.getTenantId());
                        organizeRelation.setId(RandomUtil.uuId());
                        organizeRelationService.saveOrUpdate(organizeRelation);
                    }
                }
            }

//            LambdaQueryWrapper<AuthorizeEntity> authorizeEntityQueryWrapper = new LambdaQueryWrapper<>();
//            authorizeEntityQueryWrapper.eq(AuthorizeEntity::getTenantId,saveBatchForm.getTenantId());
//            authorizeEntityQueryWrapper.eq(AuthorizeEntity::getObjectId,String.valueOf(roleEntity.getId()));
//            List<String> stringList = Arrays.asList("system", "button", "module", "column", "resource", "form", "engineForm");
//            authorizeEntityQueryWrapper.in(AuthorizeEntity::getItemType,stringList);
//            authorizeService.getBaseMapper().delete(authorizeEntityQueryWrapper);
            deleteAuthorizeEntity(saveBatchForm.getTenantId(),roleEntity.getId());
            List<SystemEntity> systemEntitys = updateSystemIds(saveBatchForm.getSystemIds(),saveBatchForm.getTenantId(),roleEntity.getId());

            Map<String ,String> stringMap = systemEntitys.stream().collect(Collectors.toMap(SystemEntity::getTemplateId,SystemEntity::getId));
            LambdaQueryWrapper<ModuleEntity> queryWrapper = new LambdaQueryWrapper<>();
            List<ModuleEntity> moduleEntities = moduleService.getBaseMapper().selectList(queryWrapper);
            List<ModuleEntity> templateList = Optional.ofNullable(moduleEntities).orElse(new ArrayList<>()).stream()
                    .filter(a->(ObjectUtils.isEmpty(saveBatchForm.getTenantId())?ObjectUtils.isEmpty(a.getTenantId()):
                            (saveBatchForm.getTenantId().equals(a.getTenantId()) || ObjectUtils.isEmpty(a.getTenantId())))
                            && (ObjectUtils.isEmpty(a.getEnabledMark()) || "1".equals(a.getEnabledMark()+""))
                            && ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
            Map<String,ModuleEntity> templatelMap = templateList.stream().collect(Collectors.toMap(ModuleEntity::getId,ModuleEntity->ModuleEntity));
            List<ModuleEntity> tenantList = Optional.ofNullable(moduleEntities).orElse(new ArrayList<>()).stream()
                    .filter(a->(ObjectUtils.isEmpty(saveBatchForm.getTenantId())?ObjectUtils.isEmpty(a.getTenantId()):saveBatchForm.getTenantId().equals(a.getTenantId()))
                            && (ObjectUtils.isEmpty(a.getEnabledMark()) || "1".equals(a.getEnabledMark()+""))
                            && !ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
            Map<String,ModuleEntity> modelMap = tenantList.stream().collect(Collectors.toMap(ModuleEntity::getTemplateId,ModuleEntity->ModuleEntity));

            List<ModuleEntity> moduleEntitys = updateModule(saveBatchForm.getModule(), saveBatchForm.getTenantId(), roleEntity.getId(),
                    stringMap, modelMap, templatelMap);
            updateButton(saveBatchForm.getButton(),saveBatchForm.getTenantId(),moduleEntitys,roleEntity.getId());
            updateColumn(saveBatchForm.getColumn(),saveBatchForm.getTenantId(),moduleEntitys,roleEntity.getId());
            updateForm(saveBatchForm.getForm(),saveBatchForm.getTenantId(),moduleEntitys,roleEntity.getId());
            //流程表单 new
            if(!ObjectUtils.isEmpty(saveBatchForm.getEngineForm()) && saveBatchForm.getEngineForm().length>0) {
                updateEngineForm(saveBatchForm.getEngineForm(),saveBatchForm.getTenantId(),roleEntity.getId());
            }
            updateResource(saveBatchForm.getResource(),saveBatchForm.getTenantId(),moduleEntitys,roleEntity.getId());
            List<DictionaryTypeEntity> dictionaryTypeEntities = updateDictionary(saveBatchForm.getDictionary(),saveBatchForm.getTenantId());
            updateDictionarydata(saveBatchForm.getDictionarDatay(),saveBatchForm.getTenantId(),dictionaryTypeEntities);
            //菜单类型F_Type 3功能类型 new
            if(!ObjectUtils.isEmpty(saveBatchForm.getTenantId()) && !ObjectUtils.isEmpty(saveBatchForm.getModule())
                    && saveBatchForm.getModule().length>0) {
                updateDbLinkAndVisual(saveBatchForm.getModule(), saveBatchForm.getTenantId(), templatelMap);
            }
            //接口 new
            if(!ObjectUtils.isEmpty(saveBatchForm.getTenantId())) {
                updateDataInterFace(saveBatchForm.getTenantId());
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.error("权限报错:" + e.getMessage());
            throw new Exception("权限报错:" + e.getMessage());
        }
    }

    public void deleteAuthorizeEntity(String tenantId ,String objectId){
        List<String> ids = new ArrayList<>();
        //系统
        LambdaQueryWrapper<SystemEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(SystemEntity::getTenantId, tenantId);
        lambdaQueryWrapper.isNull(SystemEntity::getTemplateId);
        List<SystemEntity> systemEntities = systemService.getBaseMapper().selectList(lambdaQueryWrapper);
        List<String> sysIds = Optional.ofNullable(systemEntities).orElse(new ArrayList<>()).stream().map(SystemEntity::getId).collect(Collectors.toList());
        if (!CollectionUtil.isEmpty(sysIds)){
            ids.addAll(sysIds);
        }
        //ModuleEntity
        LambdaQueryWrapper<ModuleEntity> lambdaQueryWrapper2 = new LambdaQueryWrapper<>();
        lambdaQueryWrapper2.eq(ModuleEntity::getTenantId, tenantId);
        lambdaQueryWrapper2.isNull(ModuleEntity::getTemplateId);
        List<ModuleEntity> moduleForms = moduleService.getBaseMapper().selectList(lambdaQueryWrapper2);
        List<String> moduleIds = Optional.ofNullable(moduleForms).orElse(new ArrayList<>()).stream().map(ModuleEntity::getId).collect(Collectors.toList());
        if (!CollectionUtil.isEmpty(moduleIds)){
            ids.addAll(moduleIds);
        }
        //ModuleEntity
        LambdaQueryWrapper<ModuleDataAuthorizeSchemeEntity> lambdaQueryWrapper3 = new LambdaQueryWrapper<>();
        lambdaQueryWrapper3.eq(ModuleDataAuthorizeSchemeEntity::getTenantId, tenantId);
        lambdaQueryWrapper3.isNull(ModuleDataAuthorizeSchemeEntity::getTemplateId);
        List<ModuleDataAuthorizeSchemeEntity> moduleDataAuthorizeSchemeEntities = moduleDataAuthorizeSchemeService.getBaseMapper().selectList(lambdaQueryWrapper3);
        List<String> moduleDataAuthorizeSchemeIds = Optional.ofNullable(moduleDataAuthorizeSchemeEntities).orElse(new ArrayList<>()).stream().map(ModuleDataAuthorizeSchemeEntity::getId).collect(Collectors.toList());
        if (!CollectionUtil.isEmpty(moduleDataAuthorizeSchemeIds)){
            ids.addAll(moduleDataAuthorizeSchemeIds);
        }
        //FlowFormEntity
        LambdaQueryWrapper<FlowFormEntity> lambdaQueryWrapper4 = new LambdaQueryWrapper<>();
        lambdaQueryWrapper4.eq(FlowFormEntity::getTenantId, tenantId);
        lambdaQueryWrapper4.isNull(FlowFormEntity::getTemplateId);
        List<FlowFormEntity> flowFormEntities = flowFormService.getBaseMapper().selectList(lambdaQueryWrapper4);
        List<String> formIds =  Optional.ofNullable(flowFormEntities).orElse(new ArrayList<>()).stream().map(FlowFormEntity::getId).collect(Collectors.toList());
        if (!CollectionUtil.isEmpty(formIds)){
            ids.addAll(formIds);
        }
        //ModuleButtonEntity
        LambdaQueryWrapper<ModuleButtonEntity> lambdaQueryWrapper5 = new LambdaQueryWrapper<>();
        lambdaQueryWrapper5.eq(ModuleButtonEntity::getTenantId, tenantId);
        lambdaQueryWrapper5.isNull(ModuleButtonEntity::getTemplateId);
        List<ModuleButtonEntity> moduleButtonEntities = moduleButtonService.getBaseMapper().selectList(lambdaQueryWrapper5);
        List<String> moduleButtons =   Optional.ofNullable(moduleButtonEntities).orElse(new ArrayList<>()).stream().map(ModuleButtonEntity::getId).collect(Collectors.toList());
        if (!CollectionUtil.isEmpty(moduleButtons)){
            ids.addAll(moduleButtons);
        }

        //ModuleButtonEntity
        LambdaQueryWrapper<ModuleColumnEntity> lambdaQueryWrapper6 = new LambdaQueryWrapper<>();
        lambdaQueryWrapper6.eq(ModuleColumnEntity::getTenantId, tenantId);
        lambdaQueryWrapper6.isNull(ModuleColumnEntity::getTemplateId);
        List<ModuleColumnEntity> moduleColumns = moduleColumnService.getBaseMapper().selectList(lambdaQueryWrapper6);
        List<String> moduleColumnIds =    Optional.ofNullable(moduleColumns).orElse(new ArrayList<>()).stream().map(ModuleColumnEntity::getId).collect(Collectors.toList());
        if (!CollectionUtil.isEmpty(moduleColumnIds)){
            ids.addAll(moduleColumnIds);
        }

        //ModuleDataAuthorizeSchemeEntity
        LambdaQueryWrapper<ModuleDataAuthorizeSchemeEntity> lambdaQueryWrapper7 = new LambdaQueryWrapper<>();
        lambdaQueryWrapper7.eq(ModuleDataAuthorizeSchemeEntity::getTenantId, tenantId);
        lambdaQueryWrapper7.isNull(ModuleDataAuthorizeSchemeEntity::getTemplateId);
        List<ModuleDataAuthorizeSchemeEntity> moduleDataAuthorizeSchemeEntityList = moduleDataAuthorizeSchemeService.getBaseMapper().selectList(lambdaQueryWrapper7);
        List<String> moduleDataAuthorizeSchemeEntityIds =    Optional.ofNullable(moduleDataAuthorizeSchemeEntityList).orElse(new ArrayList<>()).stream().map(ModuleDataAuthorizeSchemeEntity::getId).collect(Collectors.toList());
        if (!CollectionUtil.isEmpty(moduleDataAuthorizeSchemeEntityIds)){
            ids.addAll(moduleDataAuthorizeSchemeEntityIds);
        }


        LambdaQueryWrapper<AuthorizeEntity> authorizeEntityQueryWrapper = new LambdaQueryWrapper<>();
        authorizeEntityQueryWrapper.eq(AuthorizeEntity::getTenantId,tenantId);
        authorizeEntityQueryWrapper.eq(AuthorizeEntity::getObjectId,String.valueOf(objectId));
        List<String> stringList = Arrays.asList("system", "button", "module", "column", "resource", "form", "engineForm");
        authorizeEntityQueryWrapper.in(AuthorizeEntity::getItemType,stringList);

        if (!CollectionUtil.isEmpty(ids)){
            authorizeEntityQueryWrapper.notIn(AuthorizeEntity::getItemId,ids);
        }
        authorizeService.getBaseMapper().delete(authorizeEntityQueryWrapper);

    }
    public void updateDataInterFace(String tenantId) {
        String categoryId = null;
        QueryWrapper<DictionaryTypeEntity> queryType = new QueryWrapper<>();
        queryType.lambda().eq(DictionaryTypeEntity::getFullName, "接口分类");
        queryType.lambda().isNull(DictionaryTypeEntity::getTenantId);
        List<DictionaryTypeEntity> dictionaryTypeList = dictionaryTypeService.list(queryType);
        if(dictionaryTypeList.size()>0){
            QueryWrapper<DictionaryDataEntity> queryData = new QueryWrapper<>();
            queryData.lambda().eq(DictionaryDataEntity::getFullName, "默认");
            queryData.lambda().eq(DictionaryDataEntity::getDictionaryTypeId, dictionaryTypeList.get(0).getId());
            List<DictionaryDataEntity> dictionaryDataList = dictionaryDataService.list(queryData);
            if(dictionaryDataList.size()>0){
                QueryWrapper<DictionaryDataEntity> queryWrapper = new QueryWrapper<>();
                queryWrapper.lambda().eq(DictionaryDataEntity::getTemplateId, dictionaryDataList.get(0).getId());
                queryWrapper.lambda().eq(DictionaryDataEntity::getTenantId, tenantId);
                List<DictionaryDataEntity> dictionaryData = dictionaryDataService.list(queryWrapper);
                if(dictionaryData.size()>0){
                    categoryId = dictionaryData.get(0).getId();
                }
            }
        }
        if(categoryId==null){
            return;
        }

        List<DataInterfaceEntity> dataInterfaceList = dataInterfaceService.getList();
        List<DataInterfaceEntity> adList = dataInterfaceList.stream().filter(v->ObjectUtils.isEmpty(v.getTenantId())).collect(Collectors.toList());
        List<DbLinkEntity> dbLinkList = dbLinkService.list();
        for (DataInterfaceEntity item: adList) {
            String dbLinkId = "0";
            if(!ObjectUtils.isEmpty(item.getDbLinkId()) && !item.getDbLinkId().equals("0")){
                List<DbLinkEntity> tenantDbList = dbLinkList.stream().filter(v->v.getTemplateId()!=null && v.getTemplateId().equals(item.getDbLinkId())
                        && v.getTenantId()!=null && v.getTenantId().equals(tenantId)).collect(Collectors.toList());
                List<DbLinkEntity> adminDbList = dbLinkList.stream().filter(v->v.getId().equals(item.getDbLinkId())).collect(Collectors.toList());
                DbLinkEntity dbLinkEntity = new DbLinkEntity();
                if(adminDbList.size()>0) {
                    DbLinkEntity bean = adminDbList.get(0);
                    BeanUtils.copyProperties(bean, dbLinkEntity);
                    dbLinkEntity.setTemplateId(bean.getId());
                    dbLinkEntity.setTenantId(tenantId);
                    dbLinkEntity.setEnabledMark(1);
                    dbLinkEntity.setDeleteMark(0);
                }
                if(tenantDbList.size()>0){ //已存在
                    if(!tenantDbList.get(0).getEnabledMark().equals(0) && !tenantDbList.get(0).getDeleteMark().equals(1)){
                        //并且未删除，不处理
                        dbLinkId = tenantDbList.get(0).getId();
                    }else{
                        if(adminDbList.size()>0) {
                            dbLinkId = tenantDbList.get(0).getId();
                            dbLinkEntity.setId(dbLinkId);
                            dbLinkService.updateById(dbLinkEntity);
                        }
                    }
                }else{
                    if(adminDbList.size()>0){
                        QueryWrapper<DbLinkEntity> queryWrapper = new QueryWrapper<>();
                        queryWrapper.lambda().eq(DbLinkEntity::getTenantId, tenantId);
                        queryWrapper.lambda().eq(DbLinkEntity::getTemplateId, dbLinkEntity.getTemplateId());
                        List<DbLinkEntity> list = dbLinkService.list(queryWrapper);
                        if(list.size()==0) {
                            dbLinkId = RandomUtil.uuId();
                            dbLinkEntity.setId(dbLinkId);
                            dbLinkService.save(dbLinkEntity);
                        }
                    }
                }
            }

            String id = item.getId();
            QueryWrapper<DataInterfaceEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().eq(DataInterfaceEntity::getTenantId, tenantId);
            queryWrapper.lambda().eq(DataInterfaceEntity::getTemplateId, id);
            List<DataInterfaceEntity> list = dataInterfaceService.list(queryWrapper);
            if(list.size()==0){
                item.setCategoryId(categoryId);
                item.setDbLinkId(dbLinkId);
                item.setId(RandomUtil.uuId());
                item.setTenantId(tenantId);
                item.setTemplateId(id);
                dataInterfaceService.save(item);
            }
        }
    }
    public void updateDbLinkAndVisual(String[] strings, String tenantId, Map<String,ModuleEntity> templatelMap) {
        List<VisualdevReleaseEntity> rList = visualdevReleaseService.list();
        List<VisualdevEntity> vList = visualdevService.list();
        List<DbLinkEntity> dbLinkList = dbLinkService.list();
        //有效的标记2
        updateDeleteMark(2, tenantId, rList, vList);
        //已选的菜单
        for (String id: strings) {
            ModuleEntity moduleModeltemplate = templatelMap.get(id);
            if (!ObjectUtils.isEmpty(moduleModeltemplate) && !ObjectUtils.isEmpty(moduleModeltemplate.getModuleId())
                    && moduleModeltemplate.getType().equals(3)){
                //DbLink
                String category = null; String dbLinkId = "0"; String visualId = "";
                List<VisualdevReleaseEntity> adminRList = rList.stream().filter(v->v.getId().equals(moduleModeltemplate.getModuleId())).collect(Collectors.toList());
                adminRList = adminRList.stream().filter(v->(v.getEnabledMark()==null || v.getEnabledMark()==1)
                        && (v.getDeleteMark()==null || v.getDeleteMark()==0)).collect(Collectors.toList());
                if(adminRList.size()>0){
                    if(!ObjectUtils.isEmpty(adminRList.get(0).getDbLinkId())){
                        List<VisualdevReleaseEntity> finalAdminRList = adminRList;
                        List<DbLinkEntity> tenantDbList = dbLinkList.stream().filter(v->v.getTemplateId()!=null && v.getTemplateId().equals(finalAdminRList.get(0).getDbLinkId())
                                && v.getTenantId()!=null && v.getTenantId().equals(tenantId)).collect(Collectors.toList());
                        List<DbLinkEntity> adminDbList = dbLinkList.stream().filter(v->v.getId().equals(finalAdminRList.get(0).getDbLinkId())).collect(Collectors.toList());
                        DbLinkEntity dbLinkEntity = new DbLinkEntity();
                        if(adminDbList.size()>0) {
                            DbLinkEntity bean = adminDbList.get(0);
                            BeanUtils.copyProperties(bean, dbLinkEntity);
                            dbLinkEntity.setTemplateId(bean.getId());
                            dbLinkEntity.setTenantId(tenantId);
                            dbLinkEntity.setEnabledMark(1);
                            dbLinkEntity.setDeleteMark(0);
                        }
                        if(tenantDbList.size()>0){ //已存在
                            if(tenantDbList.get(0).getEnabledMark()!=null&&!tenantDbList.get(0).getEnabledMark().equals(0) &&tenantDbList.get(0).getDeleteMark()!=null && !tenantDbList.get(0).getDeleteMark().equals(1)){
                                //并且未删除，不处理
                                dbLinkId = tenantDbList.get(0).getId();
                            }else{
                                if(adminDbList.size()>0) {
                                    dbLinkId = tenantDbList.get(0).getId();
                                    dbLinkEntity.setId(dbLinkId);
                                    dbLinkService.updateById(dbLinkEntity);
                                }
                            }
                        }else{
                            if(adminDbList.size()>0){
                                QueryWrapper<DbLinkEntity> queryWrapper = new QueryWrapper<>();
                                queryWrapper.lambda().eq(DbLinkEntity::getTenantId, tenantId);
                                queryWrapper.lambda().eq(DbLinkEntity::getTemplateId, dbLinkEntity.getTemplateId());
                                List<DbLinkEntity> list = dbLinkService.list(queryWrapper);
                                if(list.size()==0) {
                                    dbLinkId = RandomUtil.uuId();
                                    dbLinkEntity.setId(dbLinkId);
                                    dbLinkService.save(dbLinkEntity);
                                }
                            }
                        }
                    }

                    //VisualdevRelease
                    List<VisualdevReleaseEntity> tenantRList = rList.stream().filter(v->v.getTemplateId()!=null && v.getTemplateId().equals(moduleModeltemplate.getModuleId())
                            && v.getTenantId()!=null && v.getTenantId().equals(tenantId)).collect(Collectors.toList());
                    VisualdevReleaseEntity visualdevReleaseEntity = new VisualdevReleaseEntity();
                    if(adminRList.size()>0) {
                        VisualdevReleaseEntity bean = adminRList.get(0);
                        BeanUtils.copyProperties(bean, visualdevReleaseEntity);
                        visualdevReleaseEntity.setTemplateId(bean.getId());
                        visualdevReleaseEntity.setTenantId(tenantId);
                        visualdevReleaseEntity.setEnableFlow(0);
                        visualdevReleaseEntity.setFlowId(null);
                        visualdevReleaseEntity.setEnabledMark(1);
                        visualdevReleaseEntity.setDeleteMark(0);
                        visualdevReleaseEntity.setDbLinkId(dbLinkId);
                        if(!ObjectUtils.isEmpty(adminRList.get(0).getCategory())){
                            List<DictionaryDataEntity> dictList = dictionaryDataService.getListByTemplateId(adminRList.get(0).getCategory(), tenantId);
                            if(dictList.size()>0){
                                category = dictList.get(0).getId();
                            }
                        }
                        visualdevReleaseEntity.setCategory(category);
                        visualId = RandomUtil.uuId();
                        //Visualdev
                        updateVisualdev(vList, moduleModeltemplate, category, dbLinkId, visualId, tenantId);
                    }
                    if(tenantRList.size()>0){ //已存在
                        if(tenantRList.get(0).getEnabledMark()!=null && !tenantRList.get(0).getEnabledMark().equals(0) && tenantRList.get(0).getDeleteMark()!=null && !tenantRList.get(0).getDeleteMark().equals(1)){
                            //并且未删除，不处理
                            VisualdevReleaseEntity entity = new VisualdevReleaseEntity();
                            entity.setId(tenantRList.get(0).getId());
                            entity.setEnabledMark(1);
                            entity.setDeleteMark(0);
                            visualdevReleaseService.updateById(entity);
                        }else{
                            if(adminRList.size()>0) {
                                visualdevReleaseEntity.setId(tenantRList.get(0).getId());
                                visualdevReleaseService.updateById(visualdevReleaseEntity);
                            }
                        }
                        visualId = tenantRList.get(0).getId();
                    }else{
                        if(adminRList.size()>0){
                            QueryWrapper<VisualdevReleaseEntity> queryWrapper = new QueryWrapper<>();
                            queryWrapper.lambda().eq(VisualdevReleaseEntity::getTenantId, tenantId);
                            queryWrapper.lambda().eq(VisualdevReleaseEntity::getTemplateId, visualdevReleaseEntity.getTemplateId());
                            List<VisualdevReleaseEntity> list = visualdevReleaseService.list(queryWrapper);
                            if(list.size()==0) {
                                visualdevReleaseEntity.setId(visualId);
                                visualdevReleaseService.save(visualdevReleaseEntity);
                            }
                        }
                    }

                    List<ModuleEntity> moduleList = moduleService.getListByTemplateId(id, tenantId);
                    if(moduleList.size()>0){
                        ModuleEntity moduleEntity = moduleList.get(0);
                        moduleEntity.setModuleId(visualId);
                        String formData = moduleEntity.getPropertyJson();
                        if(!ObjectUtils.isEmpty(formData) && formData.contains("moduleId")){
                            JSONObject formDataObj = JSONUtil.parseObj(formData);
                            formDataObj.set("moduleId",visualId);
                            moduleEntity.setPropertyJson(formDataObj+"");
                        }
                        moduleService.updateById(moduleEntity);
                    }
                }

            }
        }
        //把未选的置为无效1
        updateDeleteMark(1, tenantId, rList, vList);
    }
    public void updateDeleteMark(int deleteMark, String tenantId, List<VisualdevReleaseEntity> rList, List<VisualdevEntity> vList) {
        if(deleteMark==2 || deleteMark==1) {
            List<VisualdevReleaseEntity> rListPro = new ArrayList<>();
            List<VisualdevEntity> vListPro = new ArrayList<>();
            if(deleteMark==2) { // 查有效的标记2
                if(!ObjectUtils.isEmpty(rList)) {
                    rListPro = rList.stream().filter(v -> v.getTemplateId() != null && v.getTenantId() != null
                            && v.getTenantId().equals(tenantId) && (v.getEnabledMark() == null || v.getEnabledMark() == 1)
                            && (v.getDeleteMark() == null || v.getDeleteMark() == 0)).collect(Collectors.toList());
                }

                if(!ObjectUtils.isEmpty(vList)) {
                    vListPro = vList.stream().filter(v->v.getTemplateId()!=null && v.getTenantId()!=null
                            && v.getTenantId().equals(tenantId) && (v.getEnabledMark()==null || v.getEnabledMark()==1)
                            && (v.getDeleteMark()==null || v.getDeleteMark()==0)).collect(Collectors.toList());
                }

            }else if(deleteMark==1) { // 查标记2的置为无效1
                if(!ObjectUtils.isEmpty(rList)) {
                    QueryWrapper<VisualdevReleaseEntity> rQueryWrapper = new QueryWrapper<>();
                    rQueryWrapper.lambda().isNotNull(VisualdevReleaseEntity::getTemplateId);
                    rQueryWrapper.lambda().eq(VisualdevReleaseEntity::getTenantId, tenantId);
                    rQueryWrapper.lambda().eq(VisualdevReleaseEntity::getDeleteMark, 2);
                    rListPro = visualdevReleaseService.list(rQueryWrapper);
                }

                if(!ObjectUtils.isEmpty(vList)) {
                    QueryWrapper<VisualdevEntity> vQueryWrapper = new QueryWrapper<>();
                    vQueryWrapper.lambda().isNotNull(VisualdevEntity::getTemplateId);
                    vQueryWrapper.lambda().eq(VisualdevEntity::getTenantId, tenantId);
                    vQueryWrapper.lambda().eq(VisualdevEntity::getDeleteMark, 2);
                    vListPro = visualdevService.list(vQueryWrapper);
                }

            }
            for(VisualdevReleaseEntity item: rListPro) {
                item.setDeleteMark(deleteMark);
                visualdevReleaseService.updateById(item);
            }
            for(VisualdevEntity item: vListPro) {
                item.setDeleteMark(deleteMark);
                visualdevService.updateById(item);
            }
        }
    }
    public void updateVisualdev(List<VisualdevEntity> vList, ModuleEntity moduleModeltemplate, String category, String dbLinkId,
                                String visualId, String tenantId) {
        //Visualdev
        List<VisualdevEntity> tenantVList = vList.stream().filter(v->v.getTemplateId()!=null && v.getTemplateId().equals(moduleModeltemplate.getModuleId())
                && v.getTenantId()!=null && v.getTenantId().equals(tenantId)).collect(Collectors.toList());
        List<VisualdevEntity> adminVList = vList.stream().filter(v->v.getId().equals(moduleModeltemplate.getModuleId())).collect(Collectors.toList());
        VisualdevEntity visualdevEntity = new VisualdevEntity();
        if(adminVList.size()>0) {
            VisualdevEntity bean = adminVList.get(0);
            BeanUtils.copyProperties(bean, visualdevEntity);
            visualdevEntity.setTemplateId(bean.getId());
            visualdevEntity.setTenantId(tenantId);
            visualdevEntity.setEnableFlow(0);
            visualdevEntity.setFlowId(null);
            visualdevEntity.setEnabledMark(1);
            visualdevEntity.setDeleteMark(0);
            visualdevEntity.setDbLinkId(dbLinkId);
            visualdevEntity.setCategory(category);
        }
        if(tenantVList.size()>0){ //已存在
            if(tenantVList.get(0).getEnabledMark()!=null && !tenantVList.get(0).getEnabledMark().equals(0) && tenantVList.get(0).getDeleteMark()!=null && !tenantVList.get(0).getDeleteMark().equals(1)){
                //并且未删除，不处理
                VisualdevEntity entity = new VisualdevEntity();
                entity.setId(tenantVList.get(0).getId());
                entity.setEnabledMark(1);
                entity.setDeleteMark(0);
                visualdevService.updateById(entity);
            }else{
                if(adminVList.size()>0) {
                    visualdevEntity.setId(tenantVList.get(0).getId());
                    visualdevService.updateById(visualdevEntity);
                }
            }
        }else{
            if(adminVList.size()>0){
                QueryWrapper<VisualdevEntity> queryWrapper = new QueryWrapper<>();
                queryWrapper.lambda().eq(VisualdevEntity::getTenantId, tenantId);
                queryWrapper.lambda().eq(VisualdevEntity::getTemplateId, visualdevEntity.getTemplateId());
                List<VisualdevEntity> list = visualdevService.list(queryWrapper);
                if(list.size()==0) {
                    visualdevEntity.setId(visualId);
                    visualdevService.save(visualdevEntity);
                }
            }
        }
    }

    public void updateButton(String[] strings,String tenantId,List<ModuleEntity> moduleEntitys,String roleId) {
        Map<String ,String> stringMap = moduleEntitys.stream().collect(Collectors.toMap(ModuleEntity::getTemplateId,ModuleEntity::getId));
        LambdaQueryWrapper<ModuleButtonEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        List<ModuleButtonEntity> moduleButtons = moduleButtonService.getBaseMapper().selectList(lambdaQueryWrapper);
        List<ModuleButtonEntity> templateList = Optional.ofNullable(moduleButtons).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):
                        (tenantId.equals(a.getTenantId()) || ObjectUtils.isEmpty(a.getTenantId())))
                        && (ObjectUtils.isEmpty(a.getEnabledMark()) || "1".equals(a.getEnabledMark()+""))
                        && ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
        List<ModuleButtonEntity> tenantList = Optional.ofNullable(moduleButtons).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):tenantId.equals(a.getTenantId()))
                        && (ObjectUtils.isEmpty(a.getEnabledMark()) || "1".equals(a.getEnabledMark()+""))
                        && !ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
        Map<String,ModuleButtonEntity> modelMap = tenantList.stream().collect(Collectors.toMap(ModuleButtonEntity::getTemplateId,ModuleButtonEntity->ModuleButtonEntity));
        Map<String,ModuleButtonEntity> templatelMap = templateList.stream().collect(Collectors.toMap(ModuleButtonEntity::getId,ModuleButtonEntity->ModuleButtonEntity));
        baseMapper.updateByTenant("base_modulebutton",tenantId);
        List<ModuleButtonEntity> saveOrUpdates = new ArrayList<>();
        List<AuthorizeEntity> saveOrUpdateAuthorizeEntitys = new ArrayList<>();

        for (String id : strings) {
            ModuleButtonEntity buttonModelTenant = modelMap.get(id);
            if (buttonModelTenant==null){
                ModuleButtonEntity buttonModeltemplate = templatelMap.get(id);
                if (buttonModeltemplate!=null){
                    ModuleButtonEntity buttonModel = new ModuleButtonEntity();
                    BeanUtils.copyProperties(buttonModeltemplate,buttonModel);
                    buttonModel.setId(RandomUtil.uuId());
                    buttonModel.setTenantId(tenantId);
                    buttonModel.setTemplateId(buttonModeltemplate.getId());
                    buttonModel.setDeleteMark(0);
                    buttonModel.setModuleId(stringMap.get(buttonModel.getModuleId()));
                    saveOrUpdates.add(buttonModel);

                    AuthorizeEntity authorizeEntity = new AuthorizeEntity();
                    authorizeEntity.setItemId(buttonModel.getId());
                    authorizeEntity.setItemType("button");
                    authorizeEntity.setObjectType("Role");
                    authorizeEntity.setObjectId(roleId);
                    authorizeEntity.setTenantId(tenantId);
                    authorizeEntity.setCreatorTime(new Date());
                    authorizeEntity.setId(RandomUtil.uuId());
                    authorizeEntity.setSortCode(0l);
                    saveOrUpdateAuthorizeEntitys.add(authorizeEntity);
                }
            }else {
                buttonModelTenant.setDeleteMark(0);
//                baseMapper.updateDeleteMarkByTenant("base_modulebutton",buttonModelTenant.getId());
                buttonModelTenant.setModuleId(stringMap.get(buttonModelTenant.getModuleId()));
                saveOrUpdates.add(buttonModelTenant);

                AuthorizeEntity authorizeEntity = new AuthorizeEntity();
                authorizeEntity.setItemId(buttonModelTenant.getId());
                authorizeEntity.setItemType("button");
                authorizeEntity.setObjectType("Role");
                authorizeEntity.setObjectId(roleId);
                authorizeEntity.setTenantId(tenantId);
                authorizeEntity.setCreatorTime(new Date());
                authorizeEntity.setId(RandomUtil.uuId());
                authorizeEntity.setSortCode(0l);
                saveOrUpdateAuthorizeEntitys.add(authorizeEntity);
            }
        }
        if (CollectionUtil.isNotEmpty(saveOrUpdates)){
            moduleButtonService.saveOrUpdateBatch(saveOrUpdates);
        }

        if (CollectionUtil.isNotEmpty(saveOrUpdateAuthorizeEntitys)){
            authorizeService.saveOrUpdateBatch(saveOrUpdateAuthorizeEntitys);
        }

    }
    public List<ModuleEntity> updateModule(String[] strings, String tenantId, String roleId, Map<String ,String> stringMap,
                                           Map<String,ModuleEntity> modelMap, Map<String,ModuleEntity> templatelMap) {

        baseMapper.updateByTenant("base_module",tenantId);
        List<ModuleEntity> saveOrUpdates = new ArrayList<>();
        List<AuthorizeEntity> saveOrUpdateAuthorizeEntitys = new ArrayList<>();

//        List<ModuleEntity> updateModuleModels = new ArrayList<>();
        for (String id : strings) {
            ModuleEntity moduleModelTenant = modelMap.get(id);
            if (moduleModelTenant==null){
                ModuleEntity moduleModeltemplate = templatelMap.get(id);
                if (moduleModeltemplate!=null){
                    ModuleEntity moduleModel = new ModuleEntity();
                    BeanUtils.copyProperties(moduleModeltemplate,moduleModel);
                    moduleModel.setId(RandomUtil.uuId());
                    moduleModel.setTenantId(tenantId);
                    moduleModel.setTemplateId(moduleModeltemplate.getId());
                    moduleModel.setDeleteMark(0);
                    moduleModel.setSystemId(stringMap.get(moduleModel.getSystemId()));
                    saveOrUpdates.add(moduleModel);

                    AuthorizeEntity authorizeEntity = new AuthorizeEntity();
                    authorizeEntity.setItemId(moduleModel.getId());
                    authorizeEntity.setItemType("module");
                    authorizeEntity.setObjectType("Role");
                    authorizeEntity.setObjectId(roleId);
                    authorizeEntity.setTenantId(tenantId);
                    authorizeEntity.setCreatorTime(new Date());
                    authorizeEntity.setId(RandomUtil.uuId());
                    authorizeEntity.setSortCode(0l);
                    saveOrUpdateAuthorizeEntitys.add(authorizeEntity);
                }
            }else {
                ModuleEntity moduleModeltemplate = templatelMap.get(id);
                if (moduleModeltemplate.getParentId().equals("-1")){
                    moduleModelTenant.setParentId("-1");
                }else {
                    ModuleEntity moduleModeltemplateV2 =  templatelMap.get(moduleModeltemplate.getParentId());
                    if (moduleModeltemplateV2==null){
                        moduleModelTenant.setParentId("-1");
                    }else {
                        ModuleEntity moduleEntity = modelMap.get(moduleModeltemplateV2.getId());
                        moduleModelTenant.setParentId(moduleEntity!=null?moduleEntity.getId():"");
                    }

                }
                moduleModelTenant.setDeleteMark(0);
                moduleModelTenant.setSystemId(stringMap.get(moduleModelTenant.getSystemId()));
                saveOrUpdates.add(moduleModelTenant);

                AuthorizeEntity authorizeEntity = new AuthorizeEntity();
                authorizeEntity.setItemId(moduleModelTenant.getId());
                authorizeEntity.setItemType("module");
                authorizeEntity.setObjectType("Role");
                authorizeEntity.setObjectId(roleId);
                authorizeEntity.setTenantId(tenantId);
                authorizeEntity.setCreatorTime(new Date());
                authorizeEntity.setId(RandomUtil.uuId());
                authorizeEntity.setSortCode(0l);
                saveOrUpdateAuthorizeEntitys.add(authorizeEntity);
            }
        }

        Map<String ,String> stringMap2 = saveOrUpdates.stream().collect(Collectors.toMap(ModuleEntity::getTemplateId,ModuleEntity::getId));
        for (ModuleEntity moduleEntity:saveOrUpdates) {
            if (moduleEntity.getParentId().equals("-1")){
                moduleEntity.setParentId("-1");
            }else {
                String str = stringMap2.get(moduleEntity.getParentId());
                moduleEntity.setParentId(str);
            }
        }

        if (CollectionUtil.isNotEmpty(saveOrUpdates)){
            moduleService.saveOrUpdateBatch(saveOrUpdates);
        }

        if (CollectionUtil.isNotEmpty(saveOrUpdateAuthorizeEntitys)){
            authorizeService.saveOrUpdateBatch(saveOrUpdateAuthorizeEntitys);
        }

        return saveOrUpdates;

    }
    public void updateColumn(String[] strings,String tenantId,List<ModuleEntity> moduleEntitys,String roleId) {
        Map<String ,String> stringMap = moduleEntitys.stream().collect(Collectors.toMap(ModuleEntity::getTemplateId,ModuleEntity::getId));

        LambdaQueryWrapper<ModuleColumnEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        List<ModuleColumnEntity> moduleColumns = moduleColumnService.getBaseMapper().selectList(lambdaQueryWrapper);

        List<ModuleColumnEntity> templateList = Optional.ofNullable(moduleColumns).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):
                        (tenantId.equals(a.getTenantId()) || ObjectUtils.isEmpty(a.getTenantId())))
                        && (ObjectUtils.isEmpty(a.getEnabledMark()) || "1".equals(a.getEnabledMark()+""))
                        && ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
        List<ModuleColumnEntity> tenantList = Optional.ofNullable(moduleColumns).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):tenantId.equals(a.getTenantId()))
                        && (ObjectUtils.isEmpty(a.getEnabledMark()) || "1".equals(a.getEnabledMark()+""))
                        && !ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
        Map<String,ModuleColumnEntity> modelMap = tenantList.stream().collect(Collectors.toMap(ModuleColumnEntity::getTemplateId,ModuleColumnEntity->ModuleColumnEntity));
        Map<String,ModuleColumnEntity> templatelMap = templateList.stream().collect(Collectors.toMap(ModuleColumnEntity::getId,ModuleColumnEntity->ModuleColumnEntity));
        baseMapper.updateByTenant("base_modulecolumn",tenantId);
//        List<ModuleColumnEntity> newModuleModels = new ArrayList<>();
        List<ModuleColumnEntity> saveOrUpdates = new ArrayList<>();
        List<AuthorizeEntity> saveOrUpdateAuthorizeEntitys = new ArrayList<>();

        for (String id : strings) {
            ModuleColumnEntity modellTenant = modelMap.get(id);
            if (modellTenant==null){
                ModuleColumnEntity modeltemplate = templatelMap.get(id);
                if (modeltemplate!=null){
                    ModuleColumnEntity columnModel = new ModuleColumnEntity();
                    BeanUtils.copyProperties(modeltemplate,columnModel);
                    columnModel.setId(RandomUtil.uuId());
                    columnModel.setTenantId(tenantId);
                    columnModel.setTemplateId(modeltemplate.getId());
                    columnModel.setDeleteMark(0);
                    columnModel.setModuleId(stringMap.get(columnModel.getModuleId()));
                    saveOrUpdates.add(columnModel);

                    AuthorizeEntity authorizeEntity = new AuthorizeEntity();
                    authorizeEntity.setItemId(columnModel.getId());
                    authorizeEntity.setItemType("column");
                    authorizeEntity.setObjectType("Role");
                    authorizeEntity.setObjectId(roleId);
                    authorizeEntity.setTenantId(tenantId);
                    authorizeEntity.setCreatorTime(new Date());
                    authorizeEntity.setId(RandomUtil.uuId());
                    authorizeEntity.setSortCode(0l);
                    saveOrUpdateAuthorizeEntitys.add(authorizeEntity);
                }
            }else {
                modellTenant.setDeleteMark(0);
                modellTenant.setModuleId(stringMap.get(modellTenant.getModuleId()));
                saveOrUpdates.add(modellTenant);

                AuthorizeEntity authorizeEntity = new AuthorizeEntity();
                authorizeEntity.setItemId(modellTenant.getId());
                authorizeEntity.setItemType("column");
                authorizeEntity.setObjectType("Role");
                authorizeEntity.setObjectId(roleId);
                authorizeEntity.setTenantId(tenantId);
                authorizeEntity.setCreatorTime(new Date());
                authorizeEntity.setId(RandomUtil.uuId());
                authorizeEntity.setSortCode(0l);
                saveOrUpdateAuthorizeEntitys.add(authorizeEntity);
            }
        }
        if (CollectionUtil.isNotEmpty(saveOrUpdates)){
            moduleColumnService.saveOrUpdateBatch(saveOrUpdates);
        }

        if (CollectionUtil.isNotEmpty(saveOrUpdateAuthorizeEntitys)){
            authorizeService.saveOrUpdateBatch(saveOrUpdateAuthorizeEntitys);
        }
    }
    public void updateResource(String[] strings,String tenantId,List<ModuleEntity> moduleEntitys,String roleId) {
        Map<String ,String> stringMap = moduleEntitys.stream().collect(Collectors.toMap(ModuleEntity::getTemplateId,ModuleEntity::getId));

        LambdaQueryWrapper<ModuleDataAuthorizeSchemeEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        List<ModuleDataAuthorizeSchemeEntity> modules = moduleDataAuthorizeSchemeService.getBaseMapper().selectList(lambdaQueryWrapper);
        List<ModuleDataAuthorizeSchemeEntity> templateList = Optional.ofNullable(modules).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):
                        (tenantId.equals(a.getTenantId()) || ObjectUtils.isEmpty(a.getTenantId())))
                        && (ObjectUtils.isEmpty(a.getEnabledMark()) || "1".equals(a.getEnabledMark()+""))
                        && ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
        List<ModuleDataAuthorizeSchemeEntity> tenantList = Optional.ofNullable(modules).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):tenantId.equals(a.getTenantId()))
                        && (ObjectUtils.isEmpty(a.getEnabledMark()) || "1".equals(a.getEnabledMark()+""))
                        && !ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
        Map<String,ModuleDataAuthorizeSchemeEntity> modelMap = tenantList.stream().collect(Collectors.toMap(ModuleDataAuthorizeSchemeEntity::getTemplateId,ModuleDataAuthorizeSchemeEntity->ModuleDataAuthorizeSchemeEntity));
        Map<String,ModuleDataAuthorizeSchemeEntity> templatelMap = templateList.stream().collect(Collectors.toMap(ModuleDataAuthorizeSchemeEntity::getId,ModuleDataAuthorizeSchemeEntity->ModuleDataAuthorizeSchemeEntity));

        baseMapper.updateByTenant("base_moduledataauthorizescheme",tenantId);
        List<ModuleDataAuthorizeSchemeEntity> saveOrUpdates = new ArrayList<>();
        List<AuthorizeEntity> saveOrUpdateAuthorizeEntitys = new ArrayList<>();
        for (String id : strings) {
            ModuleDataAuthorizeSchemeEntity resourceModelTenant = modelMap.get(id);
            if (resourceModelTenant==null){
                ModuleDataAuthorizeSchemeEntity resourceModeltemplate = templatelMap.get(id);
                if (resourceModeltemplate!=null){
                    ModuleDataAuthorizeSchemeEntity resourceModel = new ModuleDataAuthorizeSchemeEntity();
                    BeanUtils.copyProperties(resourceModeltemplate,resourceModel);
                    resourceModel.setId(RandomUtil.uuId());
                    resourceModel.setTenantId(tenantId);
                    resourceModel.setTemplateId(resourceModeltemplate.getId());
                    resourceModel.setDeleteMark(0);
                    resourceModel.setModuleId(stringMap.get(resourceModel.getModuleId()));
                    saveOrUpdates.add(resourceModel);

                    AuthorizeEntity authorizeEntity = new AuthorizeEntity();
                    authorizeEntity.setItemId(resourceModel.getId());
                    authorizeEntity.setItemType("resource");
                    authorizeEntity.setObjectType("Role");
                    authorizeEntity.setObjectId(roleId);
                    authorizeEntity.setTenantId(tenantId);
                    authorizeEntity.setCreatorTime(new Date());
                    authorizeEntity.setId(RandomUtil.uuId());
                    authorizeEntity.setSortCode(0l);
                    saveOrUpdateAuthorizeEntitys.add(authorizeEntity);
                }
            }else {
                resourceModelTenant.setDeleteMark(0);
                resourceModelTenant.setModuleId(stringMap.get(resourceModelTenant.getModuleId()));
//                baseMapper.updateDeleteMarkByTenant("base_moduledataauthorizescheme",resourceModelTenant.getId());
                saveOrUpdates.add(resourceModelTenant);

                AuthorizeEntity authorizeEntity = new AuthorizeEntity();
                authorizeEntity.setItemId(resourceModelTenant.getId());
                authorizeEntity.setItemType("resource");
                authorizeEntity.setObjectType("Role");
                authorizeEntity.setObjectId(roleId);
                authorizeEntity.setTenantId(tenantId);
                authorizeEntity.setCreatorTime(new Date());
                authorizeEntity.setId(RandomUtil.uuId());
                authorizeEntity.setSortCode(0l);
                saveOrUpdateAuthorizeEntitys.add(authorizeEntity);
            }
        }
        if (CollectionUtil.isNotEmpty(saveOrUpdates)){
            moduleDataAuthorizeSchemeService.saveOrUpdateBatch(saveOrUpdates);
        }

        if (CollectionUtil.isNotEmpty(saveOrUpdateAuthorizeEntitys)){
            authorizeService.saveOrUpdateBatch(saveOrUpdateAuthorizeEntitys);
        }
    }
    public void updateForm(String[] strings,String tenantId,List<ModuleEntity> moduleEntitys,String roleId) {
        Map<String ,String> stringMap = moduleEntitys.stream().collect(Collectors.toMap(ModuleEntity::getTemplateId,ModuleEntity::getId));

        LambdaQueryWrapper<ModuleFormEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        List<ModuleFormEntity> moduleForms = moduleFormService.getBaseMapper().selectList(lambdaQueryWrapper);
        List<ModuleFormEntity> templateList = Optional.ofNullable(moduleForms).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):
                        (tenantId.equals(a.getTenantId()) || ObjectUtils.isEmpty(a.getTenantId())))
                        && (ObjectUtils.isEmpty(a.getEnabledMark()) || "1".equals(a.getEnabledMark()+""))
                        && ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
        List<ModuleFormEntity> tenantList = Optional.ofNullable(moduleForms).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):tenantId.equals(a.getTenantId()))
                        && (ObjectUtils.isEmpty(a.getEnabledMark()) || "1".equals(a.getEnabledMark()+""))
                        && !ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
        Map<String,ModuleFormEntity> modelMap = tenantList.stream().collect(Collectors.toMap(ModuleFormEntity::getTemplateId,ModuleFormEntity->ModuleFormEntity));
        Map<String,ModuleFormEntity> templatelMap = templateList.stream().collect(Collectors.toMap(ModuleFormEntity::getId,ModuleFormEntity->ModuleFormEntity));
        baseMapper.updateByTenant("base_moduleform",tenantId);
        List<ModuleFormEntity> saveOrUpdates = new ArrayList<>();
        List<AuthorizeEntity> saveOrUpdateAuthorizeEntitys = new ArrayList<>();
        for (String id : strings) {
            ModuleFormEntity moduleTenant = modelMap.get(id);
            if (moduleTenant==null){
                ModuleFormEntity moduletemplate = templatelMap.get(id);
                if (moduletemplate!=null){
                    ModuleFormEntity moduleModel = new ModuleFormEntity();
                    BeanUtils.copyProperties(moduletemplate,moduleModel);
                    moduleModel.setId(RandomUtil.uuId());
                    moduleModel.setTenantId(tenantId);
                    moduleModel.setTemplateId(moduletemplate.getId());
                    moduleModel.setDeleteMark(0);
                    moduleModel.setModuleId(stringMap.get(moduleModel.getModuleId()));
                    saveOrUpdates.add(moduleModel);

                    AuthorizeEntity authorizeEntity = new AuthorizeEntity();
                    authorizeEntity.setItemId(moduleModel.getId());
                    authorizeEntity.setItemType("form");
                    authorizeEntity.setObjectType("Role");
                    authorizeEntity.setObjectId(roleId);
                    authorizeEntity.setTenantId(tenantId);
                    authorizeEntity.setCreatorTime(new Date());
                    authorizeEntity.setId(RandomUtil.uuId());
                    authorizeEntity.setSortCode(0l);
                    saveOrUpdateAuthorizeEntitys.add(authorizeEntity);
                }
            }else {
                moduleTenant.setDeleteMark(0);
                moduleTenant.setModuleId(stringMap.get(moduleTenant.getModuleId()));
                saveOrUpdates.add(moduleTenant);

                AuthorizeEntity authorizeEntity = new AuthorizeEntity();
                authorizeEntity.setItemId(moduleTenant.getId());
                authorizeEntity.setItemType("form");
                authorizeEntity.setObjectType("Role");
                authorizeEntity.setObjectId(roleId);
                authorizeEntity.setTenantId(tenantId);
                authorizeEntity.setCreatorTime(new Date());
                authorizeEntity.setId(RandomUtil.uuId());
                authorizeEntity.setSortCode(0l);
                saveOrUpdateAuthorizeEntitys.add(authorizeEntity);
            }
        }
        if (CollectionUtil.isNotEmpty(saveOrUpdates)){
            moduleFormService.saveOrUpdateBatch(saveOrUpdates);
        }

        if (CollectionUtil.isNotEmpty(saveOrUpdateAuthorizeEntitys)){
            authorizeService.saveOrUpdateBatch(saveOrUpdateAuthorizeEntitys);
        }
    }
    public void updateEngineForm(String[] strings,String tenantId,String roleId) {

        LambdaQueryWrapper<FlowFormEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        List<FlowFormEntity> moduleEngineForm = flowFormService.getBaseMapper().selectList(lambdaQueryWrapper);
        List<FlowFormEntity> templateList = Optional.ofNullable(moduleEngineForm).orElse(new ArrayList<>()).stream()
                .filter(a->ObjectUtils.isEmpty(a.getTenantId())
                        && (ObjectUtils.isEmpty(a.getEnabledMark()) || "1".equals(a.getEnabledMark()+""))
                        && ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
        List<FlowFormEntity> tenantList = Optional.ofNullable(moduleEngineForm).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):tenantId.equals(a.getTenantId()))
                        && (ObjectUtils.isEmpty(a.getEnabledMark()) || "1".equals(a.getEnabledMark()+""))
                        && !ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
        Map<String,FlowFormEntity> tenantMap = tenantList.stream().collect(Collectors.toMap(FlowFormEntity::getTemplateId,FlowFormEntity->FlowFormEntity));
        Map<String,FlowFormEntity> templatelMap = templateList.stream().collect(Collectors.toMap(FlowFormEntity::getId,FlowFormEntity->FlowFormEntity));
        baseMapper.updateByTenant("flow_engineform",tenantId);

        List<FlowFormEntity> saveOrUpdates = new ArrayList<>();
        List<AuthorizeEntity> saveOrUpdateAuthorizeEntitys = new ArrayList<>();
        List<DbLinkEntity> dbLinkList = dbLinkService.list();

        updateDeleteMark(2, tenantId, null, null);

        for (String id: strings) {
            String dbLinkId = "0"; String category = null;
            FlowFormEntity tenantEntity = tenantMap.get(id);
            if (tenantEntity==null){
                FlowFormEntity moduletemplate = templatelMap.get(id);
                if (moduletemplate!=null){
                    FlowFormEntity model = new FlowFormEntity();
                    BeanUtils.copyProperties(moduletemplate,model);
                    model.setId(RandomUtil.uuId());
                    model.setTenantId(tenantId);
                    model.setTemplateId(moduletemplate.getId());
                    model.setDeleteMark(0);
                    model.setFlowId(null);
                    if(!ObjectUtils.isEmpty(moduletemplate.getDbLinkId()) && !moduletemplate.getDbLinkId().equals(0)){
                        List<DbLinkEntity> dbList = dbLinkList.stream().filter(v->v.getTemplateId()!=null && v.getTemplateId().equals(moduletemplate.getDbLinkId())
                        && v.getTenantId()!=null && v.getTenantId().equals(tenantId)).collect(Collectors.toList());
                        if(dbList.size()>0){ // 已存在
                            if(!dbList.get(0).getEnabledMark().equals(0) && !dbList.get(0).getDeleteMark().equals(1)){ //并且未删除，不处理
                                dbLinkId = dbList.get(0).getId();
                            }else{
                                List<DbLinkEntity> adList = dbLinkList.stream().filter(v->v.getId().equals(moduletemplate.getDbLinkId())).collect(Collectors.toList());
                                if(adList.size()>0){
                                    DbLinkEntity bean = adList.get(0);
                                    bean.setId(dbList.get(0).getId());
                                    bean.setTenantId(tenantId);
                                    bean.setTemplateId(adList.get(0).getId());
                                    bean.setEnabledMark(1);
                                    bean.setDeleteMark(0);
                                    dbLinkService.updateById(bean);
                                    dbLinkId = bean.getId();
                                }
                            }
                        }else{
                            List<DbLinkEntity> adList = dbLinkList.stream().filter(v->v.getId().equals(moduletemplate.getDbLinkId())).collect(Collectors.toList());
                            if(adList.size()>0){
                                DbLinkEntity bean = adList.get(0);
                                bean.setId(RandomUtil.uuId());
                                bean.setTenantId(tenantId);
                                bean.setTemplateId(adList.get(0).getId());
                                bean.setEnabledMark(1);
                                bean.setDeleteMark(0);
                                dbLinkService.save(bean);
                                dbLinkId = bean.getId();
                            }
                        }
                    }

                    if(!ObjectUtils.isEmpty(moduletemplate.getCategory())){
                        List<DictionaryDataEntity> dictList = dictionaryDataService.getListByTemplateId(moduletemplate.getCategory(), tenantId);
                        if(dictList.size()>0){
                            category = dictList.get(0).getId();
                        }
                    }
                    model.setCategory(category);
                    model.setDbLinkId(dbLinkId);

                    saveOrUpdates.add(model);

                    AuthorizeEntity authorizeEntity = new AuthorizeEntity();
                    authorizeEntity.setItemId(model.getId());
                    authorizeEntity.setItemType("engineForm");
                    authorizeEntity.setObjectType("Role");
                    authorizeEntity.setObjectId(roleId);
                    authorizeEntity.setTenantId(tenantId);
                    authorizeEntity.setCreatorTime(new Date());
                    authorizeEntity.setId(RandomUtil.uuId());
                    authorizeEntity.setSortCode(0l);
                    saveOrUpdateAuthorizeEntitys.add(authorizeEntity);
                }
            }else {
                tenantEntity.setDeleteMark(0);
                tenantEntity.setFlowId(null);
                saveOrUpdates.add(tenantEntity);

                AuthorizeEntity authorizeEntity = new AuthorizeEntity();
                authorizeEntity.setItemId(tenantEntity.getId());
                authorizeEntity.setItemType("engineForm");
                authorizeEntity.setObjectType("Role");
                authorizeEntity.setObjectId(roleId);
                authorizeEntity.setTenantId(tenantId);
                authorizeEntity.setCreatorTime(new Date());
                authorizeEntity.setId(RandomUtil.uuId());
                authorizeEntity.setSortCode(0l);
                saveOrUpdateAuthorizeEntitys.add(authorizeEntity);
            }
        }

        updateDeleteMark(1, tenantId, null, null);

        if (CollectionUtil.isNotEmpty(saveOrUpdates)){
            flowFormService.saveOrUpdateBatch(saveOrUpdates);
        }

        if (CollectionUtil.isNotEmpty(saveOrUpdateAuthorizeEntitys)){
            authorizeService.saveOrUpdateBatch(saveOrUpdateAuthorizeEntitys);
        }
    }
    public List<SystemEntity> updateSystemIds( String[] strings, String tenantId, String roleId) {
        LambdaQueryWrapper<SystemEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        List<SystemEntity> moduleForms = systemService.getBaseMapper().selectList(lambdaQueryWrapper);
        List<SystemEntity> templateList = Optional.ofNullable(moduleForms).orElse(new ArrayList<>()).stream()
                .filter(a->ObjectUtils.isEmpty(a.getTenantId())
                        && (ObjectUtils.isEmpty(a.getEnabledMark()) || "1".equals(a.getEnabledMark()+""))
                        && ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
        List<SystemEntity> tenantList = Optional.ofNullable(moduleForms).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):tenantId.equals(a.getTenantId()))
                        && (ObjectUtils.isEmpty(a.getEnabledMark()) || "1".equals(a.getEnabledMark()+""))
                        && !ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
        Map<String,SystemEntity> modelMap = tenantList.stream().collect(Collectors.toMap(SystemEntity::getTemplateId,SystemEntity->SystemEntity));
        Map<String,SystemEntity> templatelMap = templateList.stream().collect(Collectors.toMap(SystemEntity::getId,SystemEntity->SystemEntity));
        baseMapper.updateByTenant("base_system",tenantId);
//        List<SystemEntity> newSystemBaeModels = new ArrayList<>();
        List<SystemEntity> saveOrUpdates = new ArrayList<>();
        List<AuthorizeEntity> saveOrUpdateAuthorizeEntitys = new ArrayList<>();

        for (String id : strings) {
            SystemEntity systemBaeModelTenant = modelMap.get(id);
            if (systemBaeModelTenant==null){
                SystemEntity systemBaeModelTemplate = templatelMap.get(id);
                if (systemBaeModelTemplate!=null){
                    SystemEntity systemModel = new SystemEntity();
                    BeanUtils.copyProperties(systemBaeModelTemplate,systemModel);
                    systemModel.setId(RandomUtil.uuId());
                    systemModel.setTenantId(tenantId);
                    systemModel.setTemplateId(systemBaeModelTemplate.getId());
                    systemModel.setDeleteMark(0);
                    systemModel.setEnabledMark(1);
                    saveOrUpdates.add(systemModel);
                    //关联表
                    AuthorizeEntity authorizeEntity = new AuthorizeEntity();
                    authorizeEntity.setItemId(systemModel.getId());
                    authorizeEntity.setItemType("system");
                    authorizeEntity.setObjectType("Role");
                    authorizeEntity.setObjectId(roleId);
                    authorizeEntity.setTenantId(tenantId);
                    authorizeEntity.setCreatorTime(new Date());
                    authorizeEntity.setSortCode(0l);
                    authorizeEntity.setId(RandomUtil.uuId());
                    saveOrUpdateAuthorizeEntitys.add(authorizeEntity);
                }
            }else {
                systemBaeModelTenant.setDeleteMark(0);
                saveOrUpdates.add(systemBaeModelTenant);

                AuthorizeEntity authorizeEntity = new AuthorizeEntity();
                authorizeEntity.setItemId(systemBaeModelTenant.getId());
                authorizeEntity.setItemType("system");
                authorizeEntity.setObjectType("Role");
                authorizeEntity.setObjectId(roleId);
                authorizeEntity.setTenantId(tenantId);
                authorizeEntity.setSortCode(0l);
                authorizeEntity.setCreatorTime(new Date());
                authorizeEntity.setId(RandomUtil.uuId());
                saveOrUpdateAuthorizeEntitys.add(authorizeEntity);
            }
        }
        if (CollectionUtil.isNotEmpty(saveOrUpdates)){
            systemService.saveOrUpdateBatch(saveOrUpdates);
        }
        if (CollectionUtil.isNotEmpty(saveOrUpdateAuthorizeEntitys)){
            authorizeService.saveOrUpdateBatch(saveOrUpdateAuthorizeEntitys);
        }

        return saveOrUpdates;
    }
    public List<DictionaryTypeEntity> updateDictionary( String[] strings, String tenantId) {
        LambdaQueryWrapper<DictionaryTypeEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        List<DictionaryTypeEntity> modules = dictionaryTypeService.getBaseMapper().selectList(lambdaQueryWrapper);
        List<DictionaryTypeEntity> templateList = Optional.ofNullable(modules).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):
                        (tenantId.equals(a.getTenantId()) || ObjectUtils.isEmpty(a.getTenantId())))
                        && ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
        List<DictionaryTypeEntity> tenantList = Optional.ofNullable(modules).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):tenantId.equals(a.getTenantId()))
                        && !ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
        Map<String,DictionaryTypeEntity> modelMap = tenantList.stream().collect(Collectors.toMap(DictionaryTypeEntity::getTemplateId,DictionaryTypeEntity->DictionaryTypeEntity));
        Map<String,DictionaryTypeEntity> templatelMap = templateList.stream().collect(Collectors.toMap(DictionaryTypeEntity::getId,DictionaryTypeEntity->DictionaryTypeEntity));
        baseMapper.updateByTenant("base_dictionarytype",tenantId);
        List<DictionaryTypeEntity> saveOrUpdates = new ArrayList<>();
        for (String id : strings) {
            DictionaryTypeEntity dictionaryTypeVOTenant = modelMap.get(id);
            if (dictionaryTypeVOTenant==null){
                DictionaryTypeEntity dictionaryTypeVOTemplate = templatelMap.get(id);
                if (dictionaryTypeVOTemplate!=null){
                    DictionaryTypeEntity dictionaryType = new DictionaryTypeEntity();
                    BeanUtils.copyProperties(dictionaryTypeVOTemplate,dictionaryType);
                    dictionaryType.setId(RandomUtil.uuId());
                    dictionaryType.setTenantId(tenantId);
                    dictionaryType.setTemplateId(dictionaryTypeVOTemplate.getId());
                    dictionaryType.setDeleteMark(0);
                    saveOrUpdates.add(dictionaryType);
                }
            }else {
                dictionaryTypeVOTenant.setDeleteMark(0);
//                baseMapper.updateDeleteMarkByTenant("base_dictionarytype",dictionaryTypeVOTenant.getId());
                saveOrUpdates.add(dictionaryTypeVOTenant);
            }
        }
        if (CollectionUtil.isNotEmpty(saveOrUpdates)){
            Map<String ,String> map = saveOrUpdates.stream().collect(Collectors.toMap(DictionaryTypeEntity::getTemplateId,DictionaryTypeEntity::getId));
            for (DictionaryTypeEntity dictionaryTypeEntity:saveOrUpdates) {
                dictionaryTypeEntity.setParentId(map.get(dictionaryTypeEntity.getParentId())!=null?map.get(dictionaryTypeEntity.getParentId()):dictionaryTypeEntity.getParentId());
            }
            dictionaryTypeService.saveOrUpdateBatch(saveOrUpdates);
//            baseMapper.insertBatch("base_dictionarytype",news);
        }
        return saveOrUpdates;

    }

    public void updateDictionarydata(String[] strings, String tenantId,List<DictionaryTypeEntity> dictionaryTypeEntities) {
        Map<String ,String> stringMap = dictionaryTypeEntities.stream().collect(Collectors.toMap(DictionaryTypeEntity::getTemplateId,DictionaryTypeEntity::getId));
        LambdaQueryWrapper<DictionaryDataEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        List<DictionaryDataEntity> modules = dictionaryDataService.getBaseMapper().selectList(lambdaQueryWrapper);
        List<DictionaryDataEntity> templateList = Optional.ofNullable(modules).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):
                        (tenantId.equals(a.getTenantId()) || ObjectUtils.isEmpty(a.getTenantId())))
                        && ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());

        List<DictionaryDataEntity> tenantList = Optional.ofNullable(modules).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):tenantId.equals(a.getTenantId()))
                        && !ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());

        List<DictionaryDataEntity> tenantCodeList = Optional.ofNullable(modules).orElse(new ArrayList<>()).stream()
                .filter(a->(ObjectUtils.isEmpty(tenantId)?ObjectUtils.isEmpty(a.getTenantId()):tenantId.equals(a.getTenantId()))
                        && ObjectUtils.isEmpty(a.getTemplateId())).collect(Collectors.toList());
        Map<String, Map<String,DictionaryDataEntity>>  dictionaryDataEntityMap = Optional.ofNullable(tenantCodeList).orElse(new ArrayList<>()).stream().collect(Collectors.groupingBy(DictionaryDataEntity::getDictionaryTypeId,Collectors.toMap(DictionaryDataEntity::getEnCode,DictionaryDataEntity->DictionaryDataEntity)));

        Map<String,DictionaryDataEntity> modelMap = tenantList.stream().collect(Collectors.toMap(DictionaryDataEntity::getTemplateId,DictionaryDataEntity->DictionaryDataEntity));
        Map<String,DictionaryDataEntity> templatelMap = templateList.stream().collect(Collectors.toMap(DictionaryDataEntity::getId,DictionaryDataEntity->DictionaryDataEntity));
        baseMapper.updateByTenant("base_dictionarydata",tenantId);
        List<DictionaryDataEntity> saveOrUpdates = new ArrayList<>();
        for (String id : strings) {
            DictionaryDataEntity dictionaryVOTenant = modelMap.get(id);
            if (dictionaryVOTenant==null){
                DictionaryDataEntity dictionaryVOTemplate = templatelMap.get(id);
                if (dictionaryVOTemplate!=null){
                    DictionaryDataEntity dictionaryData = new DictionaryDataEntity();
                    BeanUtils.copyProperties(dictionaryVOTemplate,dictionaryData);
                    dictionaryData.setId(RandomUtil.uuId());
                    dictionaryData.setTenantId(tenantId);
                    dictionaryData.setTemplateId(dictionaryVOTemplate.getId());
                    dictionaryData.setDeleteMark(0);
                    if (StringUtil.isNotEmpty(stringMap.get(dictionaryData.getDictionaryTypeId()))){
                        dictionaryData.setDictionaryTypeId(stringMap.get(dictionaryData.getDictionaryTypeId()));
                    }
                    Map<String,DictionaryDataEntity> map1 = dictionaryDataEntityMap.get(dictionaryData.getDictionaryTypeId());
                    if (map1!=null){
                        DictionaryDataEntity dictionaryDataEntity =  map1.get(dictionaryData.getEnCode());
                        if (dictionaryDataEntity!=null){
                            continue;
                        }
                    }
                    saveOrUpdates.add(dictionaryData);
                }
            }else {
                dictionaryVOTenant.setDeleteMark(0);
                saveOrUpdates.add(dictionaryVOTenant);
            }
        }
        if (CollectionUtil.isNotEmpty(saveOrUpdates)){
            Map<String ,String> map = saveOrUpdates.stream().collect(Collectors.toMap(DictionaryDataEntity::getTemplateId,DictionaryDataEntity::getId));
            for (DictionaryDataEntity dictionaryDataEntity:saveOrUpdates) {
                dictionaryDataEntity.setParentId(StringUtil.isNotEmpty(map.get(dictionaryDataEntity.getParentId()))?map.get(dictionaryDataEntity.getParentId()):dictionaryDataEntity.getParentId());
            }
            dictionaryDataService.saveOrUpdateBatch(saveOrUpdates);
        }

//        if (CollectionUtil.isNotEmpty(mapV1.get(1))){
//            List<DictionaryDataEntity> deletes = mapV1.get(1);
//            List<String> ids = deletes.stream().map(DictionaryDataEntity::getId).collect(Collectors.toList());
            LambdaQueryWrapper<DictionaryDataEntity> lambdaQueryWrapper1 = new LambdaQueryWrapper<>();
//            lambdaQueryWrapper1.eq(DictionaryDataEntity::getId,ids);
            lambdaQueryWrapper1.eq(DictionaryDataEntity::getDeleteMark,1);
            lambdaQueryWrapper1.eq(DictionaryDataEntity::getTenantId,tenantId);
            dictionaryDataService.getBaseMapper().delete(lambdaQueryWrapper1);
//        }
    }

    /**
     * 权限
     */
    private void setEntity(String[] ids, String type, List<AuthorizeEntity> entityList, Boolean objectFlag) {
        if (ids != null) {
            for (String id : ids) {
                AuthorizeEntity entity = new AuthorizeEntity();
                if (objectFlag) {
                    entity.setObjectType(type);
                    entity.setObjectId(id);
                } else {
                    entity.setItemType(type);
                    entity.setItemId(id);
                }
                entityList.add(entity);
            }
        }
    }

    @Override
    public List<AuthorizeEntity> getListByUserId(boolean isAdmin, String userId) {
        if (!isAdmin) {
            QueryWrapper<UserRelationEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().in(UserRelationEntity::getUserId, userId);
            List<UserRelationEntity> list = userRelationService.list(queryWrapper);
            List<String> userRelationList = list.stream().map(u -> u.getObjectId()).collect(Collectors.toList());
            userRelationList.add(userId);
            QueryWrapper<AuthorizeEntity> wrapper = new QueryWrapper<>();
            wrapper.lambda().in(AuthorizeEntity::getObjectId, userRelationList);
            return this.list(wrapper);
        } else {
            return new ArrayList<>();
        }
    }

    @Override
    public List<AuthorizeEntity> getListByObjectId(String objectId) {
        QueryWrapper<AuthorizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(AuthorizeEntity::getObjectId, objectId);
        return this.list(queryWrapper);
    }

    @Override
    public Boolean existByObjId(String objectId) {
        QueryWrapper<AuthorizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(AuthorizeEntity::getObjectId, objectId);
        queryWrapper.lambda().eq(AuthorizeEntity::getItemType, "module");
        return this.count(queryWrapper) > 0;
    }

    @Override
    public List<AuthorizeEntity> getListByObjectId(String objectId, String itemType) {
        QueryWrapper<AuthorizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(AuthorizeEntity::getObjectId, objectId);
        queryWrapper.lambda().eq(AuthorizeEntity::getItemType, itemType);
        return this.list(queryWrapper);
    }

    @Override
    public List<AuthorizeEntity> getListByObjectAndItem(String itemId, String objectType) {
        QueryWrapper<AuthorizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(AuthorizeEntity::getObjectType, objectType).eq(AuthorizeEntity::getItemId, itemId);
        return this.list(queryWrapper);
    }

    @Override
    public List<AuthorizeEntity> getListByItemId(String itemId) {
        QueryWrapper<AuthorizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(AuthorizeEntity::getItemId, itemId);
        return this.list(queryWrapper);
    }

    @Override
    public void saveAuth(String itemId, SaveAuthForm saveAuthForm) {
        String creatorUserId = UserProvider.getLoginUserId();
        if (DbTypeUtil.checkOracle(dataSourceUtils)) {
            List<AuthorizeEntity> list = new ArrayList<>();
            for (int i = 0; i < saveAuthForm.getObjectId().length; i++) {
                AuthorizeEntity authorizeEntity = new AuthorizeEntity();
                authorizeEntity.setId(RandomUtil.uuId());
                authorizeEntity.setItemType("portal");
                authorizeEntity.setItemId(itemId);
                authorizeEntity.setObjectType(saveAuthForm.getObjectType());
                authorizeEntity.setObjectId(saveAuthForm.getObjectId()[i]);
                authorizeEntity.setSortCode(Long.valueOf(i));
                authorizeEntity.setCreatorTime(new Date());
                authorizeEntity.setCreatorUserId(creatorUserId);
                list.add(authorizeEntity);
            }
            QueryWrapper<AuthorizeEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().eq(AuthorizeEntity::getItemId, itemId);
            this.remove(queryWrapper);
            if (list.size() > 0) {
                for (AuthorizeEntity entity : list) {
                    this.baseMapper.savaAuth(entity);
                }
            }
        } else {
            StringBuilder values = new StringBuilder();
            for (int i = 0; i < saveAuthForm.getObjectId().length; i++) {
                values.append("('" + RandomUtil.uuId() + "', ");
                values.append("'portal', ");
                values.append("'" + itemId + "', ");
                values.append("'" + saveAuthForm.getObjectType() + "', ");
                values.append("'" + saveAuthForm.getObjectId()[i] + "', ");
                values.append("'" + i + "', ");
                values.append("'" + DateUtil.getNow() + "', ");
                values.append("'" + creatorUserId + "'),");
            }
            QueryWrapper<AuthorizeEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().eq(AuthorizeEntity::getItemId, itemId);
            this.remove(queryWrapper);
            if (!StringUtil.isEmpty(values.toString())) {
                values.deleteCharAt(values.length() - 1);
                this.baseMapper.saveBatch(values.toString());
            }
        }
    }

    /**
     * 获取条件过滤
     *
     * @param conditionModel 数据权限条件模型
     */
    @Override
    @DS("")
    public byte[] getCondition(AuthorizeConditionModel conditionModel) {
        QueryWrapper<T> queryWhere = new QueryWrapper<>();
        String moduleId = conditionModel.getModuleId();
        String tableName = conditionModel.getTableName();
        UserInfo userInfo = userProvider.get();
        AuthorizeVO model = this.getAuthorize(true,null);
        List<ResourceModel> resourceList = model.getResourceList().stream().filter(m -> m.getModuleId().equals(moduleId)).collect(Collectors.toList());
        if (resourceList.size() == 0) {
            return null;
        }
        List<ResourceModel> resourceList1 = new ArrayList<>();
        //拼接计数
        int t = 1;
        for (ResourceModel item : resourceList) {
            if (item.getAllData() != null && item.getAllData() == 1) {
                t = 0;
                break;
            }
            List<ConditionModel> conditionModelList = JsonUtil.getJsonToList(item.getConditionJson(), ConditionModel.class);
            for (int i = 0; i < conditionModelList.size(); i++) {
                ConditionModel conditionItem = conditionModelList.get(i);
                for (int k = 0; k < conditionItem.getGroups().size(); k++) {
                    ConditionModel.ConditionItemModel fieldItem = conditionItem.getGroups().get(k);
                    String itemTable = fieldItem.getBindTable();
                    if (StringUtil.isNotEmpty(itemTable) && itemTable.equalsIgnoreCase(tableName)) {
                        resourceList1.add(item);
                    }
                }
            }
        }
        if (t == 1) {
            if (resourceList1.size() > 0) {
                queryWhere.and(tw -> {
                    for (ResourceModel item : resourceList1) {
                        List<ConditionModel> conditionModelList = JsonUtil.getJsonToList(item.getConditionJson(), ConditionModel.class);
                        for (int i = 0; i < conditionModelList.size(); i++) {
                            ConditionModel conditionItem = conditionModelList.get(i);
                            for (int k = 0; k < conditionItem.getGroups().size(); k++) {
                                ConditionModel.ConditionItemModel fieldItem = conditionItem.getGroups().get(k);
                                String itemField = fieldItem.getField();
                                String itemValue = fieldItem.getValue();
                                String itemMethod = fieldItem.getOp();
                                Object value;
                                if (AuthorizeConditionEnum.USER.getCondition().equals(itemValue)) { //当前用户
                                    value = userInfo.getUserId();
                                    //任意文本 当前用户 当前组织 包含为模糊查询
                                    if (itemMethod.equals(SearchMethodEnum.Included.getMessage())) {
                                        itemMethod = SearchMethodEnum.Like.getMessage();
                                    }
                                    if (itemMethod.equals(SearchMethodEnum.NotIncluded.getMessage())) {
                                        itemMethod = SearchMethodEnum.NotLike.getMessage();
                                    }
                                } else if (AuthorizeConditionEnum.ORGANIZE.getCondition().equals(itemValue)) { //当前组织
                                    String orgId = userInfo.getOrganizeId();
                                    if (StringUtil.isNotEmpty(userInfo.getDepartmentId())) {
                                        orgId = userInfo.getDepartmentId();
                                    }
                                    if (itemMethod.equals(SearchMethodEnum.Included.getMessage())) {
                                        itemMethod = SearchMethodEnum.Like.getMessage();
                                    }
                                    if (itemMethod.equals(SearchMethodEnum.NotIncluded.getMessage())) {
                                        itemMethod = SearchMethodEnum.NotLike.getMessage();
                                    }
                                    value = orgId;
                                } else if (AuthorizeConditionEnum.ORGANIZEANDUNDER.getCondition().equals(itemValue)) { //组织及子组织
                                    String orgId = userInfo.getOrganizeId();
                                    if (StringUtil.isNotEmpty(userInfo.getDepartmentId())) {
                                        orgId = userInfo.getDepartmentId();
                                    }
                                    List<String> underOrganizations = organizeService.getUnderOrganizations(orgId);
                                    underOrganizations.add(orgId);
                                    value = underOrganizations;
                                } else if (AuthorizeConditionEnum.USERANDUNDER.getCondition().equals(itemValue)) { //用户及用户下属
                                    List<String> idsList = new ArrayList<>();
                                    if (userInfo.getSubordinateIds().size() > 0) {
                                        idsList = userInfo.getSubordinateIds();
                                    }
                                    idsList.add(userInfo.getUserId());
                                    value = idsList;
                                } else if (AuthorizeConditionEnum.BRANCHMANAGEORG.getCondition().equals(itemValue)) { //分管组织
                                    List<OrganizeAdministratorEntity> organizeAdministratorEntity = organizeAdminIsTratorService.getListByUserID(userInfo.getUserId());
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
                                        List<String> underOrganizations = organizeService.getUnderOrganizations(org);
                                        if (underOrganizations.size() > 0) {
                                            allIdList.addAll(underOrganizations);
                                        }
                                    }
                                    if (fathetList.size() > 0) {
                                        allIdList.addAll(fathetList);
                                    }
                                    //空集合处理
                                    if (allIdList.size() == 0) {
                                        allIdList.add("scipNullList");
                                    }
                                    value = allIdList;
                                } else if (AuthorizeConditionEnum.BRANCHMANAGEORGANIZEUNDER.getCondition().equals(itemValue)) { //分管组织及子组织
                                    List<OrganizeAdministratorEntity> organizeAdministratorEntity = organizeAdminIsTratorService.getListByUserID(userInfo.getUserId());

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
                                        List<String> underOrganizations = organizeService.getUnderOrganizations(orgID);
                                        if (underOrganizations.size() > 0) {
                                            allIdList.addAll(underOrganizations);
                                        }
                                    }
                                    if (allIdList.size() == 0) {
                                        allIdList.add("scipNullList");
                                    }
                                    value = allIdList;
                                } else {//任意文本
                                    value = itemValue;
                                    if (itemMethod.equals(SearchMethodEnum.Included.getMessage())) {
                                        itemMethod = SearchMethodEnum.Like.getMessage();
                                    }
                                    if (itemMethod.equals(SearchMethodEnum.NotIncluded.getMessage())) {
                                        itemMethod = SearchMethodEnum.NotLike.getMessage();
                                    }
                                }
                                if ("and".equalsIgnoreCase(conditionItem.getLogic())) {
                                    if (itemMethod.equals(SearchMethodEnum.Equal.getMessage())) {
                                        tw.eq(itemField, value);
                                    } else if (itemMethod.equals(SearchMethodEnum.NotEqual.getMessage())) {
                                        tw.ne(itemField, value);
                                    } else if (itemMethod.equals(SearchMethodEnum.LessThan.getMessage())) {
                                        tw.lt(itemField, value);
                                    } else if (itemMethod.equals(SearchMethodEnum.LessThanOrEqual.getMessage())) {
                                        tw.le(itemField, value);
                                    } else if (itemMethod.equals(SearchMethodEnum.GreaterThan.getMessage())) {
                                        tw.gt(itemField, value);
                                    } else if (itemMethod.equals(SearchMethodEnum.GreaterThanOrEqual.getMessage())) {
                                        tw.ge(itemField, value);
                                    } else if (itemMethod.equals(SearchMethodEnum.Included.getMessage())) {
                                        tw.in(itemField, value);
                                    } else if (itemMethod.equals(SearchMethodEnum.NotIncluded.getMessage())) {
                                        tw.notIn(itemField, value);
                                    } else if (itemMethod.equals(SearchMethodEnum.Like.getMessage())) {
                                        tw.like(itemField, value);
                                    } else if (itemMethod.equals(SearchMethodEnum.NotLike.getMessage())) {
                                        tw.notLike(itemField, value);
                                    }
                                } else {
                                    if (itemMethod.equals(SearchMethodEnum.Equal.getMessage())) {
                                        tw.or(
                                                qw -> qw.eq(itemField, value)
                                        );
                                    } else if (itemMethod.equals(SearchMethodEnum.NotEqual.getMessage())) {
                                        tw.or(
                                                qw -> qw.ne(itemField, value)
                                        );
                                    } else if (itemMethod.equals(SearchMethodEnum.LessThan.getMessage())) {
                                        tw.or(
                                                qw -> qw.lt(itemField, value)
                                        );
                                    } else if (itemMethod.equals(SearchMethodEnum.LessThanOrEqual.getMessage())) {
                                        tw.or(
                                                qw -> qw.le(itemField, value)
                                        );
                                    } else if (itemMethod.equals(SearchMethodEnum.GreaterThan.getMessage())) {
                                        tw.or(
                                                qw -> qw.gt(itemField, value)
                                        );
                                    } else if (itemMethod.equals(SearchMethodEnum.GreaterThanOrEqual.getMessage())) {
                                        tw.or(
                                                qw -> qw.ge(itemField, value)
                                        );
                                    } else if (itemMethod.equals(SearchMethodEnum.Included.getMessage())) {
                                        tw.or(
                                                qw -> qw.in(itemField, value)
                                        );
                                    } else if (itemMethod.equals(SearchMethodEnum.NotIncluded.getMessage())) {
                                        tw.or(
                                                qw -> qw.notIn(itemField, value)
                                        );
                                    } else if (itemMethod.equals(SearchMethodEnum.Like.getMessage())) {
                                        tw.or(
                                                qw -> qw.like(itemField, value)
                                        );
                                    } else if (itemMethod.equals(SearchMethodEnum.NotLike.getMessage())) {
                                        tw.or(
                                                qw -> qw.notLike(itemField, value)
                                        );
                                    }
                                }
                            }
                        }
                    }
                });
            }
        }
        return ObjectUtil.serialize(queryWhere);
    }


    /**
     * 获取条件过滤
     *
     * @param moduleId  功能模块Id
     * @param tableName 主表名
     * @return 是否分配方案
     */
    @Override
    @DS("")
    public byte[] getConditionSql(String moduleId, String tableName, QueryExpressionDSL<SelectModel>.QueryExpressionWhereBuilder from, List<OnlineDynamicSqlModel> sqlModelList) {
        UserInfo userInfo = userProvider.get();
        AuthorizeVO model = this.getAuthorize(true,null);
        List<ResourceModel> resourceList = model.getResourceList().stream().filter(m -> m.getModuleId().equals(moduleId)).collect(Collectors.toList());
        //未分配权限方案
        if (resourceList.size() == 0) {
            return null;
        }
        //先遍历一次 查找其中有没有全部方案
        long count = resourceList.stream().filter(item -> "scip_alldata".equals(item.getEnCode())).count();
        if (count > 0) {
            return ObjectUtil.serialize(from);
        }
        //方案
        for (ResourceModel item : resourceList) {
            List<ConditionModel> conditionModelList = JsonUtil.getJsonToList(item.getConditionJson(), ConditionModel.class);
            //分组
            for (int i = 0; i < conditionModelList.size(); i++) {
                ConditionModel conditionItem = conditionModelList.get(i);
                //条件
                for (int k = 0; k < conditionItem.getGroups().size(); k++) {
                    ConditionModel.ConditionItemModel fieldItem = conditionItem.getGroups().get(k);
                    String itemField = fieldItem.getField();
                    if (tableName != null && !tableName.equals(fieldItem.getBindTable())) {
                        continue;
                    }
                    OnlineDynamicSqlModel onlineDynamicSqlModel = sqlModelList.stream().filter(sql -> sql.getTableName().equals(fieldItem.getBindTable())).findFirst().orElse(null);
                    SqlTable sqlTable = onlineDynamicSqlModel.getSqlTable();

                    String itemValue = fieldItem.getValue();
                    String itemMethod = fieldItem.getOp();
                    SqlColumn<Object> column = sqlTable.column(itemField);
                    VisitableCondition condition;
                    //当前用户
                    if (AuthorizeConditionEnum.USER.getCondition().equals(itemValue)) {
                        if (itemMethod.equals(SearchMethodEnum.NotIncluded.getMessage())) {
                            condition = SqlBuilder.isNotLike("%" + userInfo.getUserId() + "%");
                        } else if (itemMethod.equals(SearchMethodEnum.Included.getMessage())) {
                            condition = SqlBuilder.isLike("%" + userInfo.getUserId() + "%");
                        } else if (itemMethod.equals(SearchMethodEnum.NotEqual.getMessage())) {
                            condition = SqlBuilder.isNotEqualTo(userInfo.getUserId());
                        } else {
                            condition = SqlBuilder.isEqualTo(userInfo.getUserId());
                        }
                    }
                    //当前组织
                    else if (AuthorizeConditionEnum.ORGANIZE.getCondition().equals(itemValue)) {
                        String orgId = userInfo.getOrganizeId();
                        if (StringUtil.isNotEmpty(userInfo.getDepartmentId())) {
                            orgId = userInfo.getDepartmentId();
                        }
                        if (itemMethod.equals(SearchMethodEnum.NotIncluded.getMessage())) {
                            condition = SqlBuilder.isNotLike("%" + orgId + "%");
                        } else if (itemMethod.equals(SearchMethodEnum.Included.getMessage())) {
                            condition = SqlBuilder.isLike("%" + orgId + "%");
                        } else if (itemMethod.equals(SearchMethodEnum.NotEqual.getMessage())) {
                            condition = SqlBuilder.isNotEqualTo(orgId);
                        } else {
                            condition = SqlBuilder.isEqualTo(orgId);
                        }
                    }
                    //当前组织及子组织
                    else if (AuthorizeConditionEnum.ORGANIZEANDUNDER.getCondition().equals(itemValue)) {
                        String orgId = userInfo.getOrganizeId();
                        if (StringUtil.isNotEmpty(userInfo.getDepartmentId())) {
                            orgId = userInfo.getDepartmentId();
                        }
                        //获取子组织
                        List<String> underOrganizations = organizeService.getUnderOrganizations(orgId);
                        underOrganizations.add(orgId);
                        if (itemMethod.equals(SearchMethodEnum.NotIncluded.getMessage())) {
                            condition = SqlBuilder.isNotIn(underOrganizations);
                        } else {
                            condition = SqlBuilder.isIn(underOrganizations);
                        }
                    }
                    //当前用户及下属
                    else if (AuthorizeConditionEnum.USERANDUNDER.getCondition().equals(itemValue)) {
                        List<String> subOrganizeIds = new ArrayList<>();
                        if (userInfo.getSubordinateIds().size() > 0) {
                            subOrganizeIds = userInfo.getSubordinateIds();
                        }
                        subOrganizeIds.add(userInfo.getUserId());
                        if (itemMethod.equals(SearchMethodEnum.NotIncluded.getMessage())) {
                            condition = SqlBuilder.isNotIn(subOrganizeIds);
                        } else {
                            condition = SqlBuilder.isIn(subOrganizeIds);
                        }
                    }
                    //分管组织
                    else if (AuthorizeConditionEnum.BRANCHMANAGEORG.getCondition().equals(itemValue)) {
                        List<OrganizeAdministratorEntity> organizeAdministratorEntity = organizeAdminIsTratorService.getListByUserID(userInfo.getUserId());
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
                            List<String> underOrganizations = organizeService.getUnderOrganizations(org);
                            if (underOrganizations.size() > 0) {
                                allIdList.addAll(underOrganizations);
                            }
                        }

                        if (fathetList.size() > 0) {
                            allIdList.addAll(fathetList);
                        }
                        String ids = allIdList.stream().map(id -> "?").collect(Collectors.joining(","));
                        if (itemMethod.equals(SearchMethodEnum.NotIncluded.getMessage())) {
                            condition = SqlBuilder.isNotIn(allIdList);
                        } else {
                            condition = SqlBuilder.isIn(allIdList);
                        }
                    }
                    //分管组织及子组织
                    else if (AuthorizeConditionEnum.BRANCHMANAGEORGANIZEUNDER.getCondition().equals(itemValue)) {
                        List<OrganizeAdministratorEntity> organizeAdministratorEntity = organizeAdminIsTratorService.getListByUserID(userInfo.getUserId());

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
                            List<String> underOrganizations = organizeService.getUnderOrganizations(orgID);
                            if (underOrganizations.size() > 0) {
                                allIdList.addAll(underOrganizations);
                            }
                        }
                        List<String> orgAndSub = allIdList.stream().distinct().collect(Collectors.toList());
                        if (itemMethod.equals(SearchMethodEnum.NotIncluded.getMessage())) {
                            condition = SqlBuilder.isNotIn(orgAndSub);
                        } else {
                            condition = SqlBuilder.isIn(orgAndSub);
                        }
                    }
                    //任意文本
                    else {
                        if (itemMethod.equals(SearchMethodEnum.NotIncluded.getMessage())) {
                            condition = SqlBuilder.isNotLike("%" + itemValue + "%");
                        }
                        if (itemMethod.equals(SearchMethodEnum.Included.getMessage())) {
                            condition = SqlBuilder.isLike("%" + itemValue + "%");
                        }
                        if (itemMethod.equals(SearchMethodEnum.Equal.getMessage())) {
                            condition = SqlBuilder.isEqualTo(itemValue);
                        } else if (itemMethod.equals(SearchMethodEnum.NotEqual.getMessage())) {
                            condition = SqlBuilder.isNotEqualTo(itemValue);
                        } else if (itemMethod.equals(SearchMethodEnum.LessThan.getMessage())) {
                            condition = SqlBuilder.isLessThan(itemValue);
                        } else if (itemMethod.equals(SearchMethodEnum.LessThanOrEqual.getMessage())) {
                            condition = SqlBuilder.isLessThanOrEqualTo(itemValue);
                        } else if (itemMethod.equals(SearchMethodEnum.GreaterThan.getMessage())) {
                            condition = SqlBuilder.isGreaterThan(itemValue);
                        } else if (itemMethod.equals(SearchMethodEnum.GreaterThanOrEqual.getMessage())) {
                            condition = SqlBuilder.isGreaterThanOrEqualTo(itemValue);
                        } else {
                            condition = SqlBuilder.isEqualTo(itemValue);
                        }
                    }
                    if (conditionItem.getLogic().toUpperCase().equals("and")) {
                        from.and(column, condition);
                    } else {
                        from.or(column, condition);
                    }
                }
            }
        }
        return ObjectUtil.serialize(from);
    }

    @Override
    public List<SystemBaeModel> systemListByRoleIds(List<String> roleIds) {
        if (!userProvider.get().getIsAdministrator()) {
            StringJoiner joiner = new StringJoiner(",");
            if (roleIds.size() < 1) {
                roleIds.add("");
            }
            roleIds.forEach(t -> joiner.add("'" + t + "'"));
            List<SystemBaeModel> systemBaeModelList = this.baseMapper.findSystem(joiner.toString());
            return systemBaeModelList == null ? new ArrayList<>(16) : systemBaeModelList;
        }
        return JsonUtil.getJsonToList(systemApi.getList(null, true), SystemBaeModel.class);
    }


    @Override
        public void removeByItemIdAndObjectIdInAndObjectType(String itemId, String[] objectIds, String objectType) {
        this.baseMapper.deleteByItemIdAndObjectIdInAndObjectType(itemId,Arrays.asList(objectIds), objectType);
    }


    @Override
    public List<ModuleModel> findModule(String objectId) {
        return this.baseMapper.findModule(objectId);
    }

    @Override
    public List<ButtonModel> findButton(String objectId) {
        return this.baseMapper.findButton(objectId);
    }

    @Override
    public List<ColumnModel> findColumn(String objectId) {
        return this.baseMapper.findColumn(objectId);
    }

    @Override
    public List<ResourceModel> findResource(String objectId) {
        return this.baseMapper.findResource(objectId);
    }

    @Override
    public List<ModuleFormModel> findForms(String objectId) {
        return this.baseMapper.findForms(objectId);
    }

    @Override
    public List<SystemBaeModel> findSystem(String objectId) {
        return this.baseMapper.findSystem(objectId);
    }

    @Override
    public List<ModuleModel> findModuleAdmin(Integer mark) {
        return this.baseMapper.findModuleAdmin(mark);
    }

    @Override
    public List<ButtonModel> findButtonAdmin(Integer mark) {
        return this.baseMapper.findButtonAdmin(mark);
    }

    @Override
    public List<ColumnModel> findColumnAdmin(Integer mark) {
        return this.baseMapper.findColumnAdmin(mark);
    }

    @Override
    public List<ResourceModel> findResourceAdmin(Integer mark) {
        return this.baseMapper.findResourceAdmin(mark);
    }

    @Override
    public List<ModuleFormModel> findFormsAdmin(Integer mark) {
        return this.baseMapper.findFormsAdmin(mark);
    }


    public ActionResult treeView(List<DictionaryTypeEntity> data, String id) {
        List<String> idDatas = new ArrayList<>();
        List<String> idAlls = new ArrayList<>();

        List<DictionaryDataInfoVO> dictionaryDataInfoList = this.baseMapper.findDictionarydataByTenant("1",id);
        List<DictionaryDataInfoVO> templateDataList = Optional.ofNullable(dictionaryDataInfoList).orElse(new ArrayList<>()).stream().filter(a->a.getTenantId()==null).collect(Collectors.toList());
        List<DictionaryDataInfoVO> tenantLDataist = Optional.ofNullable(dictionaryDataInfoList).orElse(new ArrayList<>()).stream().filter(a->a.getTenantId()!=null && id.equals(a.getTenantId())).collect(Collectors.toList());

        Map<String,DictionaryDataInfoVO> modelDataMap = tenantLDataist.stream().filter(a->!StringUtil.isEmpty(a.getDeleteMark()) && !a.getDeleteMark().equals("1") && a.getTemplateId()!=null).collect(Collectors.toMap(DictionaryDataInfoVO::getTemplateId, DictionaryTypeEntity->DictionaryTypeEntity));

        for (DictionaryDataInfoVO dictionaryTypeModel:templateDataList) {
            idAlls.add(dictionaryTypeModel.getId());
            DictionaryDataInfoVO model = modelDataMap.get(dictionaryTypeModel.getId());
            dictionaryTypeModel.setFullName(dictionaryTypeModel.getFullName());
            dictionaryTypeModel.setNewFullName((model!=null?model.getFullName():null));
            dictionaryTypeModel.setDeleteMark(model!=null?String.valueOf(model.getDeleteMark()):null);
            if (model!=null && model.getDeleteMark().equals("0")){
                idDatas.add(dictionaryTypeModel.getId());
            }
        }
        Map<String,List<DictionaryDataInfoVO>> dataMap = Optional.ofNullable(templateDataList).orElse(new ArrayList<>()).stream().filter(a->a.getDictionaryTypeId()!=null).collect(Collectors.groupingBy(DictionaryDataInfoVO::getDictionaryTypeId));
        List<DictionaryTypeEntity> templateList = Optional.ofNullable(data).orElse(new ArrayList<>()).stream().filter(a->a.getTenantId()==null).collect(Collectors.toList());
        List<DictionaryTypeEntity> tenantList = Optional.ofNullable(data).orElse(new ArrayList<>()).stream().filter(a->a.getTenantId()!=null && id.equals(a.getTenantId())).collect(Collectors.toList());
//        Map<String,DictionaryTypeEntity> modelMap = tenantList.stream().collect(Collectors.toMap(DictionaryTypeEntity::getTemplateId, DictionaryTypeEntity->DictionaryTypeEntity));
        Map<String,DictionaryTypeEntity> modelMap = tenantList.stream().filter(a->a.getDeleteMark()!=null && !a.getDeleteMark().equals(1)).collect(Collectors.toMap(DictionaryTypeEntity::getTemplateId, DictionaryTypeEntity->DictionaryTypeEntity));

        List<String> ids = new ArrayList<>();
        List<DictionaryTypeModel> voListVO = JsonUtil.getJsonToList(templateList, DictionaryTypeModel.class);
        for (DictionaryTypeModel dictionaryTypeModel:voListVO) {
            DictionaryTypeEntity model = modelMap.get(dictionaryTypeModel.getId());
            dictionaryTypeModel.setFullName(dictionaryTypeModel.getFullName());
            dictionaryTypeModel.setNewFullName((model!=null?model.getFullName():null));
            dictionaryTypeModel.setDeleteMark(model!=null?String.valueOf(model.getDeleteMark()):null);
            dictionaryTypeModel.setDataList(dataMap.get(dictionaryTypeModel.getId()));
            if (model!=null && (model.getDeleteMark().equals(0) || ObjectUtils.isEmpty(model.getDeleteMark()))){
                ids.add(dictionaryTypeModel.getId());
            }
        }
        List<SumTree<DictionaryTypeModel>> sumTrees = scip.util.treeutil.TreeDotUtils.convertListToTreeDot(voListVO);
        List<DictionaryTypeListVO> list = JsonUtil.getJsonToList(sumTrees, DictionaryTypeListVO.class);
        List<DictionaryTypeListVO> listVo = new LinkedList<>();
        for (DictionaryTypeListVO dictionaryTypeListVO : list) {

            if ("-1".equals(dictionaryTypeListVO.getParentId())) {
                listVo.add(dictionaryTypeListVO);
            }
        }
        List<String> moduleModeId = listVo.stream().map(t -> t.getId()).collect(Collectors.toList());
//        ListVO<DictionaryTypeListVO> vo = new ListVO<>();
        DictonaryTypeReturnVO dictonaryTypeReturnVO = new DictonaryTypeReturnVO();
        dictonaryTypeReturnVO.setList(listVo);
        dictonaryTypeReturnVO.setIds(ids);
        dictonaryTypeReturnVO.setAll(moduleModeId);

        dictonaryTypeReturnVO.setDataAll(idAlls);
        dictonaryTypeReturnVO.setDataIds(idDatas);
        dictonaryTypeReturnVO.setDataIds(idDatas);


        return ActionResult.success(dictonaryTypeReturnVO);
    }

    public void saveByTenant(TenantEntity tenantEntity){
        saveOrganizationByTenant(tenantEntity);
        saveSystemConfigByTenant(tenantEntity.getId());
    }
    public void saveOrganizationByTenant(TenantEntity tenantEntity){
        OrganizeEntity organizeEntity = new OrganizeEntity();
        organizeEntity.setCategory("company");
        organizeEntity.setId(RandomUtil.uuId());
        organizeEntity.setEnCode(tenantEntity.getEnCode());
        organizeEntity.setCreatorUserId(userProvider.get().getUserId());
        organizeEntity.setCreatorTime(new Date());
        organizeEntity.setEnabledMark(1);
        organizeEntity.setParentId("-1");
        organizeEntity.setFullName("顶级组织");
        organizeEntity.setSortCode(0L);
        organizeEntity.setOrganizeIdTree(organizeEntity.getId());
        organizeEntity.setTenantId(tenantEntity.getId());
        organizeService.getBaseMapper().insert(organizeEntity);
    }

    public void saveOrganizationAdminByTenant(UserEntity userEntity){
        LambdaQueryWrapper<OrganizeAdministratorEntity> queryWrapper = new LambdaQueryWrapper();
        queryWrapper.eq(OrganizeAdministratorEntity::getUserId,userEntity.getId());
        queryWrapper.eq(OrganizeAdministratorEntity::getOrganizeId,userEntity.getOrganizeId());
        queryWrapper.eq(OrganizeAdministratorEntity::getTenantId,userEntity.getTenantId());
        OrganizeAdministratorEntity organizeAdministratorEntity =  organizeAdminIsTratorService.getBaseMapper().selectOne(queryWrapper);
        if (organizeAdministratorEntity==null){
            OrganizeAdministratorEntity organizeEntity = new OrganizeAdministratorEntity();
            organizeEntity.setId(RandomUtil.uuId());
            organizeEntity.setCreatorUserId(userProvider.get().getUserId());
            organizeEntity.setCreatorTime(new Date());
            organizeEntity.setEnabledMark(1);
            organizeEntity.setTenantId(userEntity.getTenantId());
            organizeEntity.setDeleteMark(0);
            organizeEntity.setSubLayerAdd(1);
            organizeEntity.setSubLayerDelete(1);
            organizeEntity.setSubLayerEdit(1);
            organizeEntity.setSubLayerSelect(1);
            organizeEntity.setThisLayerAdd(1);
            organizeEntity.setThisLayerDelete(1);
            organizeEntity.setThisLayerEdit(1);
            organizeEntity.setThisLayerSelect(1);
            organizeEntity.setOrganizeId(userEntity.getOrganizeId());
            organizeEntity.setUserId(userEntity.getId());
            organizeAdminIsTratorService.getBaseMapper().insert(organizeEntity);
        }
    }

    public void saveSystemConfigByTenant(String id){
        LambdaQueryWrapper<SysConfigEntity> lambdaQueryWrapper =new LambdaQueryWrapper<>();
        List<SysConfigEntity> modules = sysconfigService.getBaseMapper().selectList(lambdaQueryWrapper);
        List<SysConfigEntity> templateList = Optional.ofNullable(modules).orElse(new ArrayList<>()).stream().filter(a->a.getTenantId()==null).collect(Collectors.toList());
        List<SysConfigEntity> saveOrUpdates = new ArrayList<>();
        for (SysConfigEntity sysConfigEntity : templateList) {
            SysConfigEntity newSysConfigEntity = new SysConfigEntity();
            BeanUtils.copyProperties(sysConfigEntity,newSysConfigEntity);
            newSysConfigEntity.setId(RandomUtil.uuId());
            newSysConfigEntity.setTenantId(id);
            newSysConfigEntity.setTemplateId(sysConfigEntity.getId());
            saveOrUpdates.add(newSysConfigEntity);
        }
        if (CollectionUtil.isNotEmpty(saveOrUpdates)){
            sysconfigService.saveOrUpdateBatch(saveOrUpdates);
        }
    }

}
