package scip.permission.util;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.mybatis.dynamic.sql.*;
import org.mybatis.dynamic.sql.render.RenderingStrategies;
import org.mybatis.dynamic.sql.where.WhereApplier;
import scip.base.SystemApi;
import scip.base.UserInfo;
import scip.base.model.advancedquery.OnlineDynamicSqlModel;
import scip.base.model.base.SystemBaeModel;
import scip.base.model.button.ButtonModel;
import scip.base.model.column.ColumnModel;
import scip.base.model.engineForm.EngineFormModel;
import scip.base.model.form.ModuleFormModel;
import scip.base.model.land.ProjectModel;
import scip.base.model.module.ModuleModel;
import scip.base.model.resource.ResourceModel;
import scip.emnus.SearchMethodEnum;
import scip.permission.AuthorizeApi;
import scip.permission.OrganizeAdminTratorApi;
import scip.permission.OrganizeApi;
import scip.permission.RoleApi;
import scip.permission.entity.OrganizeAdministratorEntity;
import scip.permission.entity.RoleEntity;
import scip.permission.model.authorize.AuthorizeConditionEnum;
import scip.permission.model.authorize.AuthorizeConditionModel;
import scip.permission.model.authorize.AuthorizeVO;
import scip.permission.model.authorize.ConditionModel;
import scip.util.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;
import org.mybatis.dynamic.sql.select.QueryExpressionDSL;
import org.mybatis.dynamic.sql.select.SelectModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.sql.Array;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 获取权限信息工具类
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Slf4j
@Component
public class AuthorizeUtil {

    @Autowired
    public OrganizeApi organizeApi;
    @Autowired
    private CacheKeyUtil cacheKeyUtil;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private RoleApi roleApi;
    @Autowired
    private SystemApi systemApi;
    @Autowired
    private UserProvider userProvider;
    @Autowired
    private OrganizeAdminTratorApi organizeAdminIsTratorApi;
    @Autowired
    private AuthorizeApi authorizeApi;

    public AuthorizeVO getAuthorize(boolean isCache) {
        // 是否从缓冲里面获取权限
        if (isCache) {
            return getCacheAuthor(userProvider.get());
        } else {
            return getAuthorize(userProvider.get());
        }
    }

    private AuthorizeVO getCacheAuthor(UserInfo userInfo) {
        // 是否从缓冲里面获取权限
        String cacheKey = cacheKeyUtil.getUserAuthorize() + userInfo.getUserId();
        if (!redisUtil.exists(cacheKey)) {
            AuthorizeVO authorizeModel = getAuthorize(userInfo);
            if (authorizeModel.getModuleList().size() != 0) {
                redisUtil.insert(cacheKey, authorizeModel, 60);
            }
            return authorizeModel;
        } else {
            return JsonUtil.getJsonToBean(redisUtil.getString(cacheKey).toString(), AuthorizeVO.class);
        }
    }

    public AuthorizeVO getAuthorize(UserInfo userInfo) {
        List<ModuleModel> moduleList = new ArrayList<>();
        List<ButtonModel> buttonList = new ArrayList<>();
        List<ColumnModel> columnList = new ArrayList<>();
        List<ResourceModel> resourceList = new ArrayList<>();
        List<ModuleFormModel> formsList = new ArrayList<>();
        List<EngineFormModel> engineFormList = new ArrayList<>();
        List<SystemBaeModel> systemList = new ArrayList<>();
        Boolean isAdmin = userInfo.getIsAdministrator();
        if (!isAdmin) {
            List<String> roleIds = new ArrayList<>();
            roleApi.getRoleIdsByCurrentUser().forEach(role -> {
                RoleEntity info = roleApi.getInfoById(role);
                //判断角色状态是否为有效，显示当前组织内角色的并集
                if (info != null && info.getEnabledMark() == 1) {
                    roleIds.add("'" + role + "'");
                }
            });
            if (roleIds.size() != 0) {
                String roleIdsStr = String.join(",", roleIds);
                systemList = authorizeApi.findSystem(roleIdsStr);
                moduleList = authorizeApi.findModule(roleIdsStr);
                buttonList = authorizeApi.findButton(roleIdsStr);
                columnList = authorizeApi.findColumn(roleIdsStr);
                resourceList = authorizeApi.findResource(roleIdsStr);
                formsList = authorizeApi.findForms(roleIdsStr);
                engineFormList = authorizeApi.findEngineForm(roleIdsStr);
            }

        } else {
            moduleList = authorizeApi.findModuleAdmin(1);
            buttonList = authorizeApi.findButtonAdmin(1);
            columnList = authorizeApi.findColumnAdmin(1);
            resourceList = authorizeApi.findResourceAdmin(1);
            formsList = authorizeApi.findFormsAdmin(1);
            engineFormList = authorizeApi.findEngineFormAdmin(1);
            systemList = JsonUtil.getJsonToList(systemApi.getList(null, true), SystemBaeModel.class);
        }
        return new AuthorizeVO(moduleList, buttonList, columnList, resourceList, formsList, engineFormList, systemList,null);
    }

    /**
     * 获取条件过滤
     *
     * @return 是否分配方案
     */
    public QueryExpressionDSL<SelectModel>.QueryExpressionWhereBuilder getConditionSql(AuthorizeConditionModel conditionModel) {
        return this.getConditionSqla(conditionModel.getModuleId(), conditionModel.getTableName(), conditionModel.getFormS(), conditionModel.getSqlModelList());
    }

