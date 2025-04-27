package scip.permission.service.impl;

import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import scip.base.ActionResult;
import scip.constant.MsgCode;
import scip.permission.constant.PermissionConst;
import scip.permission.entity.OrganizeAdministratorEntity;
import scip.permission.entity.OrganizeEntity;
import scip.permission.entity.PositionEntity;
import scip.permission.mapper.OrganizeMapper;
import scip.permission.model.organize.OrganizeDepartListVO;
import scip.permission.model.organize.OrganizeModel;
import scip.permission.service.*;
import scip.util.*;
import scip.util.treeutil.ListToTreeUtil;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 组织机构
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Service
public class OrganizeServiceImpl extends ServiceImpl<OrganizeMapper, OrganizeEntity> implements OrganizeService {

    @Autowired
    private PositionService positionService;
    @Autowired
    private CacheKeyUtil cacheKeyUtil;
    @Autowired
    private UserService userService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private UserProvider userProvider;
    @Autowired
    private UserRelationService userRelationService;
    @Autowired
    private OrganizeRelationService organizeRelationService;
    @Autowired
    private OrganizeAdministratorService organizeAdministratorService;

    @Override
    public List<OrganizeEntity> getListAll(List<String> idAll, String keyWord) {
        // 定义变量判断是否需要使用修改时间倒序
        boolean flag = false;
        List<OrganizeEntity> list = new ArrayList<>();
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        if (StringUtil.isNotEmpty(keyWord)) {
            flag = true;
            queryWrapper.lambda().and(
                    t -> t.like(OrganizeEntity::getFullName, keyWord)
                            .or().like(OrganizeEntity::getEnCode, keyWord)
            );
        }
        // 排序
        queryWrapper.lambda().orderByAsc(OrganizeEntity::getSortCode)
                .orderByDesc(OrganizeEntity::getCreatorTime);
        if (flag) {
            queryWrapper.lambda().orderByDesc(OrganizeEntity::getLastModifyTime);
        }
        if (idAll.size() > 0) {
            queryWrapper.lambda().in(OrganizeEntity::getId, idAll);
            list = this.list(queryWrapper);
        }
        return list;
    }

    @Override
    public List<OrganizeEntity> getAllCompanyList(String keyWord) {
        List<OrganizeEntity> data = this.getList(keyWord);
        List<OrganizeEntity> list = JsonUtil.getJsonToList(ListToTreeUtil.treeWhere(data, data), OrganizeEntity.class);
        return list;
    }


    @Override
    public List<OrganizeEntity> getParentIdList(String id) {
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(OrganizeEntity::getParentId, id);
        queryWrapper.lambda().eq(OrganizeEntity::getCategory, PermissionConst.DEPARTMENT);
        queryWrapper.lambda().orderByAsc(OrganizeEntity::getSortCode)
                .orderByDesc(OrganizeEntity::getCreatorTime);
        List<OrganizeEntity> list = this.list(queryWrapper);
        return list;
    }

    @Override
    public List<OrganizeEntity> getList() {
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().orderByAsc(OrganizeEntity::getSortCode)
                .orderByDesc(OrganizeEntity::getCreatorTime);
        return this.list(queryWrapper);
    }

    @Override
    public List<OrganizeEntity> getListForTenant(String tenantId) {
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        if (tenantId != null && !"".equals(tenantId) && !"null".equals(tenantId)) {
            queryWrapper.lambda().eq(OrganizeEntity::getTenantId, tenantId);
        }
        queryWrapper.lambda().orderByAsc(OrganizeEntity::getSortCode)
                .orderByDesc(OrganizeEntity::getCreatorTime);
        return this.list(queryWrapper);
    }

    @Override
    public List<OrganizeEntity> getListById(Boolean enable) {
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        if (enable) {
            queryWrapper.lambda().eq(OrganizeEntity::getEnabledMark, 1);
        }
        return this.list(queryWrapper);
    }

    @Override
    public OrganizeEntity getIdListByFullName(String fullName) {
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(OrganizeEntity::getFullName, fullName);
        queryWrapper.lambda().select(OrganizeEntity::getId);
        return this.getOne(queryWrapper);
    }

    @Override
    public List<OrganizeEntity> getList(String keyword) {
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        if (StringUtil.isNotEmpty(keyword)) {
            queryWrapper.lambda().and(
                    t -> t.like(OrganizeEntity::getFullName, keyword)
                            .or().like(OrganizeEntity::getFullName, keyword.toLowerCase())
            );
        }
        queryWrapper.lambda().orderByAsc(OrganizeEntity::getSortCode).orderByDesc(OrganizeEntity::getCreatorTime);
        queryWrapper.lambda().orderByAsc(OrganizeEntity::getSortCode)
                .orderByDesc(OrganizeEntity::getCreatorTime);
        List<OrganizeEntity> list = this.list(queryWrapper);
        Set<OrganizeEntity> entityList = new HashSet<>(16);
        if (StringUtil.isNotEmpty(keyword)) {
            getParentOrganize(list, entityList);
            list.clear();
            list.addAll(entityList);
        }
        return list;
    }

