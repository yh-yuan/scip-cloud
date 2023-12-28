package scip.permission.service.impl;

import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.base.ActionResult;
import scip.constant.MsgCode;
import scip.permission.constant.PermissionConst;
import scip.permission.entity.OrganizeAdministratorEntity;
import scip.permission.entity.PositionEntity;
import scip.permission.entity.ProjectOrganizeAdministratorEntity;
import scip.permission.entity.ProjectOrganizeEntity;
import scip.permission.mapper.ProjectOrganizeMapper;
import scip.permission.service.*;
import scip.util.*;
import scip.util.treeutil.ListToTreeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 组织机构
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Service
public class ProjectOrganizeServiceImpl extends ServiceImpl<ProjectOrganizeMapper, ProjectOrganizeEntity> implements ProjectOrganizeService {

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
    private ProjectOrganizeRelationService projectOrganizeRelationService;
    @Autowired
    private ProjectOrganizeAdministratorService projectOrganizeAdministratorService;

    @Override
    public List<ProjectOrganizeEntity> getListAll(List<String> idAll, String keyWord) {
        // 定义变量判断是否需要使用修改时间倒序
        boolean flag = false;
        List<ProjectOrganizeEntity> list = new ArrayList<>();
        QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
        if (StringUtil.isNotEmpty(keyWord)) {
            flag = true;
            queryWrapper.lambda().and(
                    t -> t.like(ProjectOrganizeEntity::getFullName, keyWord)
                            .or().like(ProjectOrganizeEntity::getEnCode, keyWord)
            );
        }
        // 排序
        queryWrapper.lambda().orderByAsc(ProjectOrganizeEntity::getSortCode)
                .orderByDesc(ProjectOrganizeEntity::getCreatorTime);
        if (flag) {
            queryWrapper.lambda().orderByDesc(ProjectOrganizeEntity::getLastModifyTime);
        }
        if (idAll.size() > 0) {
            queryWrapper.lambda().in(ProjectOrganizeEntity::getId, idAll);
            list = this.list(queryWrapper);
        }
        return list;
    }

    @Override
    public List<ProjectOrganizeEntity> getAllCompanyList(String keyWord) {
        List<ProjectOrganizeEntity> data = this.getList(keyWord);
        List<ProjectOrganizeEntity> list = JsonUtil.getJsonToList(ListToTreeUtil.treeWhere(data, data), ProjectOrganizeEntity.class);
        return list;
    }


