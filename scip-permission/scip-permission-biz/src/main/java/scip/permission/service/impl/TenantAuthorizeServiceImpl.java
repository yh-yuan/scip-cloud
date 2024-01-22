package scip.permission.service.impl;


import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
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
import scip.base.SystemApi;
import scip.base.UserInfo;
import scip.base.model.advancedquery.OnlineDynamicSqlModel;
import scip.base.model.base.SystemBaeModel;
import scip.base.model.button.ButtonModel;
import scip.base.model.column.ColumnModel;
import scip.base.model.dictionarytype.DictionaryTypeVO;
import scip.base.model.form.ModuleFormModel;
import scip.base.model.module.ModuleModel;
import scip.base.model.monitor.SystemModel;
import scip.base.model.resource.ResourceModel;
import scip.config.ConfigValueUtil;
import scip.database.model.dto.PrepSqlDTO;
import scip.database.sql.util.SqlFrameFastUtil;
import scip.database.util.DataSourceUtil;
import scip.database.util.DbTypeUtil;
import scip.database.util.JdbcUtil;
import scip.database.util.TenantDataSourceUtil;
import scip.emnus.SearchMethodEnum;
import scip.permission.constant.AuthorizeConst;
import scip.permission.entity.AuthorizeEntity;
import scip.permission.entity.OrganizeAdministratorEntity;
import scip.permission.entity.RoleEntity;
import scip.permission.entity.UserRelationEntity;
import scip.permission.mapper.AuthorizeMapper;
import scip.permission.mapper.ProjectMapper;
import scip.permission.model.authorize.*;
import scip.permission.service.*;
import scip.util.*;

import javax.sql.DataSource;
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
    private UserService userService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private OrganizeService organizeService;
    @Autowired
    private OrganizeAdministratorService organizeAdminIsTratorService;
    @Autowired
    private ConfigValueUtil configValueUtil;
    @Autowired
    private SystemApi systemApi;
    @Autowired
    private DataSource dataSource;

    private Snowflake snowflake = new Snowflake(5, 5);

    @Autowired
    private ProjectMapper projectMapper;

    @Autowired
    private ProjectOrganizeService projectOrganizeService;

    @Autowired
    private ProjectOrganizeRelationService projectOrganizeRelationService;

    @Autowired
    TenantAuthorizeService authorizeService;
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
        List<SystemBaeModel> systemList = new ArrayList<>();
        List<DictionaryTypeVO> dictionaryTypeList = new ArrayList<>();



        Boolean isAdmin = userInfo.getIsAdministrator();
//        if (!isAdmin) {
//            List<String> roleIds = new ArrayList<>();
//            roleService.getRoleIdsByCurrentUser(userInfo.getOrganizeId()).forEach(role -> {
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
            systemList = this.baseMapper.findSystemAdminByTenant("1",tenantId);
            dictionaryTypeList = this.baseMapper.findDictionarytypeByTenant("1",tenantId);