    /**
     * 获取父级集合
     *
     * @param list       需要遍历的集合
     * @param entityList 结果集
     */
    private void getParentOrganize(List<OrganizeEntity> list, Set<OrganizeEntity> entityList) {
        List<OrganizeEntity> list1 = new ArrayList<>(16);
        for (OrganizeEntity entity : list) {
            entityList.add(entity);

            OrganizeEntity info = getInfo(entity.getParentId());
            if (Objects.nonNull(info)) {
                list1.add(info);
                if (StringUtil.isNotEmpty(info.getParentId()) && !"-1".equals(info.getParentId())) {
                    getParentOrganize(list1, entityList);
                } else if (StringUtil.isNotEmpty(info.getParentId()) && "-1".equals(info.getParentId())) {
                    entityList.add(info);
                }
            }
        }
    }

    @Override
    public List<OrganizeEntity> getOrgEntityList(List<String> idList, Boolean enable) {
        if (idList.size() > 0) {
            QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
            if (enable) {
                queryWrapper.lambda().eq(OrganizeEntity::getEnabledMark, 1);
            }
            queryWrapper.lambda().in(OrganizeEntity::getId, idList);
//            queryWrapper.lambda().select(OrganizeEntity::getId, OrganizeEntity::getFullName);
            return this.list(queryWrapper);
        }
        return new ArrayList<>();
    }

    @Override
    public List<OrganizeEntity> getOrgEntityList(Set<String> idList) {
        if (idList.size() > 0) {
            QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().select(OrganizeEntity::getId, OrganizeEntity::getFullName).in(OrganizeEntity::getId, idList);
            List<OrganizeEntity> list = this.list(queryWrapper);
            return list;
        }
        return new ArrayList<>();
    }

    @Override
    public Map<String, Object> getOrgMap() {
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().select(OrganizeEntity::getId, OrganizeEntity::getFullName);
        List<OrganizeEntity> list = this.list(queryWrapper);
        return list.stream().collect(Collectors.toMap(OrganizeEntity::getId, OrganizeEntity::getFullName));
    }

    @Override
    public Map<String, Object> getOrgEncodeAndName(String type) {
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().select(OrganizeEntity::getId, OrganizeEntity::getFullName, OrganizeEntity::getEnCode);
        queryWrapper.lambda().eq(OrganizeEntity::getCategory, type);
        List<OrganizeEntity> list = this.list(queryWrapper);
        return list.stream().collect(Collectors.toMap(o -> o.getFullName() + "/" + o.getEnCode(), OrganizeEntity::getId));
    }

    @Override
    public Map<String, Object> getOrgNameAndId(String type) {
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().select(OrganizeEntity::getId, OrganizeEntity::getFullName);
        if (StringUtil.isNotEmpty(type)) {
            queryWrapper.lambda().eq(OrganizeEntity::getCategory, type);
        }
        List<OrganizeEntity> list = this.list(queryWrapper);
        Map<String, Object> allOrgMap = new HashMap<>();
        for (OrganizeEntity entity : list) {
            allOrgMap.put(entity.getFullName(), entity.getId());
        }
        return allOrgMap;
    }

    @Override
    public List<OrganizeEntity> getOrgRedisList() {
        if (redisUtil.exists(cacheKeyUtil.getOrganizeList())) {
            return JsonUtil.getJsonToList(redisUtil.getString(cacheKeyUtil.getOrganizeList()).toString(), OrganizeEntity.class);
        }
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(OrganizeEntity::getEnabledMark, 1);

        List<OrganizeEntity> list = this.list(queryWrapper);
        if (list.size() > 0) {
            redisUtil.insert(cacheKeyUtil.getOrganizeList(), JsonUtil.getObjectToString(list), 300);
        }
        return list;
    }

    @Override
    public OrganizeEntity getInfo(String id) {
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(OrganizeEntity::getId, id);
        return this.getOne(queryWrapper);
    }

    @Override
    public OrganizeEntity getInfo(String id, String tenantId) {
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        if (tenantId != null && !"".equals(tenantId) && !"null".equals(tenantId)) {
            queryWrapper.lambda().eq(OrganizeEntity::getTenantId, tenantId);
        }
        queryWrapper.lambda().eq(OrganizeEntity::getId, id);
        return this.getOne(queryWrapper);
    }

