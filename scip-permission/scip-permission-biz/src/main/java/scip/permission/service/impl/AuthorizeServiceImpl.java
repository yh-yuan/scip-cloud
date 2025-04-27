package scip.permission.service.impl;


import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.formula.functions.T;
import org.mybatis.dynamic.sql.SqlBuilder;
import org.mybatis.dynamic.sql.SqlColumn;
import org.mybatis.dynamic.sql.SqlTable;
import org.mybatis.dynamic.sql.VisitableCondition;
import org.mybatis.dynamic.sql.select.QueryExpressionDSL;
import org.mybatis.dynamic.sql.select.SelectModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import scip.base.SysConfigApi;
import scip.base.SystemApi;
import scip.base.UserInfo;
import scip.base.entity.InterfaceOauthEntity;
import scip.base.entity.SystemEntity;
import scip.base.model.advancedquery.OnlineDynamicSqlModel;
import scip.base.model.base.SystemBaeModel;
import scip.base.model.button.ButtonModel;
import scip.base.model.column.ColumnModel;
import scip.base.model.dictionarytype.DictionaryTypeVO;
import scip.base.model.engineForm.EngineFormModel;
import scip.base.model.form.ModuleFormModel;
import scip.base.model.module.ModuleModel;
import scip.base.model.resource.ResourceModel;
import scip.base.util.PermissionFutureUtil;
import scip.config.ConfigValueUtil;
import scip.config.ScipOauthConfig;
import scip.database.model.dto.PrepSqlDTO;
import scip.database.sql.util.SqlFrameFastUtil;
import scip.database.util.DataSourceUtil;
import scip.database.util.DbTypeUtil;
import scip.database.util.JdbcUtil;
import scip.emnus.SearchMethodEnum;
import scip.permission.constant.AuthorizeConst;
import scip.permission.entity.AuthorizeEntity;
import scip.permission.entity.OrganizeAdministratorEntity;
import scip.permission.entity.RoleEntity;
import scip.permission.entity.UserRelationEntity;
import scip.permission.mapper.AuthorizeMapper;
import scip.permission.model.authorize.*;
import scip.permission.service.*;
import scip.util.*;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 操作权限
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Slf4j
@Service
@DSTransactional
public class AuthorizeServiceImpl extends ServiceImpl<AuthorizeMapper, AuthorizeEntity> implements AuthorizeService {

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
    private AuthorizeService authorizeService;

    @Autowired
    private ConfigValueUtil configValueUtil;
    @Autowired
    private SystemApi systemApi;
    @Autowired
    private SysConfigApi sysconfigApi;
    @Autowired
    private ScipOauthConfig scipOauthConfig;

    private Snowflake snowflake = new Snowflake(5, 5);

    @Value("${spring.cloud.nacos.discovery.server-addr}")
    private String server_addr;



    @Override
    public AuthorizeVO getAuthorize(boolean isCache, String appId, String clientSecret) throws Exception {
        // 是否从缓冲里面获取权限
        if (isCache) {
            return getCacheAuthor(userProvider.get(),appId,clientSecret);
        } else {
            return getAuthorize(userProvider.get(),appId,clientSecret);
        }
    }

    private AuthorizeVO getCacheAuthor(UserInfo userInfo, String appId, String clientSecret) throws Exception {
        // 是否从缓冲里面获取权限
        String cacheKey = cacheKeyUtil.getUserAuthorize() + userInfo.getUserId();
        if (!redisUtil.exists(cacheKey)) {
            AuthorizeVO authorizeModel = getAuthorize(userInfo,appId,clientSecret);
            if (authorizeModel.getModuleList().size() != 0) {
                redisUtil.insert(cacheKey, authorizeModel, 60);
            }
            return authorizeModel;
        } else {
            return JsonUtil.getJsonToBean(redisUtil.getString(cacheKey).toString(), AuthorizeVO.class);
        }
    }

    // 新增权限类型映射表（类级别）
    private static final Map<String, Function<String, List<?>>> PERMISSION_QUERY_MAP = new HashMap<>();