    public QueryExpressionDSL<SelectModel>.QueryExpressionWhereBuilder getConditionSqla(String moduleId, String tableName, QueryExpressionDSL<SelectModel>.QueryExpressionWhereBuilder from, List<OnlineDynamicSqlModel> sqlModelList) {
        UserInfo userInfo = userProvider.get();
        AuthorizeVO model = this.getAuthorize(false);
        List<ResourceModel> resourceList =
                model.getResourceList().stream()
                        .filter(m -> m.getModuleId().equals(moduleId))
                        .collect(Collectors.toList());
        //未分配权限方案
        if (resourceList.size() == 0) {
            return null;
        }
        //先遍历一次 查找其中有没有全部方案
        long count = resourceList.stream().filter(item -> "scip_alldata".equals(item.getEnCode())).count();
        if (count > 0) {
            return from;
        }
        List<AndOrCriteriaGroup> finalCriteria = new ArrayList<>();

        //方案
        for (ResourceModel item : resourceList) {
            List<ConditionModel> conditionModelList = JsonUtil.getJsonToList(item.getConditionJson(), ConditionModel.class);

            //分组
            for (int i = 0; i < conditionModelList.size(); i++) {
                List<AndOrCriteriaGroup> subCriteria = new ArrayList<>();
                ConditionModel conditionItem = conditionModelList.get(i);
                String type = conditionItem.getLogic();
                boolean flag = true;
                SqlColumn<Object> firstColumn = null;
                VisitableCondition firstCondition = null;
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
                        List<String> underOrganizations = organizeApi.getUnderOrganizations(orgId);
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
                        List<OrganizeAdministratorEntity> organizeAdministratorEntity = organizeAdminIsTratorApi.getListByUserID(userInfo.getUserId());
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
                        String ids = allIdList.stream().map(id -> "?").collect(Collectors.joining(","));
                        if (itemMethod.equals(SearchMethodEnum.NotIncluded.getMessage())) {
                            condition = SqlBuilder.isNotIn(allIdList);
                        } else {
                            condition = SqlBuilder.isIn(allIdList);
                        }
                    }
                    //分管组织及子组织
                    else if (AuthorizeConditionEnum.BRANCHMANAGEORGANIZEUNDER.getCondition().equals(itemValue)) {
                        List<OrganizeAdministratorEntity> organizeAdministratorEntity = organizeAdminIsTratorApi.getListByUserID(userInfo.getUserId());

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

                    if (flag) {
                        firstColumn = column;
                        firstCondition = condition;
                        flag = false;
                    } else {
                        subCriteria.add(SqlBuilder.and(column, condition));
                    }
                }

                if (firstColumn == null || firstCondition == null) {
                    log.warn("No valid columns or conditions found, returning original query.");
                    return from; // 返回原始查询
                }

//                resourceCriteria.add(and("and",subCriteria));
                if (type.equals("and")) {
                    from.and(firstColumn, firstCondition, subCriteria);
                } else {
                    from.or(firstColumn, firstCondition, subCriteria);
                }
            }
//            finalCriteria.add(and(type,resourceCriteria));
        }
//        from.and(firstColumn,firstCondition,finalCriteria);
        return from;
    }

    private static <T> AndOrCriteriaGroup and(String connector,List<AndOrCriteriaGroup> subCriteria) {
        return (new org.mybatis.dynamic.sql.AndOrCriteriaGroup.Builder())
                .withConnector(connector)
                .withSubCriteria(subCriteria)
                .build();
    }


    /**
     * 获取条件过滤
     *
     * @param conditionModel 数据权限条件模型
     */
    @DS("")
    public QueryWrapper<T> getCondition(AuthorizeConditionModel conditionModel) {
        QueryWrapper<T> queryWhere =(QueryWrapper<T>) conditionModel.getObj();
        String moduleId = conditionModel.getModuleId();
        String tableName = conditionModel.getTableName();
        UserInfo userInfo = userProvider.get();
        AuthorizeVO model = this.getAuthorize(true);
        List<ResourceModel> resourceList = model.getResourceList().stream().filter(m -> m.getModuleId().equals(moduleId)).collect(Collectors.toList());
        if (resourceList.size() == 0) {
            return null;
        }
        List<ResourceModel> resourceList1 = new ArrayList<>();
        //拼接计数
        int t = 1;
        long count = resourceList.stream().filter(item -> "scip_alldata".equals(item.getEnCode())).count();
        if (count > 0) {
            return queryWhere;
        }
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
                                    List<String> underOrganizations = organizeApi.getUnderOrganizations(orgId);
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
                                    List<OrganizeAdministratorEntity> organizeAdministratorEntity = organizeAdminIsTratorApi.getListByUserID(userInfo.getUserId());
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
                                    //空集合处理
                                    if (allIdList.size() == 0) {
                                        allIdList.add("scipNullList");
                                    }
                                    value = allIdList;
                                } else if (AuthorizeConditionEnum.BRANCHMANAGEORGANIZEUNDER.getCondition().equals(itemValue)) { //分管组织及子组织
                                    List<OrganizeAdministratorEntity> organizeAdministratorEntity = organizeAdminIsTratorApi.getListByUserID(userInfo.getUserId());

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
                                        tw.in(itemField, (List)value);
                                    } else if (itemMethod.equals(SearchMethodEnum.NotIncluded.getMessage())) {
                                        tw.notIn(itemField, (List)value);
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
                                            qw -> qw.in(itemField, (List)value)
                                        );
                                    } else if (itemMethod.equals(SearchMethodEnum.NotIncluded.getMessage())) {
                                        tw.or(
                                            qw -> qw.notIn(itemField, (List)value)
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
        return queryWhere;
    }

}