    @Override
    public OrganizeEntity getByFullName(String fullName) {
        OrganizeEntity organizeEntity = new OrganizeEntity();
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(OrganizeEntity::getFullName, fullName);
        queryWrapper.lambda().select(OrganizeEntity::getId);
        List<OrganizeEntity> list = this.list(queryWrapper);
        if (list.size() > 0) {
            organizeEntity = list.get(0);
        }
        return organizeEntity;
    }

    @Override
    public boolean isExistByFullName(OrganizeEntity entity, boolean isCheck, boolean isFilter) {
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(OrganizeEntity::getFullName, entity.getFullName());
        if (!isCheck) {
            if (isFilter) {
                queryWrapper.lambda().ne(OrganizeEntity::getId, entity.getId());
            }
            List<OrganizeEntity> entityList = this.list(queryWrapper);
            if (entityList.size() > 0) {
                for (OrganizeEntity organizeEntity : entityList) {
                    if (organizeEntity != null && organizeEntity.getParentId().equals(entity.getParentId()) && organizeEntity.getCategory().equals(entity.getCategory())) {
                        return true;
                    }
                }
            }
            return false;
        }
        return this.count(queryWrapper) > 0 ? true : false;
    }

    @Override
    public void getOrganizeIdTree(String organizeId, List<String> organizeParentIdList) {
        OrganizeEntity entity = getInfo(organizeId);
        if (entity != null) {
            organizeParentIdList.add(entity.getId());
            if (StringUtil.isNotEmpty(entity.getParentId())) {
                getOrganizeIdTree(entity.getParentId(), organizeParentIdList);
            }
        }
    }

    @Override
    public void getOrganizeId(String organizeId, List<OrganizeEntity> organizeList) {
        OrganizeEntity entity = getInfo(organizeId);
        if (entity != null) {
            organizeList.add(entity);
            if (StringUtil.isNotEmpty(entity.getParentId())) {
                getOrganizeId(entity.getParentId(), organizeList);
            }
        }
    }

    @Override
    public boolean isExistByEnCode(String enCode, String id) {
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(OrganizeEntity::getEnCode, enCode);
        if (!StringUtil.isEmpty(id)) {
            queryWrapper.lambda().ne(OrganizeEntity::getId, id);
        }
        return this.count(queryWrapper) > 0;
    }

    @Override
    public String create(OrganizeEntity entity) {

        entity.setId(RandomUtil.uuId());
        entity.setCreatorUserId(userProvider.get().getUserId());
        // 拼上当前组织id
        String organizeIdTree = StringUtil.isNotEmpty(entity.getOrganizeIdTree()) ? entity.getOrganizeIdTree() + "," : "";
        entity.setOrganizeIdTree(organizeIdTree + entity.getId());
        if (!userProvider.get().getIsAdministrator()) {
            // 当前用户创建的组织要赋予权限
            OrganizeAdministratorEntity organizeAdministratorEntity = new OrganizeAdministratorEntity();
            organizeAdministratorEntity.setUserId(userProvider.get().getUserId());
            organizeAdministratorEntity.setOrganizeId(entity.getId());
            organizeAdministratorEntity.setThisLayerAdd(1);
            organizeAdministratorEntity.setThisLayerEdit(1);
            organizeAdministratorEntity.setThisLayerDelete(1);
            organizeAdministratorEntity.setThisLayerSelect(1);
            organizeAdministratorEntity.setSubLayerAdd(0);
            organizeAdministratorEntity.setSubLayerEdit(0);
            organizeAdministratorEntity.setSubLayerDelete(0);
            organizeAdministratorEntity.setSubLayerSelect(0);
            organizeAdministratorService.create(organizeAdministratorEntity);
        }
        this.save(entity);
        return entity.getId();
    }

    @Override
    public boolean update(String id, OrganizeEntity entity) {
        entity.setId(id);
        entity.setLastModifyTime(DateUtil.getNowDate());
        entity.setLastModifyUserId(userProvider.get().getUserId());
        // 拼上当前组织id
        String organizeIdTree = StringUtil.isNotEmpty(entity.getOrganizeIdTree()) ? entity.getOrganizeIdTree() + "," : "";
        entity.setOrganizeIdTree(organizeIdTree + entity.getId());
        // 判断父级是否变化
        OrganizeEntity info = getInfo(id);
        boolean updateById = this.updateById(entity);
        if (info != null && !entity.getParentId().equals(info.getParentId())) {
            // 子集和父级都需要修改父级树
            update(entity, info.getCategory());
        }
        return updateById;
    }