    private <T> CompletableFuture<List<T>> getPermissionAsync(
            String type, UserInfo userInfo, String roleIdsStr, Executor executor) {
        switch (type) {
            case AuthorizeConst.SYSTEM:
                return CompletableFuture.supplyAsync(() -> {
                    UserProvider.setLocalLoginUser(userInfo);
                    return (List<T>)this.baseMapper.findSystem(roleIdsStr);
                    }, executor);
            case AuthorizeConst.BUTTON:
                return CompletableFuture.supplyAsync(() -> {
                    UserProvider.setLocalLoginUser(userInfo);
                    return (List<T>) this.baseMapper.findButton(roleIdsStr);
                }, executor);
            case AuthorizeConst.COLUMN:
                return CompletableFuture.supplyAsync(() -> {
                    UserProvider.setLocalLoginUser(userInfo);
                    return (List<T>) this.baseMapper.findColumn(roleIdsStr);
                }, executor);
            case AuthorizeConst.FROM:
                return CompletableFuture.supplyAsync(() -> {
                    UserProvider.setLocalLoginUser(userInfo);
                    return (List<T>) this.baseMapper.findForms(roleIdsStr);
                }, executor);
            case AuthorizeConst.MODULE:
                return CompletableFuture.supplyAsync(() -> {
                    UserProvider.setLocalLoginUser(userInfo);
                    return (List<T>)this.baseMapper.findModule(roleIdsStr);
                }, executor);
            case AuthorizeConst.RESOURCE:
                return CompletableFuture.supplyAsync(() -> {
                    UserProvider.setLocalLoginUser(userInfo);
                    return (List<T>)this.baseMapper.findResource(roleIdsStr);
                }, executor);
            case AuthorizeConst.ENGINE:
                return CompletableFuture.supplyAsync(() -> {
                    UserProvider.setLocalLoginUser(userInfo);
                    return (List<T>) this.baseMapper.findEngineForm(roleIdsStr);
                }, executor);
        }
        throw new IllegalArgumentException("没有该类型权限");
    }

    private <T> CompletableFuture<List<T>> getAdminPermissionAsync(
            String type, Executor executor) {
        switch (type) {
            case AuthorizeConst.SYSTEM:
                return CompletableFuture.supplyAsync(() ->
                        (List<T>)JsonUtil.getJsonToList(systemApi.getList(null, true), SystemBaeModel.class), executor);
            case AuthorizeConst.BUTTON:
                return CompletableFuture.supplyAsync(() -> (List<T>)this.baseMapper.findButtonAdmin(1), executor);
            case AuthorizeConst.COLUMN:
                return CompletableFuture.supplyAsync(() -> (List<T>)this.baseMapper.findColumnAdmin(1), executor);
            case AuthorizeConst.FROM:
                return CompletableFuture.supplyAsync(() -> (List<T>)this.baseMapper.findFormsAdmin(1), executor);
            case AuthorizeConst.MODULE:
                return CompletableFuture.supplyAsync(() -> (List<T>)this.baseMapper.findModuleAdmin(1), executor);
            case AuthorizeConst.RESOURCE:
                return CompletableFuture.supplyAsync(() -> (List<T>)this.baseMapper.findResourceAdmin(1), executor);
            case AuthorizeConst.ENGINE:
                return CompletableFuture.supplyAsync(() -> (List<T>)this.baseMapper.findEngineFormAdmin(1), executor);
        }
        throw new IllegalArgumentException("没有该类型权限");
    }