    @Override
    public List<ProjectOrganizeEntity> getParentIdList(String id) {
        QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ProjectOrganizeEntity::getParentId, id);
        queryWrapper.lambda().eq(ProjectOrganizeEntity::getCategory, PermissionConst.DEPARTMENT);
        queryWrapper.lambda().orderByAsc(ProjectOrganizeEntity::getSortCode)
                .orderByDesc(ProjectOrganizeEntity::getCreatorTime);
        List<ProjectOrganizeEntity> list = this.list(queryWrapper);
        return list;
    }

    @Override
    public List<ProjectOrganizeEntity> getList() {
        QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().orderByAsc(ProjectOrganizeEntity::getSortCode)
                .orderByDesc(ProjectOrganizeEntity::getCreatorTime);
        return this.list(queryWrapper);
    }

    @Override
    public List<ProjectOrganizeEntity> getListById(Boolean enable) {
        QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
        if (enable) {
            queryWrapper.lambda().eq(ProjectOrganizeEntity::getEnabledMark, 1);
        }
        return this.list(queryWrapper);
    }

    @Override
    public ProjectOrganizeEntity getOneByFCategoryAndFEnCode(String fCategory, String fEnCode) {
        QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(ProjectOrganizeEntity::getEnabledMark, 1)
                .eq(ProjectOrganizeEntity::getCategory, fCategory)
                .eq(ProjectOrganizeEntity::getEnCode, fEnCode);
        return this.getOne(queryWrapper);
    }


    @Override
    public ProjectOrganizeEntity getIdListByFullName(String fullName) {
        QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ProjectOrganizeEntity::getFullName, fullName);
        queryWrapper.lambda().select(ProjectOrganizeEntity::getId);
        return this.getOne(queryWrapper);
    }

    @Override
    public List<ProjectOrganizeEntity> getList(String keyword) {
        QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
        if (StringUtil.isNotEmpty(keyword)) {
            queryWrapper.lambda().and(
                    t -> t.like(ProjectOrganizeEntity::getFullName, keyword)
                            .or().like(ProjectOrganizeEntity::getFullName, keyword.toLowerCase())
            );
        }
        queryWrapper.lambda().orderByAsc(ProjectOrganizeEntity::getSortCode).orderByDesc(ProjectOrganizeEntity::getCreatorTime);
        queryWrapper.lambda().orderByAsc(ProjectOrganizeEntity::getSortCode)
                .orderByDesc(ProjectOrganizeEntity::getCreatorTime);
        List<ProjectOrganizeEntity> list = this.list(queryWrapper);
        Set<ProjectOrganizeEntity> entityList = new HashSet<>(16);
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
    private void getParentOrganize(List<ProjectOrganizeEntity> list, Set<ProjectOrganizeEntity> entityList) {
        List<ProjectOrganizeEntity> list1 = new ArrayList<>(16);
        for (ProjectOrganizeEntity entity : list) {
            entityList.add(entity);

            ProjectOrganizeEntity info = getInfo(entity.getParentId());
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
    public List<ProjectOrganizeEntity> getOrgEntityList(List<String> idList, Boolean enable) {
        if (idList.size() > 0) {
            QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
            if (enable) {
                queryWrapper.lambda().eq(ProjectOrganizeEntity::getEnabledMark, 1);
            }
            queryWrapper.lambda().in(ProjectOrganizeEntity::getId, idList);
//            queryWrapper.lambda().select(ProjectOrganizeEntity::getId, ProjectOrganizeEntity::getFullName);
            return this.list(queryWrapper);
        }
        return new ArrayList<>();
    }

    @Override
    public List<ProjectOrganizeEntity> getOrgEntityList(Set<String> idList) {
        if (idList.size() > 0) {
            QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().select(ProjectOrganizeEntity::getId, ProjectOrganizeEntity::getFullName).in(ProjectOrganizeEntity::getId, idList);
            List<ProjectOrganizeEntity> list = this.list(queryWrapper);
            return list;
        }
        return new ArrayList<>();
    }

    @Override
    public Map<String, Object> getOrgMap() {
        QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().select(ProjectOrganizeEntity::getId, ProjectOrganizeEntity::getFullName);
        List<ProjectOrganizeEntity> list = this.list(queryWrapper);
        return list.stream().collect(Collectors.toMap(ProjectOrganizeEntity::getId, ProjectOrganizeEntity::getFullName));
    }

    @Override
    public Map<String, Object> getOrgEncodeAndName(String type) {
        QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().select(ProjectOrganizeEntity::getId, ProjectOrganizeEntity::getFullName ,ProjectOrganizeEntity::getEnCode);
        queryWrapper.lambda().eq(ProjectOrganizeEntity::getCategory, type);
        List<ProjectOrganizeEntity> list = this.list(queryWrapper);
        return list.stream().collect(Collectors.toMap(o->o.getFullName()+ "/"+o.getEnCode(), ProjectOrganizeEntity::getId));
    }

    @Override
    public Map<String, Object> getOrgNameAndId(String type) {
        QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().select(ProjectOrganizeEntity::getId, ProjectOrganizeEntity::getFullName);
        if (StringUtil.isNotEmpty(type)){
            queryWrapper.lambda().eq(ProjectOrganizeEntity::getCategory, type);
        }
        List<ProjectOrganizeEntity> list = this.list(queryWrapper);
        Map<String,Object> allOrgMap = new HashMap<>();
        for (ProjectOrganizeEntity entity : list){
            allOrgMap.put(entity.getFullName(),entity.getId());
        }
        return allOrgMap;
    }

    @Override
    public List<ProjectOrganizeEntity> getOrgRedisList() {
        if (redisUtil.exists(cacheKeyUtil.getOrganizeList())) {
            return JsonUtil.getJsonToList(redisUtil.getString(cacheKeyUtil.getOrganizeList()).toString(), ProjectOrganizeEntity.class);
        }
        QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ProjectOrganizeEntity::getEnabledMark, 1);

        List<ProjectOrganizeEntity> list = this.list(queryWrapper);
        if (list.size() > 0) {
            redisUtil.insert(cacheKeyUtil.getOrganizeList(), JsonUtil.getObjectToString(list), 300);
        }
        return list;
    }

    @Override
    public ProjectOrganizeEntity getInfo(String id) {
        QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ProjectOrganizeEntity::getId, id);
        return this.getOne(queryWrapper);
    }

    @Override
    public ProjectOrganizeEntity getByFullName(String fullName) {
        ProjectOrganizeEntity projectOrganizeEntity = new ProjectOrganizeEntity();
        QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ProjectOrganizeEntity::getFullName, fullName);
        queryWrapper.lambda().select(ProjectOrganizeEntity::getId);
        List<ProjectOrganizeEntity> list = this.list(queryWrapper);
        if (list.size() > 0) {
            projectOrganizeEntity = list.get(0);
        }
        return projectOrganizeEntity;
    }

    @Override
    public boolean isExistByFullName(ProjectOrganizeEntity entity, boolean isCheck, boolean isFilter) {
        QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ProjectOrganizeEntity::getFullName, entity.getFullName());
        if (!isCheck) {
            if (isFilter) {
                queryWrapper.lambda().ne(ProjectOrganizeEntity::getId, entity.getId());
            }
            List<ProjectOrganizeEntity> entityList = this.list(queryWrapper);
            if (entityList.size() > 0) {
                for (ProjectOrganizeEntity ProjectOrganizeEntity : entityList) {
                    if (ProjectOrganizeEntity != null && ProjectOrganizeEntity.getParentId().equals(entity.getParentId()) && ProjectOrganizeEntity.getCategory().equals(entity.getCategory())) {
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
        ProjectOrganizeEntity entity = getInfo(organizeId);
        if (entity != null) {
            organizeParentIdList.add(entity.getId());
            if (StringUtil.isNotEmpty(entity.getParentId())) {
                getOrganizeIdTree(entity.getParentId(), organizeParentIdList);
            }
        }
    }

    @Override
    public void getOrganizeId(String organizeId, List<ProjectOrganizeEntity> organizeList) {
        ProjectOrganizeEntity entity = getInfo(organizeId);
        if (entity != null) {
            organizeList.add(entity);
            if (StringUtil.isNotEmpty(entity.getParentId())) {
                getOrganizeId(entity.getParentId(), organizeList);
            }
        }
    }

    @Override
    public boolean isExistByEnCode(String enCode, String id) {
        QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ProjectOrganizeEntity::getEnCode, enCode);
        if (!StringUtil.isEmpty(id)) {
            queryWrapper.lambda().ne(ProjectOrganizeEntity::getId, id);
        }
        return this.count(queryWrapper) > 0;
    }

    @Override
    public void create(ProjectOrganizeEntity entity) {
        entity.setId(RandomUtil.uuId());
        entity.setCreatorUserId(userProvider.get().getUserId());
        // 拼上当前组织id
        String organizeIdTree = StringUtil.isNotEmpty(entity.getOrganizeIdTree()) ? entity.getOrganizeIdTree() + "," : "";
        entity.setOrganizeIdTree(organizeIdTree + entity.getId());
        if (!userProvider.get().getIsAdministrator()) {
            // 当前用户创建的组织要赋予权限
            ProjectOrganizeAdministratorEntity projectOrganizeAdministratorEntity = new ProjectOrganizeAdministratorEntity();
            projectOrganizeAdministratorEntity.setUserId(userProvider.get().getUserId());
            projectOrganizeAdministratorEntity.setOrganizeId(entity.getId());
            projectOrganizeAdministratorEntity.setThisLayerAdd(1);
            projectOrganizeAdministratorEntity.setThisLayerEdit(1);
            projectOrganizeAdministratorEntity.setThisLayerDelete(1);
            projectOrganizeAdministratorEntity.setThisLayerSelect(1);
            projectOrganizeAdministratorEntity.setSubLayerAdd(0);
            projectOrganizeAdministratorEntity.setSubLayerEdit(0);
            projectOrganizeAdministratorEntity.setSubLayerDelete(0);
            projectOrganizeAdministratorEntity.setSubLayerSelect(0);
            projectOrganizeAdministratorService.create(projectOrganizeAdministratorEntity);
        }
        this.save(entity);
    }

    @Override
    public boolean update(String id, ProjectOrganizeEntity entity) {
        entity.setId(id);
        entity.setLastModifyTime(DateUtil.getNowDate());
        entity.setLastModifyUserId(userProvider.get().getUserId());
        // 拼上当前组织id
        String organizeIdTree = StringUtil.isNotEmpty(entity.getOrganizeIdTree()) ? entity.getOrganizeIdTree() + "," : "";
        entity.setOrganizeIdTree(organizeIdTree + entity.getId());
        // 判断父级是否变化
        ProjectOrganizeEntity info = getInfo(id);
        boolean updateById = this.updateById(entity);
        if (info != null && !entity.getParentId().equals(info.getParentId())) {
            // 子集和父级都需要修改父级树
            update(entity, info.getCategory());
        }
        return updateById;
    }

    @Override
    public void update(ProjectOrganizeEntity entity, String category) {
        // 查询子级
        QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ProjectOrganizeEntity::getParentId, entity.getId());
        if (PermissionConst.COMPANY.equals(category)) {
            queryWrapper.lambda().eq(ProjectOrganizeEntity::getCategory, PermissionConst.COMPANY);
        } else {
            queryWrapper.lambda().eq(ProjectOrganizeEntity::getCategory, PermissionConst.DEPARTMENT);
        }
        List<ProjectOrganizeEntity> list = this.list(queryWrapper);
        // 递归修改子组织的父级id字段
        for (ProjectOrganizeEntity ProjectOrganizeEntity : list) {
            List<String> list1 = new ArrayList<>();
            getOrganizeIdTree(ProjectOrganizeEntity.getId(), list1);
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
            ProjectOrganizeEntity.setOrganizeIdTree(organizeParentIdTree);
            this.updateById(ProjectOrganizeEntity);
        }
    }

    @Override
    public ActionResult<String> delete(String orgId) {
        String flag = this.allowDelete(orgId);
        if (flag == null) {
            ProjectOrganizeEntity ProjectOrganizeEntity = this.getInfo(orgId);
            if (ProjectOrganizeEntity != null) {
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
        ProjectOrganizeEntity upEntity = this.getById(id);
        Long upSortCode = upEntity.getSortCode() == null ? 0 : upEntity.getSortCode();
        //查询上几条记录
        QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .lt(ProjectOrganizeEntity::getSortCode, upSortCode)
                .eq(ProjectOrganizeEntity::getParentId, upEntity.getParentId())
                .orderByDesc(ProjectOrganizeEntity::getSortCode);
        List<ProjectOrganizeEntity> downEntity = this.list(queryWrapper);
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
        ProjectOrganizeEntity downEntity = this.getById(id);
        Long upSortCode = downEntity.getSortCode() == null ? 0 : downEntity.getSortCode();
        //查询下几条记录
        QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .gt(ProjectOrganizeEntity::getSortCode, upSortCode)
                .eq(ProjectOrganizeEntity::getParentId, downEntity.getParentId())
                .orderByAsc(ProjectOrganizeEntity::getSortCode);
        List<ProjectOrganizeEntity> upEntity = this.list(queryWrapper);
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
        List<ProjectOrganizeEntity> list = getListByParentId(orgId);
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
        if (projectOrganizeRelationService.existByObjTypeAndOrgId(PermissionConst.ROLE, orgId)) {
            return "角色";
        }
        return null;
    }

    @Override
    public List<ProjectOrganizeEntity> getOrganizeName(List<String> id) {
        List<ProjectOrganizeEntity> list = new ArrayList<>();
        if (id.size() > 0) {
            QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().in(ProjectOrganizeEntity::getId, id);
            queryWrapper.lambda().orderByAsc(ProjectOrganizeEntity::getSortCode).orderByDesc(ProjectOrganizeEntity::getCreatorTime);
            list = this.list(queryWrapper);
        }
        return list;
    }

    @Override
    public List<ProjectOrganizeEntity> getOrganizeName(List<String> id, String keyword) {
        List<ProjectOrganizeEntity> list = new ArrayList<>();
        if (id.size() > 0) {
            QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().in(ProjectOrganizeEntity::getId, id);
            if (StringUtil.isNotEmpty(keyword)) {
                queryWrapper.lambda().and(
                        t -> t.like(ProjectOrganizeEntity::getFullName, keyword)
                                .or().like(ProjectOrganizeEntity::getEnCode, keyword)
                );
            }
//            queryWrapper.lambda().eq(ProjectOrganizeEntity::getCategory, PermissionConst.COMPANY);
            queryWrapper.lambda().orderByAsc(ProjectOrganizeEntity::getSortCode).orderByDesc(ProjectOrganizeEntity::getCreatorTime);
            list = this.list(queryWrapper);
            List<ProjectOrganizeEntity> orgList = new ArrayList<>();
            list.forEach(t -> {
                if (StringUtil.isNotEmpty(t.getOrganizeIdTree())) {
                    String[] split = t.getOrganizeIdTree().split(",");
                    for (String orgId : split) {
                        if (id.contains(orgId)) {
                            ProjectOrganizeEntity entity = getInfo(orgId);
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
        QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ProjectOrganizeEntity::getParentId, organizeParentId);
        queryWrapper.lambda().select(ProjectOrganizeEntity::getId);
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
    public List<String> getUnderOrganizationss(String organizeId) {
        List<String> totalIds = new ArrayList<>();
        this.getOrganizations(organizeId, this.getList(), totalIds);
        if (!userProvider.get().getIsAdministrator()) {
            // 得到有权限的组织
            List<String> collect = projectOrganizeAdministratorService.getListByAuthorize().stream().map(ProjectOrganizeEntity::getId).collect(Collectors.toList());
            totalIds = totalIds.stream().filter(t -> collect.contains(t)).collect(Collectors.toList());
        }
        return totalIds;
    }

    @Override
    public List<ProjectOrganizeEntity> getListByFullName(String fullName) {
        QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ProjectOrganizeEntity::getFullName, fullName);
        return this.list(queryWrapper);
    }

    @Override
    public List<ProjectOrganizeEntity> getListByParentId(String id) {
        QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ProjectOrganizeEntity::getParentId, id);
        return this.list(queryWrapper);
    }

    /**
     * 递归获取子组织
     *
     * @param organizeId
     * @param allIdList
     * @param totalIds
     */
    private void getOrganizations(String organizeId, List<ProjectOrganizeEntity> allIdList, List<String> totalIds) {
        List<String> organizations = allIdList.stream().filter(org -> org.getParentId().equals(organizeId)).map(organize -> organize.getId()).collect(Collectors.toList());
        if (organizations.size() > 0) {
            totalIds.addAll(organizations);
            for (String id : organizations) {
                this.getOrganizations(id, allIdList, totalIds);
            }
        }
    }

    @Override
    public List<ProjectOrganizeEntity> getAllOrgByUserId(String userId) {
        List<String> ids = new ArrayList<>();
        userRelationService.getAllOrgRelationByUserId(userId).forEach(r -> {
            ids.add(r.getObjectId());
        });
        return this.listByIds(ids);
    }

    @Override
    public List<ProjectOrganizeEntity> getOrganizeNameSort(List<String> id) {
        List<ProjectOrganizeEntity> list = new ArrayList<>();
        for (String orgId : id) {
            QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().eq(ProjectOrganizeEntity::getId, orgId);
            queryWrapper.lambda().select(ProjectOrganizeEntity::getFullName);
            ProjectOrganizeEntity entity = this.getOne(queryWrapper);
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
                ProjectOrganizeEntity entity = this.getInfo(orgId);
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
    public List<ProjectOrganizeEntity> getDepartmentAll(String organizeId) {
        ProjectOrganizeEntity organizeCompany = getOrganizeCompany(organizeId);
        List<ProjectOrganizeEntity> organizeList = new ArrayList<>();
        if (organizeCompany != null) {
            getOrganizeDepartmentAll(organizeCompany.getId(), organizeList);
            organizeList.add(organizeCompany);
        }
        return organizeList;
    }

    @Override
    public ProjectOrganizeEntity getOrganizeCompany(String organizeId) {
        ProjectOrganizeEntity entity = getInfo(organizeId);
        return (entity != null && !PermissionConst.COMPANY.equals(entity.getCategory())) ? getOrganizeCompany(entity.getParentId()) : entity;
    }

    @Override
    public void getOrganizeDepartmentAll(String organizeId, List<ProjectOrganizeEntity> organizeList) {
        List<ProjectOrganizeEntity> ProjectOrganizeEntityList = getListByParentId(organizeId);
        for (ProjectOrganizeEntity entity : ProjectOrganizeEntityList) {
            if (!PermissionConst.COMPANY.equals(entity.getCategory())) {
                organizeList.add(entity);
                getOrganizeDepartmentAll(entity.getId(), organizeList);
            }
        }
    }

    @Override
    public List<ProjectOrganizeEntity> getOrganizeByParentId() {
        QueryWrapper<ProjectOrganizeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ProjectOrganizeEntity::getParentId, "-1");
        return this.list(queryWrapper);
    }

    @Override
    public List<String> upWardRecursion(List<String> orgIDs, String orgID) {
        this.getOrgIDs(orgIDs,orgID);
        return orgIDs;
    }

    @Override
    public List<String> getOrgIdTree(ProjectOrganizeEntity entity) {
        List<String> orgIds= new ArrayList<>();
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
        ProjectOrganizeEntity info = this.getInfo(orgID);
        if (info != null){
            this.getOrgIDs(orgIDs,info.getParentId());
            orgIDs.add(info.getId());
        }
    }

}