    @Override
    public void update(OrganizeEntity entity, String category) {
        // 查询子级
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(OrganizeEntity::getParentId, entity.getId());
        if (PermissionConst.COMPANY.equals(category)) {
            queryWrapper.lambda().eq(OrganizeEntity::getCategory, PermissionConst.COMPANY);
        } else {
            queryWrapper.lambda().eq(OrganizeEntity::getCategory, PermissionConst.DEPARTMENT);
        }
        List<OrganizeEntity> list = this.list(queryWrapper);
        // 递归修改子组织的父级id字段
        for (OrganizeEntity organizeEntity : list) {
            List<String> list1 = new ArrayList<>();
            getOrganizeIdTree(organizeEntity.getId(), list1);
            // 倒叙排放
            Collections.reverse(list1);
            StringBuffer organizeIdTree = new StringBuffer();
            for (String organizeParentId : list1) {
                organizeIdTree.append("," + organizeParentId);
            }
            String organizeParentIdTree = organizeIdTree.toString();
            if (StringUtil.isNotEmpty(organizeParentIdTree)) {
                organizeParentIdTree = organizeParentIdTree.replaceFirst(",", "");
            }
            organizeEntity.setOrganizeIdTree(organizeParentIdTree);
            this.updateById(organizeEntity);
        }
    }

    @Override
    public ActionResult<String> delete(String orgId) {
        String flag = this.allowDelete(orgId);
        if (flag == null) {
            OrganizeEntity organizeEntity = this.getInfo(orgId);
            if (organizeEntity != null) {
                this.removeById(orgId);
                return ActionResult.success(MsgCode.SU003.get());
            }
            return ActionResult.fail(MsgCode.FA003.get());
        } else {
            return ActionResult.fail("此记录与\"" + flag + "\"关联引用，不允许被删除");
        }
    }

    @Override
    @DSTransactional
    public boolean first(String id) {
        boolean isOk = false;
        //获取要上移的那条数据的信息
        OrganizeEntity upEntity = this.getById(id);
        Long upSortCode = upEntity.getSortCode() == null ? 0 : upEntity.getSortCode();
        //查询上几条记录
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .lt(OrganizeEntity::getSortCode, upSortCode)
                .eq(OrganizeEntity::getParentId, upEntity.getParentId())
                .orderByDesc(OrganizeEntity::getSortCode);
        List<OrganizeEntity> downEntity = this.list(queryWrapper);
        if (downEntity.size() > 0) {
            //交换两条记录的sort值
            Long temp = upEntity.getSortCode();
            upEntity.setSortCode(downEntity.get(0).getSortCode());
            downEntity.get(0).setSortCode(temp);
            this.updateById(downEntity.get(0));
            this.updateById(upEntity);
            isOk = true;
        }
        return isOk;
    }

    @Override
    @DSTransactional
    public boolean next(String id) {
        boolean isOk = false;
        //获取要下移的那条数据的信息
        OrganizeEntity downEntity = this.getById(id);
        Long upSortCode = downEntity.getSortCode() == null ? 0 : downEntity.getSortCode();
        //查询下几条记录
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .gt(OrganizeEntity::getSortCode, upSortCode)
                .eq(OrganizeEntity::getParentId, downEntity.getParentId())
                .orderByAsc(OrganizeEntity::getSortCode);
        List<OrganizeEntity> upEntity = this.list(queryWrapper);
        if (upEntity.size() > 0) {
            //交换两条记录的sort值
            Long temp = downEntity.getSortCode();
            downEntity.setSortCode(upEntity.get(0).getSortCode());
            upEntity.get(0).setSortCode(temp);
            this.updateById(upEntity.get(0));
            this.updateById(downEntity);
            isOk = true;
        }
        return isOk;
    }

    @Override
    public String allowDelete(String orgId) {
        // 组织底下是否有组织
        List<OrganizeEntity> list = getListByParentId(orgId);
        if (Objects.nonNull(list) && list.size() > 0) {
            return "组织";
        }
        // 组织底下是否有岗位
        List<PositionEntity> list1 = positionService.getListByOrganizeId(orgId);
        if (Objects.nonNull(list1) && list1.size() > 0) {
            return "岗位";
        }
        // 组织底下是否有用户
        if (userRelationService.existByObj(PermissionConst.ORGANIZE, orgId)) {
            return "用户";
        }
        // 组织底下是否有角色
        if (organizeRelationService.existByObjTypeAndOrgId(PermissionConst.ROLE, orgId)) {
            return "角色";
        }
        return null;
    }

    @Override
    public List<OrganizeEntity> getOrganizeName(List<String> id) {
        List<OrganizeEntity> list = new ArrayList<>();
        if (id.size() > 0) {
            QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().in(OrganizeEntity::getId, id);
            queryWrapper.lambda().orderByAsc(OrganizeEntity::getSortCode).orderByDesc(OrganizeEntity::getCreatorTime);
            list = this.list(queryWrapper);
        }
        return list;
    }