    @Override
    public AuthorizeVO getAuthorize(UserInfo userInfo, String appId, String clientSecret) throws Exception {
        List<ModuleModel> moduleList = new ArrayList<>();
        List<ButtonModel> buttonList = new ArrayList<>();
        List<ColumnModel> columnList = new ArrayList<>();
        List<ResourceModel> resourceList = new ArrayList<>();
        List<ModuleFormModel> formsList = new ArrayList<>();
        List<EngineFormModel> engineFormList = new ArrayList<>();
        List<SystemBaeModel> systemList = new ArrayList<>();
        List<DictionaryTypeVO> dictionaryList = new ArrayList<>();

        Boolean isAdmin = userInfo.getIsAdministrator();
        ExecutorService executor = Executors.newFixedThreadPool(7);
        PermissionFutureUtil futures = new PermissionFutureUtil();
        if (!isAdmin) {
            List<String> roleIds = new ArrayList<>();
            roleService.getRoleIdsByCurrentUser(userInfo.getOrganizeId()).forEach(role -> {
                RoleEntity info = roleService.getInfo(role);
                //判断角色状态是否为有效，显示当前组织内角色的并集
                if (info != null && info.getEnabledMark() == 1) {
                    roleIds.add("'" + role + "'");
                }
            });
            if (roleIds.size() != 0) {
                String roleIdsStr = String.join(",", roleIds);
                futures.setSystemFuture(getPermissionAsync(AuthorizeConst.SYSTEM, userInfo, roleIdsStr, executor));
                futures.setButtonFuture(getPermissionAsync(AuthorizeConst.BUTTON, userInfo, roleIdsStr, executor));
                futures.setColumnFuture(getPermissionAsync(AuthorizeConst.COLUMN, userInfo, roleIdsStr, executor));
                futures.setModuleFuture(getPermissionAsync(AuthorizeConst.MODULE, userInfo, roleIdsStr, executor));
                futures.setResourceFuture(getPermissionAsync(AuthorizeConst.RESOURCE, userInfo, roleIdsStr, executor));
                futures.setFormsFuture(getPermissionAsync(AuthorizeConst.FROM, userInfo, roleIdsStr, executor));
                futures.setEngineFormFuture(getPermissionAsync(AuthorizeConst.ENGINE, userInfo, roleIdsStr, executor));
            }

        } else {
            futures.setSystemFuture(getAdminPermissionAsync(AuthorizeConst.SYSTEM, executor));
            futures.setButtonFuture(getAdminPermissionAsync(AuthorizeConst.BUTTON, executor));
            futures.setColumnFuture(getAdminPermissionAsync(AuthorizeConst.COLUMN, executor));
            futures.setModuleFuture(getAdminPermissionAsync(AuthorizeConst.MODULE, executor));
            futures.setResourceFuture(getAdminPermissionAsync(AuthorizeConst.RESOURCE, executor));
            futures.setFormsFuture(getAdminPermissionAsync(AuthorizeConst.FROM, executor));
            futures.setEngineFormFuture(getAdminPermissionAsync(AuthorizeConst.ENGINE, executor));
        }
        CompletableFuture.allOf(futures.getSystemFuture(), futures.getModuleFuture()).join();
        systemList = futures.getSystemFuture().get();
        moduleList = futures.getModuleFuture().get();
        /**
         *  带秘钥的情况 从系统表获取url地址
         */

//        String url = "";

        Map<String, InterfaceOauthEntity> map = new HashMap<>();
        List<String> ids = Optional.ofNullable(systemList).orElse(new ArrayList<>()).stream().filter(a -> StringUtil.isNotEmpty(a.getInterfaceoauthId())).map(SystemBaeModel::getInterfaceoauthId).collect(Collectors.toList());
        List<InterfaceOauthEntity> interfaceOauthEntities = sysconfigApi.getListByIds();
        if (CollectionUtil.isNotEmpty(ids)) {

            map = Optional.ofNullable(interfaceOauthEntities).orElse(new ArrayList<>()).stream().collect(Collectors.toMap(InterfaceOauthEntity::getId, InterfaceOauthEntity -> InterfaceOauthEntity));
        }
        /**
         *  1、带秘钥的情况 地址是用id和secret查base_system配的urlAddress
         *  2、不带秘钥的情况 菜单类型页面 地址是用base_system的urlAddress
         *  3、带秘钥的情况 菜单类型功能 是外部系统 地址是用配置文件里的地址
         */
        String token = "bearer " + StpUtil.getTokenValue();
        List<SystemEntity>systems= systemApi.getList("",true);
        Map<String,SystemEntity> systemMap= systems.stream().collect(Collectors.toMap(SystemEntity::getId,item->item));
        Map<String,SystemBaeModel> systemBaeModelMap = Optional.ofNullable(systemList)
                .orElse(new ArrayList<>())
                .stream()
                .collect(Collectors.toMap(SystemBaeModel::getId,SystemBaeModel->SystemBaeModel));
        for (ModuleModel model : moduleList) {
            SystemBaeModel currentModel=  systemBaeModelMap.get(model.getSystemId());
             String systemUrl="";
            // 本平台
            if (StringUtil.isEmpty(clientSecret)) {
                if (!ObjectUtils.isEmpty(model.getType()) && model.getType() == 2) { // 菜单类型-页面
//                    SystemEntity systemEntity = systemApi.getInfoById(model.getSystemId());
                    SystemEntity systemEntity = systemMap.get(model.getSystemId());
                     // 不是主平台并且链接不为空
                    if (!ObjectUtils.isEmpty(systemEntity) && !ObjectUtils.isEmpty(systemEntity.getUrlAddress())&& systemEntity.getIsMain().equals(0)) {

                        if(model.getCategory().equals("App")){
                            systemUrl=systemEntity.getAppAddress();
                            model.setUrlAddress(systemUrl+"?token="+token+"&url=/"+model.getUrlAddress());
                        }else {
                            systemUrl = systemEntity.getUrlAddress();
                            model.setUrlAddress(systemUrl+ "/" + model.getUrlAddress());
                        }
//                        model.setUrlAddress(systemUrl+ "/" + model.getUrlAddress()+"?token="+token);

                                model.setLinkTarget("_self");
                        // 在本平台打开采用外链+内嵌的形式
                        model.setType(7);
                    }
                }
            }
            else {
                String platUrl = scipOauthConfig.getScipFrontDomain();
                if(model.getCategory().equals("App")) {
                    String appUrl = scipOauthConfig.getScipAppDomain();
                    systemUrl = appUrl;
                }else {
                    systemUrl = platUrl;
                }
                //其他平台
                if (model.getType() == 3) { // 菜单类型-功能
                    model.setType(7);
                    model.setLinkTarget("_self");
                    model.setUrlAddress(systemUrl + "/" + model.getUrlAddress());
                }
                if(model.getType()==7){
                    if(model.getUrlAddress().startsWith("/")){
                        model.setUrlAddress(systemUrl +  model.getUrlAddress());
                    }
                }
            }
            if(ObjectUtil.isNotEmpty(currentModel)&& StringUtils.isNotBlank(systemUrl) &&systemUrl.startsWith("http")) {
                InterfaceOauthEntity interfaceOauthEntity = map.get(currentModel.getInterfaceoauthId());
                if (ObjectUtil.isNotEmpty(interfaceOauthEntity)) {
                    String str = interfaceOauthEntity.getAppId() + ":" + interfaceOauthEntity.getAppSecret() + ":" + userInfo.getId();
//                    String str =  userInfo.getId();
                    // 编码
                    String encodedString = DesUtil.base64Encode(str);

                    model.setKey(encodedString);
                }
            }
        }
        CompletableFuture.allOf(futures.getButtonFuture(),futures.getColumnFuture(),futures.getResourceFuture(),futures.getFormsFuture(),futures.getEngineFormFuture()).join();
        buttonList = futures.getButtonFuture().get();
        resourceList = futures.getResourceFuture().get();
        formsList = futures.getFormsFuture().get();
        engineFormList = futures.getEngineFormFuture().get();
        columnList = futures.getColumnFuture().get();
        executor.shutdown();
        return new AuthorizeVO(moduleList, buttonList, columnList, resourceList, formsList, engineFormList, systemList, null, null);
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
            UserInfo userInfo = userProvider.get();

            List<AuthorizeEntity> objectList = new ArrayList<>();
            List<AuthorizeEntity> authorizeList = new ArrayList<>();
            // 设置权限归属对象
            setEntity(saveBatchForm.getUserIds(), AuthorizeConst.USER, objectList, true, userInfo.getTenantId());
            setEntity(saveBatchForm.getPositionIds(), AuthorizeConst.POSITION, objectList, true, userInfo.getTenantId());
            setEntity(saveBatchForm.getRoleIds(), AuthorizeConst.ROLE, objectList, true, userInfo.getTenantId());
            // 设置权限模块
            setEntity(saveBatchForm.getButton(), AuthorizeConst.BUTTON, authorizeList, false, userInfo.getTenantId());
            setEntity(saveBatchForm.getModule(), AuthorizeConst.MODULE, authorizeList, false, userInfo.getTenantId());
            setEntity(saveBatchForm.getColumn(), AuthorizeConst.COLUMN, authorizeList, false, userInfo.getTenantId());
            setEntity(saveBatchForm.getResource(), AuthorizeConst.RESOURCE, authorizeList, false, userInfo.getTenantId());
            setEntity(saveBatchForm.getForm(), AuthorizeConst.FROM, authorizeList, false, userInfo.getTenantId());
            setEntity(saveBatchForm.getSystemIds(), AuthorizeConst.SYSTEM, authorizeList, false, userInfo.getTenantId());

            // 删除角色相关信息
            List<String> objectIdAll = objectList.stream().map(AuthorizeEntity::getObjectId).collect(Collectors.toList());

            userService.delCurRoleUser(objectIdAll);
            if (!isBatch) {
                String ids = String.join(",", objectIdAll);
                JdbcUtil.creUpDe(new PrepSqlDTO(XSSEscape.escapeEmpty(SqlFrameFastUtil.AUTHOR_DEL.replace("{authorizeIds}", ids))).withConn(dataSourceUtils, null));
            } else {
                String ids = String.join(",", objectIdAll);
                if(!ObjectUtils.isEmpty(ids)){
                    String[] split = ids.split(",");
                    for(String objectId: split) {
                        RoleEntity role = roleService.getById(objectId);
                        if(!ObjectUtils.isEmpty(role) && !role.getEnCode().equals("TENANTADMIN")){
                            QueryWrapper<AuthorizeEntity> queryWrapper = new QueryWrapper<>();
                            queryWrapper.lambda().eq(AuthorizeEntity::getObjectId, objectId);
                            queryWrapper.lambda().notIn(AuthorizeEntity::getItemType,"portal");
                            authorizeService.remove(queryWrapper);
                        }
                    }
                }
                userService.delResourceByRole(saveBatchForm);
            }

            // 插入数据
            String sql = DbTypeUtil.checkOracle(dataSourceUtils) || DbTypeUtil.checkPostgre(dataSourceUtils) ?
                    SqlFrameFastUtil.INSERT_AUTHORIZE2 : SqlFrameFastUtil.INSERT_AUTHORIZE;

//            String column_key = StringUtil.EMPTY, column_plceholder = StringUtil.EMPTY, column_value = TenantDataSourceUtil.getTenantColumn();
            String column_key = StringUtil.EMPTY, column_plceholder = StringUtil.EMPTY, column_value = userInfo.getTenantId();
            if (StringUtil.isNotEmpty(column_value)) {
                column_key = StrPool.COMMA + configValueUtil.getMultiTenantColumn();
                column_plceholder = ",?";
            }
            sql = sql.replace("%COLUMN_KEY%", column_key).replace("%COLUMN_PLACEHOLDER%", column_plceholder);
            PrepSqlDTO dto = new PrepSqlDTO(sql).withConn(dataSourceUtils, null);
            for (int i = 0; i < objectList.size(); i++) {
                for (AuthorizeEntity entityItem : authorizeList) {
                    List<Object> data = new LinkedList<>();
                    data.add(RandomUtil.uuId());
                    data.add(entityItem.getItemType());
                    data.add(entityItem.getItemId());
                    data.add(objectList.get(i).getObjectType());
                    data.add(objectList.get(i).getObjectId());
                    data.add(i);
                    data.add(DateUtil.getNow());
                    data.add(userInfo.getUserId());
                    if (StringUtil.isNotEmpty(column_value)) {
                        data.add(column_value);
                    }
                    dto.addMultiData(data);
                }
            }
            JdbcUtil.creUpDeBatchOneSql(dto);

        } catch (Exception e) {
            e.printStackTrace();
            log.error("权限报错:" + e.getMessage());
        }
    }

    /**
     * 权限
     */
    private void setEntity(String[] ids, String type, List<AuthorizeEntity> entityList, Boolean objectFlag, String tenantId) {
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
                if (!ObjectUtils.isEmpty(tenantId)) {
                    entity.setTenantId(tenantId);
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
    public Boolean existByObjId(String objectId, String tenantId) {
        QueryWrapper<AuthorizeEntity> queryWrapper = new QueryWrapper<>();
        if (tenantId != null && !"".equals(tenantId) && !"null".equals(tenantId)) {
            queryWrapper.lambda().eq(AuthorizeEntity::getTenantId, tenantId);
        }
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
    public List<AuthorizeEntity> getListByItem(String itemType, String objectType) {
        QueryWrapper<AuthorizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(!ObjectUtils.isEmpty(itemType), AuthorizeEntity::getItemType, itemType);
        queryWrapper.lambda().eq(!ObjectUtils.isEmpty(objectType), AuthorizeEntity::getObjectType, objectType);
        List<AuthorizeEntity> list = this.list(queryWrapper);
        return list;
    }

    @Override
    public List<AuthorizeEntity> getListByTenantId(String itemId, String itemType, String objectType, String tenantId) {
        QueryWrapper<AuthorizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(AuthorizeEntity::getItemId, itemId);
        queryWrapper.lambda().eq(!ObjectUtils.isEmpty(itemType), AuthorizeEntity::getItemType, itemType);
        queryWrapper.lambda().eq(!ObjectUtils.isEmpty(objectType), AuthorizeEntity::getObjectType, objectType);
        queryWrapper.lambda().eq(!ObjectUtils.isEmpty(tenantId), AuthorizeEntity::getTenantId, tenantId);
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
    public byte[] getCondition(AuthorizeConditionModel conditionModel) throws Exception {
        QueryWrapper<T> queryWhere = new QueryWrapper<>();
        String moduleId = conditionModel.getModuleId();
        String tableName = conditionModel.getTableName();
        UserInfo userInfo = userProvider.get();
        AuthorizeVO model = this.getAuthorize(true, "", "");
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
    public byte[] getConditionSql(String moduleId, String tableName, QueryExpressionDSL<SelectModel>.QueryExpressionWhereBuilder from, List<OnlineDynamicSqlModel> sqlModelList) throws Exception {
        UserInfo userInfo = userProvider.get();
        AuthorizeVO model = this.getAuthorize(true, "","" );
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
                    if (conditionItem.getLogic().equalsIgnoreCase("and")) {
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
        this.baseMapper.deleteByItemIdAndObjectIdInAndObjectType(itemId, Arrays.asList(objectIds), objectType);
    }

    @Override
    public List<AuthorizeEntity> getListByObjectType(String objectType, String type) {
        QueryWrapper<AuthorizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(AuthorizeEntity::getObjectType, objectType).eq(AuthorizeEntity::getItemType, type);
        return this.list(queryWrapper);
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
    public List<EngineFormModel> findEngineForm(String objectId) {
        return this.baseMapper.findEngineForm(objectId);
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

    @Override
    public List<EngineFormModel> findEngineFormAdmin(Integer mark) {
        return this.baseMapper.findEngineFormAdmin(mark);
    }

    @Override
    public List<ButtonModel> findButtonAdminByTenant(String mark, String tenantId) {
        return this.baseMapper.findButtonAdminByTenant(mark, tenantId);
    }

    @Override
    public List<ColumnModel> findColumnAdminByTenant(String mark, String tenantId) {
        return this.baseMapper.findColumnAdminByTenant(mark, tenantId);
    }

    @Override
    public List<ResourceModel> findResourceAdminByTenant(String mark, String tenantId) {
        return this.baseMapper.findResourceAdminByTenant(mark, tenantId);
    }

    @Override
    public List<ModuleFormModel> findFormsAdminByTenant(String mark, String tenantId) {
        return this.baseMapper.findFormsAdminByTenant(mark, tenantId);
    }

}