//        }
        return new AuthorizeVO(moduleList, buttonList, columnList, resourceList, formsList, systemList, null,dictionaryTypeList);
    }

    @Override
    public void save(String objectId, AuthorizeDataUpForm authorizeList) {
        SaveBatchForm form = JsonUtil.getJsonToBean(authorizeList, SaveBatchForm.class);
        form.setRoleIds(new String[]{objectId});
        this.saveBatch(form, false);
    }

    @Override
    public void saveBatch(SaveBatchForm saveBatchForm, boolean isBatch) {
        try {
            //todo 批量插入
//            AuthorizeVO authorizeModel = authorizeService.getAuthorize(true,saveBatchForm.getTenantId());

            List<ModuleModel> moduleList = this.baseMapper.findModuleAdminByTenant("1",saveBatchForm.getTenantId());
            List<ButtonModel> buttonList = this.baseMapper.findButtonAdminByTenant("1",saveBatchForm.getTenantId());
            List<ColumnModel> columnList = this.baseMapper.findColumnAdminByTenant("1",saveBatchForm.getTenantId());
            List<ResourceModel> resourceList = this.baseMapper.findResourceAdminByTenant("1",saveBatchForm.getTenantId());
            List<ModuleFormModel> formsList = this.baseMapper.findFormsAdminByTenant("1",saveBatchForm.getTenantId());
            List<SystemBaeModel> systemList = this.baseMapper.findSystemAdminByTenant("1",saveBatchForm.getTenantId());
            List<DictionaryTypeVO> dictionaryTypeList = this.baseMapper.findDictionarytypeByTenant("1",saveBatchForm.getTenantId());
            updateButton(buttonList,saveBatchForm.getButton(),saveBatchForm.getTenantId());
            updateColumn(columnList,saveBatchForm.getColumn(),saveBatchForm.getTenantId());
            updateForm(formsList,saveBatchForm.getForm(),saveBatchForm.getTenantId());
            updateModule(moduleList,saveBatchForm.getModule(),saveBatchForm.getTenantId());
            updateResource(resourceList,saveBatchForm.getResource(),saveBatchForm.getTenantId());
            updateSystemIds(systemList,saveBatchForm.getSystemIds(),saveBatchForm.getTenantId());
            updateDictionary(dictionaryTypeList,saveBatchForm.getDictionary(),saveBatchForm.getTenantId());

//            UserInfo userInfo = userProvider.get();
//            List<AuthorizeEntity> objectList = new ArrayList<>();
//            List<AuthorizeEntity> authorizeList = new ArrayList<>();
//            // 设置权限归属对象
//            setEntity(saveBatchForm.getUserIds(), AuthorizeConst.USER, objectList, true);
//            setEntity(saveBatchForm.getPositionIds(), AuthorizeConst.POSITION, objectList, true);
//            setEntity(saveBatchForm.getRoleIds(), AuthorizeConst.ROLE, objectList, true);
//            // 设置权限模块
//            setEntity(saveBatchForm.getButton(), AuthorizeConst.BUTTON, authorizeList, false);
//            setEntity(saveBatchForm.getModule(), AuthorizeConst.MODULE, authorizeList, false);
//            setEntity(saveBatchForm.getColumn(), AuthorizeConst.COLUMN, authorizeList, false);
//            setEntity(saveBatchForm.getResource(), AuthorizeConst.RESOURCE, authorizeList, false);
//            setEntity(saveBatchForm.getForm(), AuthorizeConst.FROM, authorizeList, false);
//            setEntity(saveBatchForm.getSystemIds(), AuthorizeConst.SYSTEM, authorizeList, false);
//
//            // 删除角色相关信息
//            List<String> objectIdAll = objectList.stream().map(AuthorizeEntity::getObjectId).collect(Collectors.toList());
//
//            userService.delCurRoleUser(objectIdAll);
//            if (!isBatch) {
//                String ids = String.join(",", objectIdAll);
//                JdbcUtil.creUpDe(new PrepSqlDTO(XSSEscape.escapeEmpty(SqlFrameFastUtil.AUTHOR_DEL.replace("{authorizeIds}", ids))).withConn(dataSourceUtils, null));
//            } else {
//                userService.delResourceByRole(saveBatchForm);
//            }
//
//            // 插入数据
//            String sql = DbTypeUtil.checkOracle(dataSourceUtils) || DbTypeUtil.checkPostgre(dataSourceUtils) ?
//                    SqlFrameFastUtil.INSERT_AUTHORIZE2 : SqlFrameFastUtil.INSERT_AUTHORIZE;
//
//            String column_key = StringUtil.EMPTY, column_plceholder = StringUtil.EMPTY, column_value = TenantDataSourceUtil.getTenantColumn();
//            if (StringUtil.isNotEmpty(column_value)) {
//                column_key = StrPool.COMMA + configValueUtil.getMultiTenantColumn();
//                column_plceholder = ",?";
//            }
//            sql = sql.replace("%COLUMN_KEY%", column_key).replace("%COLUMN_PLACEHOLDER%", column_plceholder);
//            PrepSqlDTO dto = new PrepSqlDTO(sql).withConn(dataSourceUtils, null);
//            for (int i = 0; i < objectList.size(); i++) {
//                for (AuthorizeEntity entityItem : authorizeList) {
//                    List<Object> data = new LinkedList<>();
//                    data.add(RandomUtil.uuId());
//                    data.add(entityItem.getItemType());
//                    data.add(entityItem.getItemId());
//                    data.add(objectList.get(i).getObjectType());
//                    data.add(objectList.get(i).getObjectId());
//                    data.add(i);
//                    data.add(DateUtil.getNow());
//                    data.add(userInfo.getUserId());
//                    if (StringUtil.isNotEmpty(column_value)) {
//                        data.add(column_value);
//                    }
//                    dto.addMultiData(data);
//                }
//            }
//
//            JdbcUtil.creUpDeBatchOneSql(dto);

        } catch (Exception e) {
            e.printStackTrace();
            log.error("权限报错:" + e.getMessage());
        }
    }

    public void updateButton(List<ButtonModel> buttonModels,String[] strings,String tenantId) {
        List<ButtonModel> templateList = Optional.ofNullable(buttonModels).orElse(new ArrayList<>()).stream().filter(a->a.getTenantId()==null).collect(Collectors.toList());
        List<ButtonModel> tenantList = Optional.ofNullable(buttonModels).orElse(new ArrayList<>()).stream().filter(a->a.getTenantId()!=null).collect(Collectors.toList());
        Map<String,ButtonModel> modelMap = tenantList.stream().collect(Collectors.toMap(ButtonModel::getTemplateId,ButtonModel->ButtonModel));
        Map<String,ButtonModel> templatelMap = templateList.stream().collect(Collectors.toMap(ButtonModel::getId,ButtonModel->ButtonModel));
        baseMapper.updateByTenant("base_modulebutton",tenantId);
        List<ButtonModel> newButtonModels = new ArrayList<>();
        List<ButtonModel> updateButtonModels = new ArrayList<>();
        for (String id : strings) {
            ButtonModel buttonModelTenant = modelMap.get(id);
            if (buttonModelTenant==null){
                ButtonModel buttonModeltemplate = templatelMap.get(id);
                if (buttonModeltemplate!=null){
                    ButtonModel buttonModel = new ButtonModel();
                    BeanUtils.copyProperties(buttonModeltemplate,buttonModel);
                    buttonModel.setId(RandomUtil.uuId());
                    buttonModel.setTenantId(tenantId);
                    buttonModel.setTemplateId(buttonModeltemplate.getId());
                    buttonModel.setDeleteMark(0);
                    newButtonModels.add(buttonModel);
                }
            }else {
                buttonModelTenant.setDeleteMark(0);
                baseMapper.updateDeleteMarkByTenant("base_modulebutton",buttonModelTenant.getId());
                updateButtonModels.add(buttonModelTenant);
            }
        }
        if (CollectionUtil.isNotEmpty(newButtonModels)){
            baseMapper.insertBatch("base_modulebutton",newButtonModels);

        }

    }
    public void updateModule(List<ModuleModel> moduleModels,String[] strings,String tenantId) {
        List<ModuleModel> templateList = Optional.ofNullable(moduleModels).orElse(new ArrayList<>()).stream().filter(a->a.getTenantId()==null).collect(Collectors.toList());
        List<ModuleModel> tenantList = Optional.ofNullable(moduleModels).orElse(new ArrayList<>()).stream().filter(a->a.getTenantId()!=null).collect(Collectors.toList());
        Map<String,ModuleModel> modelMap = tenantList.stream().collect(Collectors.toMap(ModuleModel::getTemplateId,ModuleModel->ModuleModel));
        Map<String,ModuleModel> templatelMap = templateList.stream().collect(Collectors.toMap(ModuleModel::getId,ModuleModel->ModuleModel));
        baseMapper.updateByTenant("base_module",tenantId);
        List<ModuleModel> newModuleModels = new ArrayList<>();
        List<ModuleModel> updateModuleModels = new ArrayList<>();
        for (String id : strings) {
            ModuleModel moduleModelTenant = modelMap.get(id);
            if (moduleModelTenant==null){
                ModuleModel ModuleModeltemplate = templatelMap.get(id);
                if (ModuleModeltemplate!=null){
                    ModuleModel moduleModel = new ModuleModel();
                    BeanUtils.copyProperties(ModuleModeltemplate,moduleModel);
                    moduleModel.setId(RandomUtil.uuId());
                    moduleModel.setTenantId(tenantId);
                    moduleModel.setTemplateId(ModuleModeltemplate.getId());
                    moduleModel.setDeleteMark(0);
                    newModuleModels.add(moduleModel);
                }
            }else {
                moduleModelTenant.setDeleteMark(0);
                baseMapper.updateDeleteMarkByTenant("base_module",moduleModelTenant.getId());
                updateModuleModels.add(moduleModelTenant);
            }
        }
        if (CollectionUtil.isNotEmpty(newModuleModels)){
            baseMapper.insertBatch("base_module",newModuleModels);
        }

    }
    public void updateColumn(List<ColumnModel> columnModelc,String[] strings,String tenantId) {
        List<ColumnModel> templateList = Optional.ofNullable(columnModelc).orElse(new ArrayList<>()).stream().filter(a->a.getTenantId()==null).collect(Collectors.toList());
        List<ColumnModel> tenantList = Optional.ofNullable(columnModelc).orElse(new ArrayList<>()).stream().filter(a->a.getTenantId()!=null).collect(Collectors.toList());
        Map<String,ColumnModel> modelMap = tenantList.stream().collect(Collectors.toMap(ColumnModel::getTemplateId,ModuleModel->ModuleModel));
        Map<String,ColumnModel> templatelMap = templateList.stream().collect(Collectors.toMap(ColumnModel::getId,ModuleModel->ModuleModel));
        baseMapper.updateByTenant("base_modulecolumn",tenantId);
        List<ColumnModel> newModuleModels = new ArrayList<>();
        List<ColumnModel> updateModuleModels = new ArrayList<>();
        for (String id : strings) {
            ColumnModel columnModellTenant = modelMap.get(id);
            if (columnModellTenant==null){
                ColumnModel columnModeltemplate = templatelMap.get(id);
                if (columnModeltemplate!=null){
                    ColumnModel columnModel = new ColumnModel();
                    BeanUtils.copyProperties(columnModeltemplate,columnModel);
                    columnModel.setId(RandomUtil.uuId());
                    columnModel.setTenantId(tenantId);
                    columnModel.setTemplateId(columnModeltemplate.getId());
                    columnModel.setDeleteMark(0);
                    newModuleModels.add(columnModel);
                }
            }else {
                columnModellTenant.setDeleteMark(0);
                baseMapper.updateDeleteMarkByTenant("base_modulecolumn",columnModellTenant.getId());
                updateModuleModels.add(columnModellTenant);
            }
        }
        if (CollectionUtil.isNotEmpty(newModuleModels)){
            baseMapper.insertBatch("base_modulecolumn",newModuleModels);
        }
    }
    public void updateResource(List<ResourceModel> resourceModels,String[] strings,String tenantId) {
        List<ResourceModel> templateList = Optional.ofNullable(resourceModels).orElse(new ArrayList<>()).stream().filter(a->a.getTenantId()==null).collect(Collectors.toList());
        List<ResourceModel> tenantList = Optional.ofNullable(resourceModels).orElse(new ArrayList<>()).stream().filter(a->a.getTenantId()!=null).collect(Collectors.toList());
        Map<String,ResourceModel> modelMap = tenantList.stream().collect(Collectors.toMap(ResourceModel::getTemplateId,ResourceModel->ResourceModel));
        Map<String,ResourceModel> templatelMap = templateList.stream().collect(Collectors.toMap(ResourceModel::getId,ResourceModel->ResourceModel));
        baseMapper.updateByTenant("base_moduledataauthorizescheme",tenantId);
        List<ResourceModel> newResourceModels = new ArrayList<>();
        List<ResourceModel> updateResourceModels = new ArrayList<>();
        for (String id : strings) {
            ResourceModel resourceModelTenant = modelMap.get(id);
            if (resourceModelTenant==null){
                ResourceModel resourceModeltemplate = templatelMap.get(id);
                if (resourceModeltemplate!=null){
                    ResourceModel resourceModel = new ResourceModel();
                    BeanUtils.copyProperties(resourceModeltemplate,resourceModel);
                    resourceModel.setId(RandomUtil.uuId());
                    resourceModel.setTenantId(tenantId);
                    resourceModel.setTemplateId(resourceModeltemplate.getId());
                    resourceModel.setDeleteMark(0);
                    newResourceModels.add(resourceModel);
                }
            }else {
                resourceModelTenant.setDeleteMark(0);
                baseMapper.updateDeleteMarkByTenant("base_moduledataauthorizescheme",resourceModelTenant.getId());
                updateResourceModels.add(resourceModelTenant);
            }
        }
        if (CollectionUtil.isNotEmpty(newResourceModels)){
            baseMapper.insertBatch("base_moduledataauthorizescheme",newResourceModels);
        }

    }
    public void updateForm(List<ModuleFormModel> moduleFormModels,String[] strings,String tenantId) {
        List<ModuleFormModel> templateList = Optional.ofNullable(moduleFormModels).orElse(new ArrayList<>()).stream().filter(a->a.getTenantId()==null).collect(Collectors.toList());
        List<ModuleFormModel> tenantList = Optional.ofNullable(moduleFormModels).orElse(new ArrayList<>()).stream().filter(a->a.getTenantId()!=null).collect(Collectors.toList());
        Map<String,ModuleFormModel> modelMap = tenantList.stream().collect(Collectors.toMap(ModuleFormModel::getTemplateId,ModuleFormModel->ModuleFormModel));
        Map<String,ModuleFormModel> templatelMap = templateList.stream().collect(Collectors.toMap(ModuleFormModel::getId,ModuleFormModel->ModuleFormModel));
        baseMapper.updateByTenant("base_moduleform",tenantId);
        List<ModuleFormModel> newModuleFormModels = new ArrayList<>();
        List<ModuleFormModel> updateModuleFormModels = new ArrayList<>();
        for (String id : strings) {
            ModuleFormModel moduleFormModelTenant = modelMap.get(id);
            if (moduleFormModelTenant==null){
                ModuleFormModel moduleFormModeltemplate = templatelMap.get(id);
                if (moduleFormModeltemplate!=null){
                    ModuleFormModel moduleFormModel = new ModuleFormModel();
                    BeanUtils.copyProperties(moduleFormModeltemplate,moduleFormModel);
                    moduleFormModel.setId(RandomUtil.uuId());
                    moduleFormModel.setTenantId(tenantId);
                    moduleFormModel.setTemplateId(moduleFormModeltemplate.getId());
                    moduleFormModel.setDeleteMark(0);
                    newModuleFormModels.add(moduleFormModel);
                }
            }else {
                moduleFormModelTenant.setDeleteMark(0);
                baseMapper.updateDeleteMarkByTenant("base_moduleform",moduleFormModelTenant.getId());
                updateModuleFormModels.add(moduleFormModelTenant);
            }
        }
        if (CollectionUtil.isNotEmpty(newModuleFormModels)){
            baseMapper.insertBatch("base_moduleform",newModuleFormModels);
        }

    }
    public void updateSystemIds(List<SystemBaeModel> systemId, String[] strings, String tenantId) {

        List<SystemBaeModel> templateList = Optional.ofNullable(systemId).orElse(new ArrayList<>()).stream().filter(a->a.getTenantId()==null).collect(Collectors.toList());
        List<SystemBaeModel> tenantList = Optional.ofNullable(systemId).orElse(new ArrayList<>()).stream().filter(a->a.getTenantId()!=null).collect(Collectors.toList());
        Map<String,SystemBaeModel> modelMap = tenantList.stream().collect(Collectors.toMap(SystemBaeModel::getTemplateId,SystemBaeModel->SystemBaeModel));
        Map<String,SystemBaeModel> templatelMap = templateList.stream().collect(Collectors.toMap(SystemBaeModel::getId,SystemBaeModel->SystemBaeModel));
        baseMapper.updateByTenant("base_system",tenantId);
        List<SystemBaeModel> newSystemBaeModels = new ArrayList<>();
        List<SystemBaeModel> updateSystemBaeModels = new ArrayList<>();
        for (String id : strings) {
            SystemBaeModel systemBaeModelTenant = modelMap.get(id);
            if (systemBaeModelTenant==null){
                SystemBaeModel systemBaeModelTemplate = templatelMap.get(id);
                if (systemBaeModelTemplate!=null){
                    SystemBaeModel systemModel = new SystemBaeModel();
                    BeanUtils.copyProperties(systemBaeModelTemplate,systemModel);
                    systemModel.setId(RandomUtil.uuId());
                    systemModel.setTenantId(tenantId);
                    systemModel.setTemplateId(systemBaeModelTemplate.getId());
                    systemModel.setDeleteMark(0);
                    systemModel.setEnabledMark(1);
                    newSystemBaeModels.add(systemModel);
                }
            }else {
                systemBaeModelTenant.setDeleteMark(0);
                baseMapper.updateDeleteMarkByTenant("base_system",systemBaeModelTenant.getId());
                updateSystemBaeModels.add(systemBaeModelTenant);
            }
        }
        if (CollectionUtil.isNotEmpty(newSystemBaeModels)){
            baseMapper.insertBatch("base_system",newSystemBaeModels);
        }

    }
    public void updateDictionary(List<DictionaryTypeVO> dictionaryTypes, String[] strings, String tenantId) {

        List<DictionaryTypeVO> templateList = Optional.ofNullable(dictionaryTypes).orElse(new ArrayList<>()).stream().filter(a->a.getTenantId()==null).collect(Collectors.toList());
        List<DictionaryTypeVO> tenantList = Optional.ofNullable(dictionaryTypes).orElse(new ArrayList<>()).stream().filter(a->a.getTenantId()!=null).collect(Collectors.toList());
        Map<String,DictionaryTypeVO> modelMap = tenantList.stream().collect(Collectors.toMap(DictionaryTypeVO::getTemplateId,DictionaryTypeVO->DictionaryTypeVO));
        Map<String,DictionaryTypeVO> templatelMap = templateList.stream().collect(Collectors.toMap(DictionaryTypeVO::getId,DictionaryTypeVO->DictionaryTypeVO));
        baseMapper.updateByTenant("base_dictionarytype",tenantId);
        List<DictionaryTypeVO> news = new ArrayList<>();
        List<DictionaryTypeVO> updates = new ArrayList<>();
        for (String id : strings) {
            DictionaryTypeVO dictionaryTypeVOTenant = modelMap.get(id);
            if (dictionaryTypeVOTenant==null){
                DictionaryTypeVO dictionaryTypeVOTemplate = templatelMap.get(id);
                if (dictionaryTypeVOTemplate!=null){
                    DictionaryTypeVO dictionaryType = new DictionaryTypeVO();
                    BeanUtils.copyProperties(dictionaryTypeVOTemplate,dictionaryType);
                    dictionaryType.setId(RandomUtil.uuId());
                    dictionaryType.setTenantId(tenantId);
                    dictionaryType.setTemplateId(dictionaryTypeVOTemplate.getId());
                    dictionaryType.setDeleteMark(0);
                    news.add(dictionaryType);
                }
            }else {
                dictionaryTypeVOTenant.setDeleteMark(0);
                baseMapper.updateDeleteMarkByTenant("base_dictionarytype",dictionaryTypeVOTenant.getId());
                updates.add(dictionaryTypeVOTenant);
            }
        }
        if (CollectionUtil.isNotEmpty(news)){
            baseMapper.insertBatch("base_dictionarytype",news);
        }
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

}