    @Override
    public List<OrganizeEntity> getOrganizeNameForTenant(List<String> id, String tenantId) {
        List<OrganizeEntity> list = new ArrayList<>();
        if (id.size() > 0) {
            QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
            if (tenantId != null && !"".equals(tenantId) && !"null".equals(tenantId)) {
                queryWrapper.lambda().eq(OrganizeEntity::getTenantId, tenantId);
            }
            queryWrapper.lambda().in(OrganizeEntity::getId, id);
            queryWrapper.lambda().orderByAsc(OrganizeEntity::getSortCode).orderByDesc(OrganizeEntity::getCreatorTime);
            list = this.list(queryWrapper);
        }
        return list;
    }

    @Override
    public List<OrganizeEntity> getOrganizeName(List<String> id, String keyword) {
        List<OrganizeEntity> list = new ArrayList<>();
        if (id.size() > 0) {
            QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().in(OrganizeEntity::getId, id);
            if (StringUtil.isNotEmpty(keyword)) {
                queryWrapper.lambda().and(
                        t -> t.like(OrganizeEntity::getFullName, keyword)
                                .or().like(OrganizeEntity::getEnCode, keyword)
                );
            }
//            queryWrapper.lambda().eq(OrganizeEntity::getCategory, PermissionConst.COMPANY);
            queryWrapper.lambda().orderByAsc(OrganizeEntity::getSortCode).orderByDesc(OrganizeEntity::getCreatorTime);
            list = this.list(queryWrapper);
            List<OrganizeEntity> orgList = getList();
            Map<String, OrganizeEntity> organizeMap = orgList.stream()
                    .collect(Collectors.toMap(OrganizeEntity::getId, org -> org));
            list.forEach(t -> {
                if (StringUtil.isNotEmpty(t.getOrganizeIdTree())) {
                    String[] split = t.getOrganizeIdTree().split(",");
                    for (String orgId : split) {
                        if (id.contains(orgId)) {
                            OrganizeEntity entity = organizeMap.get(orgId);
                            if (entity != null && !orgList.contains(entity)) {
                                orgList.add(entity);
                            }
                        }
                    }
                }
            });
            return orgList;
        }
        return list;
    }

    @Override
    public List<String> getOrganize(String organizeParentId) {
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(OrganizeEntity::getParentId, organizeParentId);
        queryWrapper.lambda().select(OrganizeEntity::getId);
        List<String> list = this.list(queryWrapper).stream().map(t -> t.getId()).collect(Collectors.toList());
        return list;
    }

    @Override
    public List<String> getUnderOrganizations(String organizeId) {
        List<String> totalIds = new ArrayList<>();
        this.getOrganizations(organizeId, this.getList(), totalIds);
        return totalIds;
    }

    @Override
    public List<String> getUnderOrganizations(String organizeId, List<OrganizeEntity> organizeEntities) {
        List<String> totalIds = new ArrayList<>();
        this.getOrganizations(organizeId, organizeEntities, totalIds);
        return totalIds;
    }


    @Override
    public List<OrganizeEntity> getUnderOrganizationInfos(String organizeId, String organizationId) {
        List<OrganizeEntity> finalList = new ArrayList<>();
        List<OrganizeEntity> organizeList = this.getList();

        OrganizeEntity currentInfo = organizeList.stream()
                .filter(v -> StringUtils.isNotEmpty(v.getCategory()) && v.getCategory().equals("company") && v.getId().equals(organizeId)).findFirst().orElse(null);

        if (Objects.nonNull(currentInfo)) {
            OrganizeEntity organizeInfo = currentInfo;

            Map<String, List<OrganizeEntity>> parentOrgMap = organizeList.stream()
//                    .filter(v -> StringUtils.isNotEmpty(v.getCategory()) && v.getCategory().equals("company"))
                    .collect(Collectors.groupingBy(OrganizeEntity::getParentId));

            finalList.add(organizeInfo);
            List<OrganizeEntity> childItems = parentOrgMap.get(organizeInfo.getId());
            if(Objects.nonNull(childItems)&& childItems.size()>0) {
                finalList.addAll(childItems);
            }
            parentOrgMap.remove(organizeInfo.getId());
            getChildItem(childItems, parentOrgMap, finalList);
        }
        if (!ObjectUtils.isEmpty(organizationId)) {
            finalList.add(organizeList.stream()
                    .filter(v -> StringUtils.isNotEmpty(v.getCategory()) && v.getCategory().equals("company") && v.getId().equals(organizationId)).findFirst().orElse(null));
        }
        return finalList;
    }

    private void getChildItem(List<OrganizeEntity> childItems, Map<String, List<OrganizeEntity>> parentOrgMap, List<OrganizeEntity> finalList) {
        if (Objects.isNull(childItems)) {
            return;
        }
        childItems.forEach(orgInfo -> {
            List<OrganizeEntity> child = parentOrgMap.get(orgInfo.getId());
            if (Objects.nonNull(child)) {
                finalList.addAll(child);
                parentOrgMap.remove(orgInfo.getId());
                getChildItem(child, parentOrgMap, finalList);
            }
        });
    }

    @Override
    public List<OrganizeEntity> getUnderDeptment(String organizeId) {
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .and(t -> t.eq(OrganizeEntity::getParentId, organizeId))
                .and(t -> t.eq(OrganizeEntity::getCategory, "department"))
                .orderByAsc(OrganizeEntity::getSortCode)
                .orderByDesc(OrganizeEntity::getCreatorTime);
//  所有部门，包含子公司的
//        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
//        queryWrapper.lambda()
//                .like(OrganizeEntity::getOrganizeIdTree, organizeId + ",")
//                .and(t -> t.eq(OrganizeEntity::getCategory, "department"));
//        List<OrganizeEntity> entitiesWithOrganizeIdTree = this.list(queryWrapper);
//        return entitiesWithOrganizeIdTree;
        return this.list(queryWrapper);
    }

    @Override
    public List<OrganizeDepartListVO> getChildDepartment(String organizeId) {

        LambdaQueryWrapper<OrganizeEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.like(OrganizeEntity::getOrganizeIdTree, organizeId);
        lambdaQueryWrapper.eq(OrganizeEntity::getCategory, "department");
        List<OrganizeEntity> list = this.list(lambdaQueryWrapper);
        if (list.isEmpty()) {
            return new ArrayList<>();
        }
        Map<String, List<OrganizeEntity>> pIdGroup = list.stream().collect(Collectors.groupingBy(OrganizeEntity::getParentId));
        List<OrganizeEntity> organizeEntities = pIdGroup.get(organizeId);

        List<OrganizeDepartListVO> result = ChildDepartmentFactory(organizeEntities, pIdGroup);
        // 处理空的 children 列表
        processEmptyChildren(result);

        return result;
    }

    /**
     * 递归处理组织部门树，将空的 children 列表设置为 null。
     *
     * @param departments 部门列表
     */
    public static void processEmptyChildren(List<OrganizeDepartListVO> departments) {
        if (departments == null) {
            return;
        }

        for (OrganizeDepartListVO department : departments) {
            if (department.getChildren() != null && department.getChildren().isEmpty()) {
                department.setChildren(null);
            } else {
                // 递归处理子节点
                processEmptyChildren(department.getChildren());
            }
        }
    }

    private List<OrganizeDepartListVO> ChildDepartmentFactory(List<OrganizeEntity> childList, Map<String, List<OrganizeEntity>> pIdGroup) {
        List<OrganizeDepartListVO> result = new ArrayList<>();
        for (OrganizeEntity dep : childList) {
            OrganizeDepartListVO vo = new OrganizeDepartListVO();
            vo.setId(dep.getId());
            vo.setParentId(dep.getParentId());
            vo.setFullName(dep.getFullName());
            vo.setEnCode(dep.getEnCode());
            if (pIdGroup.containsKey(dep.getId())) {
                vo.setChildren(ChildDepartmentFactory(pIdGroup.get(dep.getId()), pIdGroup));
            }
            result.add(vo);

        }

        return result;
    }

    @Override
    public List<OrganizeEntity> getOrgListByTreeId(String orgId) {
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .like(OrganizeEntity::getOrganizeIdTree, orgId);
//                .like(OrganizeEntity::getOrganizeIdTree, orgId + ",");
//                .and(t -> t.eq(OrganizeEntity::getCategory, "department"));
        List<OrganizeEntity> entitiesWithOrganizeIdTree = this.list(queryWrapper);
        return entitiesWithOrganizeIdTree;
    }

    @Override
    public OrganizeEntity getParentOrgByIds(String ids) {
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        List<String> idList = Arrays.stream(ids.split(",")).collect(Collectors.toList());
        queryWrapper.lambda()
                .eq(OrganizeEntity::getCategory, "company")
                .in(OrganizeEntity::getId, idList);
        List<OrganizeEntity> entitiesWithOrganizeIdTree = this.list(queryWrapper);
        Map<String, OrganizeEntity> entityMap = entitiesWithOrganizeIdTree.stream()
                .collect(Collectors.toMap(OrganizeEntity::getId, entity -> entity));
        // 反转列表
        Collections.reverse(idList);
        OrganizeEntity finalEntity = new OrganizeEntity();
        for (String id : idList) {
            OrganizeEntity entity = entityMap.get(id);
            if (entity != null) {
                // 找到第一个符合条件的company
                finalEntity = entity;
                break;
            }
        }
        // 如果没有找到符合条件的实体，返回空列表
        return finalEntity;
    }

    @Override
    public List<OrganizeEntity> getOrgListByParentId(String orgId) {

            QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().eq(OrganizeEntity::getParentId, orgId);
//            queryWrapper.lambda().eq(OrganizeEntity::getCategory, PermissionConst.DEPARTMENT);
            queryWrapper.lambda().orderByAsc(OrganizeEntity::getSortCode)
                    .orderByDesc(OrganizeEntity::getCreatorTime);
            List<OrganizeEntity> list = this.list(queryWrapper);
            return list;

    }

    @Override
    public List<String> getUnderOrganizations(String organizeId, String tenantId) {
        List<String> totalIds = new ArrayList<>();
        this.getOrganizations(organizeId, this.getListForTenant(tenantId), totalIds, tenantId);
        return totalIds;
    }

    @Override
    public List<String> getUnderOrganizationss(String organizeId) {
        List<String> totalIds = new ArrayList<>();
        this.getOrganizations(organizeId, this.getList(), totalIds);
        if (!userProvider.get().getIsAdministrator()) {
            // 得到有权限的组织
            List<String> collect = organizeAdministratorService.getListByAuthorize().stream().map(OrganizeEntity::getId).collect(Collectors.toList());
            totalIds = totalIds.stream().filter(t -> collect.contains(t)).collect(Collectors.toList());
        }
        return totalIds;
    }

    /**
     * @param organizeId 组织id
     * @param tenantId   租户id
     * @return
     */
    @Override
    public List<String> getUnderOrganizationss(String organizeId, String tenantId) {
        List<String> totalIds = new ArrayList<>();
        List<OrganizeEntity> listForTenant = this.getListForTenant(tenantId);
        this.getOrganizations(organizeId, listForTenant, totalIds);
        if (!userProvider.get().getIsAdministrator()) {
            // 得到有权限的组织
            List<String> collect = organizeAdministratorService.getListByAuthorizeForTenant(tenantId).stream().map(OrganizeEntity::getId).collect(Collectors.toList());
            totalIds = totalIds.stream().filter(t -> collect.contains(t)).collect(Collectors.toList());
        }
        return totalIds;
    }


    @Override
    public List<OrganizeEntity> getListByFullName(String fullName) {
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(OrganizeEntity::getFullName, fullName);
        return this.list(queryWrapper);
    }

    @Override
    public List<OrganizeEntity> getListByFullName(String fullName, String tenantId) {
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        if (tenantId != null && !"".equals(tenantId) && !"null".equals(tenantId)) {
            queryWrapper.lambda().eq(OrganizeEntity::getTenantId, tenantId);
        }
        queryWrapper.lambda().eq(OrganizeEntity::getFullName, fullName);
        return this.list(queryWrapper);
    }

    @Override
    public List<OrganizeEntity> getListByParentId(String id) {
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(OrganizeEntity::getParentId, id);
        return this.list(queryWrapper);
    }

    /**
     * 递归获取子组织
     *
     * @param organizeId
     * @param allIdList
     * @param totalIds
     */
    private void getOrganizations(String organizeId, List<OrganizeEntity> allIdList, List<String> totalIds) {
        List<String> organizations = allIdList.stream().filter(org -> org.getParentId().equals(organizeId)).map(OrganizeEntity::getId).collect(Collectors.toList());
        if (organizations.size() > 0) {
            totalIds.addAll(organizations);
            for (String id : organizations) {
                this.getOrganizations(id, allIdList, totalIds);
            }
        }
    }

    /**
     * 递归获取子组织
     *
     * @param organizeId
     * @param allIdList
     * @param totalIds
     */
    private void getOrganizations(String organizeId, List<OrganizeEntity> allIdList, List<String> totalIds, String tenantId) {
        List<String> organizations = allIdList.stream().filter(org -> org.getParentId().equals(organizeId) && tenantId != null && !"".equals(tenantId) && !"null".equals(tenantId) && org.getTenantId().equals(tenantId)).map(OrganizeEntity::getId).collect(Collectors.toList());

        if (organizations.size() > 0) {
            totalIds.addAll(organizations);
            for (String id : organizations) {
                this.getOrganizations(id, allIdList, totalIds, tenantId);
            }
        }
    }

    @Override
    public List<OrganizeEntity> getAllOrgByUserId(String userId) {
        List<String> ids = new ArrayList<>();
        userRelationService.getAllOrgRelationByUserId(userId).forEach(r -> {
            ids.add(r.getObjectId());
        });
        return this.listByIds(ids);
    }

    @Override
    public List<OrganizeEntity> getOrganizeNameSort(List<String> id) {
        List<OrganizeEntity> list = new ArrayList<>();
        for (String orgId : id) {
            QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().eq(OrganizeEntity::getId, orgId);
            queryWrapper.lambda().select(OrganizeEntity::getFullName);
            OrganizeEntity entity = this.getOne(queryWrapper);
            if (entity != null) {
                list.add(entity);
            }
        }
        return list;
    }

    @Override
    public String getFullNameByOrgIdTree(String orgIdTree, String regex) {
        String fullName = "";
        if (StringUtil.isNotEmpty(orgIdTree)) {
            String[] split = orgIdTree.split(",");
            StringBuilder orgName = new StringBuilder();
            for (String orgId : split) {
                OrganizeEntity entity = this.getInfo(orgId);
                if (entity != null) {
                    orgName.append(regex).append(entity.getFullName());
                }
            }
            if (orgName.length() > 0) {
                fullName = orgName.toString().replaceFirst(regex, "");
            }
        }
        return fullName;
    }

    @Override
    public String getFullNameByOrgIdTree(String orgIdTree, String regex, Map<String, OrganizeModel> organizeEntityMap) {
        String fullName = "";
        if (StringUtil.isNotEmpty(orgIdTree)) {
            String[] split = orgIdTree.split(",");
            StringBuilder orgName = new StringBuilder();
            for (String orgId : split) {
                OrganizeModel entity = organizeEntityMap.getOrDefault(orgId, null);
                if (entity != null) {
                    orgName.append(regex).append(entity.getFullName());
                }
            }
            if (orgName.length() > 0) {
                fullName = orgName.toString().replaceFirst(regex, "");
            }
        }
        return fullName;
    }

    @Override
    public String getFullNameByOrgIdTree(String orgIdTree, String regex, String tenantId) {
        String fullName = "";
        if (StringUtil.isNotEmpty(orgIdTree)) {
            String[] split = orgIdTree.split(",");
            StringBuilder orgName = new StringBuilder();
            for (String orgId : split) {
                OrganizeEntity entity = this.getInfo(orgId, tenantId);
                if (entity != null) {
                    orgName.append(regex).append(entity.getFullName());
                }
            }
            if (orgName.length() > 0) {
                fullName = orgName.toString().replaceFirst(regex, "");
            }
        }
        return fullName;
    }

    @Override
    public List<OrganizeEntity> getDepartmentAll(String organizeId) {
        OrganizeEntity organizeCompany = getOrganizeCompany(organizeId);
        List<OrganizeEntity> organizeList = new ArrayList<>();
        if (organizeCompany != null) {
            getOrganizeDepartmentAll(organizeCompany.getId(), organizeList);
            organizeList.add(organizeCompany);
        }
        return organizeList;
    }

    @Override
    public OrganizeEntity getOrganizeCompany(String organizeId) {
        OrganizeEntity entity = getInfo(organizeId);
        return (entity != null && !PermissionConst.COMPANY.equals(entity.getCategory())) ? getOrganizeCompany(entity.getParentId()) : entity;
    }

    @Override
    public void getOrganizeDepartmentAll(String organizeId, List<OrganizeEntity> organizeList) {
        List<OrganizeEntity> organizeEntityList = getListByParentId(organizeId);
        for (OrganizeEntity entity : organizeEntityList) {
            if (!PermissionConst.COMPANY.equals(entity.getCategory())) {
                organizeList.add(entity);
                getOrganizeDepartmentAll(entity.getId(), organizeList);
            }
        }
    }

    @Override
    public List<OrganizeEntity> getOrganizeByParentId() {
        QueryWrapper<OrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(OrganizeEntity::getParentId, "-1");
        return this.list(queryWrapper);
    }

    @Override
    public List<String> upWardRecursion(List<String> orgIDs, String orgID) {
        this.getOrgIDs(orgIDs, orgID);
        return orgIDs;
    }

    @Override
    public List<String> getOrgIdTree(OrganizeEntity entity) {
        List<String> orgIds = new ArrayList<>();
        if (entity != null) {
            String organizeIdTree = entity.getOrganizeIdTree();
            if (StringUtil.isNotEmpty(organizeIdTree)) {
                String[] split = organizeIdTree.split(",");
                for (String orgId : split) {
                    orgIds.add(orgId);
                }
            }
        }
        return orgIds;
    }


    private void getOrgIDs(List<String> orgIDs, String orgID) {
        OrganizeEntity info = this.getInfo(orgID);
        if (info != null) {
            this.getOrgIDs(orgIDs, info.getParentId());
            orgIDs.add(info.getId());
        }
    }

}
