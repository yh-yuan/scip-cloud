package scip.permission.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.annotation.OrganizePermission;
import scip.base.ActionResult;
import scip.base.Pagination;
import scip.base.vo.ListVO;
import scip.constant.MsgCode;
import scip.exception.DataException;
import scip.permission.ProjectOrganizeApi;
import scip.permission.constant.PermissionConst;
import scip.permission.entity.ProjectOrganizeAdministratorEntity;
import scip.permission.entity.ProjectOrganizeEntity;
import scip.permission.entity.UserEntity;
import scip.permission.model.organize.*;
import scip.permission.service.*;
import scip.util.JsonUtil;
import scip.util.JsonUtilEx;
import scip.util.StringUtil;
import scip.util.UserProvider;
import scip.util.treeutil.ListToTreeUtil;
import scip.util.treeutil.SumTree;
import scip.util.treeutil.newtreeutil.TreeDotUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 组织机构
 * 组织架构：公司》部门》岗位》用户
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Api(tags = "项目组织管理", value = "ProjectOrganize")
@RestController
@RequestMapping("/ProjectOrganize")
@Slf4j
public class ProjectOrganizeController implements ProjectOrganizeApi {

    @Autowired
    private ProjectOrganizeService projectOrganizeService;
    @Autowired
    private UserService userService;

    @Autowired
    private ProjectOrganizeAdministratorService projectOrganizeAdministratorService;
    @Autowired
    private UserProvider userProvider;

    //---------------------------组织管理--------------------------------------------

    /**
     * 获取组织列表
     *
     * @param pagination
     * @return
     */
    @ApiOperation("获取组织列表")
    @GetMapping
    public ActionResult<ListVO<OrganizeListVO>> getList(Pagination pagination) {
        // 获取所有组织
        List<OrganizeModel> organizeList = JsonUtil
                .getJsonToList(projectOrganizeService.getAllCompanyList(pagination.getKeyword()), OrganizeModel.class);
        if (!userProvider.get().getIsAdministrator()) {
            // 通过权限转树
            List<ProjectOrganizeAdministratorEntity> listss = projectOrganizeAdministratorService.getProjectOrganizeAdministratorEntity(UserProvider.getLoginUserId());
            Set<String> orgIds = new HashSet<>(16);
            // 判断自己是哪些组织的管理员
            listss.stream().forEach(t-> {
                if (t != null) {
                    if (t.getThisLayerSelect() != null && t.getThisLayerSelect() == 1) {
                        orgIds.add(t.getOrganizeId());
                    }
                    if (t.getSubLayerSelect() != null && t.getSubLayerSelect() == 1) {
                        List<String> underOrganizations = projectOrganizeService.getUnderOrganizations(t.getOrganizeId());
                        orgIds.addAll(underOrganizations);
                    }
                }
            });
            List<String> list1 = new ArrayList<>(orgIds);
            // 得到所有有权限的组织
            List<ProjectOrganizeEntity> organizeName = projectOrganizeService.getOrganizeName(list1, pagination.getKeyword());
            organizeList = JsonUtil.getJsonToList(organizeName, OrganizeModel.class);
        }
        List<OrganizeModel> finalOrganizeList = organizeList;
        organizeList.forEach(t -> {
            if (PermissionConst.COMPANY.equals(t.getType())) {
                t.setIcon("icon-jk icon-jk-tree-organization3");
            } else {
                t.setIcon("icon-jk icon-jk-tree-department1");
            }
            // 处理断层
            if (StringUtil.isNotEmpty(t.getOrganizeIdTree())) {
                List<String> list1 = new ArrayList<>();
                String[] split = t.getOrganizeIdTree().split(",");
                list1 = Arrays.asList(split);
                Collections.reverse(list1);
                for (String orgId : list1) {
                    OrganizeModel organizeEntity1 = finalOrganizeList.stream().filter(organizeEntity -> organizeEntity.getId().equals(orgId)).findFirst().orElse(null);
                    if (organizeEntity1 != null && !organizeEntity1.getId().equals(t.getId())) {
                        t.setParentId(organizeEntity1.getId());
                        String[] split1 = t.getOrganizeIdTree().split(organizeEntity1.getId());
                        if (split1.length > 1) {
                            t.setFullName(projectOrganizeService.getFullNameByOrgIdTree(split1[1], "/"));
                        }
                        break;
                    }
                }
            }
        });
        List<SumTree<OrganizeModel>> trees = TreeDotUtils.convertListToTreeDot(organizeList);
        List<OrganizeListVO> listVO = JsonUtil.getJsonToList(trees, OrganizeListVO.class);
        listVO.forEach(t -> {
            t.setFullName(projectOrganizeService.getFullNameByOrgIdTree(t.getOrganizeIdTree(), "/"));
        });
        ListVO<OrganizeListVO> vo = new ListVO<>();
        vo.setList(listVO);
        return ActionResult.success(vo);
    }

    /**
     * 获取组织下拉框列表
     *
     * @return
     */
    @ApiOperation("获取组织下拉框列表")
    @GetMapping("/Selector/{id}")
    public ActionResult<ListVO<OrganizeSelectorVO>> getSelector(Pagination pagination, @PathVariable("id") String id) {
        List<ProjectOrganizeEntity> allList = projectOrganizeService.getList();
        if (!"0".equals(id)) {
            allList.remove(projectOrganizeService.getInfo(id));
        }
        allList = allList.stream().filter(t -> "1".equals(String.valueOf(t.getEnabledMark()))).collect(Collectors.toList());
        List<ProjectOrganizeEntity> dataAll = allList;
        if (!StringUtil.isEmpty(pagination.getKeyword())) {
            allList = allList.stream().filter(
                    t -> t.getFullName().contains(pagination.getKeyword()) || t.getEnCode().contains(pagination.getKeyword())
            ).collect(Collectors.toList());
        }
        List<ProjectOrganizeEntity> list = JsonUtil.getJsonToList(ListToTreeUtil.treeWhere(allList, dataAll), ProjectOrganizeEntity.class);
        list = list.stream().filter(t -> "company".equals(t.getCategory())).collect(Collectors.toList());
        List<OrganizeModel> models = JsonUtil.getJsonToList(list, OrganizeModel.class);
        for (OrganizeModel model : models) {
            model.setIcon("icon-jk icon-jk-tree-organization3");
        }

        models.forEach(t -> {
            t.setOrganize(projectOrganizeService.getFullNameByOrgIdTree(t.getOrganizeIdTree(), "/"));
            if (StringUtil.isNotEmpty(t.getOrganizeIdTree())) {
                String[] split = t.getOrganizeIdTree().split(",");
                if (split.length > 0) {
                    t.setOrganizeIds(Arrays.asList(split));
                } else {
                    t.setOrganizeIds(new ArrayList<>());
                }
            }
        });

        List<OrganizeModel> modelAll = new ArrayList<>();
        modelAll.addAll(models);
        List<SumTree<OrganizeModel>> trees = TreeDotUtils.convertListToTreeDotFilter(modelAll);
        List<OrganizeSelectorVO> listVO = JsonUtil.getJsonToList(trees, OrganizeSelectorVO.class);
        ListVO vo = new ListVO();
        vo.setList(listVO);
        return ActionResult.success(vo);
    }


    /**
     * 获取组织下拉框列表
     *
     * @return
     */
    @ApiOperation("获取组织下拉框列表")
    @GetMapping("/SelectorByAuth/{id}")
    public ActionResult<ListVO<OrganizeSelectorByAuthVO>> getSelectorByAuth(Pagination pagination, @PathVariable("id") String id) {
        List<ProjectOrganizeEntity> allList = projectOrganizeService.getList();
        ProjectOrganizeEntity entity = projectOrganizeService.getInfo(id);
        allList = allList.stream().filter(t -> "1".equals(String.valueOf(t.getEnabledMark()))).collect(Collectors.toList());
        List<ProjectOrganizeEntity> dataAll = allList;
        if (!StringUtil.isEmpty(pagination.getKeyword())) {
            allList = allList.stream().filter(
                    t -> t.getFullName().contains(pagination.getKeyword()) || t.getEnCode().contains(pagination.getKeyword())
            ).collect(Collectors.toList());
        }
        List<ProjectOrganizeEntity> list = JsonUtil.getJsonToList(ListToTreeUtil.treeWhere(allList, dataAll), ProjectOrganizeEntity.class);
        list = list.stream().filter(t -> "company".equals(t.getCategory())).collect(Collectors.toList());

        List<OrganizeByAuthModel> models = JsonUtil.getJsonToList(list, OrganizeByAuthModel.class);

        if (!userProvider.get().getIsAdministrator()) {
            // 通过权限转树
            List<ProjectOrganizeAdministratorEntity> listss = projectOrganizeAdministratorService.getProjectOrganizeAdministratorEntity(UserProvider.getLoginUserId());
            Set<String> orgIds = new HashSet<>(16);
            // 判断自己是哪些组织的管理员
            listss.stream().forEach(t-> {
                if (t != null) {
                    if (t.getThisLayerSelect() != null && t.getThisLayerSelect() == 1) {
                        orgIds.add(t.getOrganizeId());
                    }
                    if (t.getSubLayerSelect() != null && t.getSubLayerSelect() == 1) {
                        List<String> underOrganizations = projectOrganizeService.getUnderOrganizations(t.getOrganizeId());
                        orgIds.addAll(underOrganizations);
                    }
                }
            });
            List<String> list1 = new ArrayList<>(orgIds);
            // 得到所有有权限的组织
            List<ProjectOrganizeEntity> organizeName = projectOrganizeService.getOrganizeName(list1);
            organizeName = organizeName.stream().filter(t->PermissionConst.COMPANY.equals(t.getCategory())).collect(Collectors.toList());
            models = JsonUtil.getJsonToList(organizeName, OrganizeByAuthModel.class);
        }

        // 判断当前编辑的权限时候是否有上级
        if (entity != null) {
            if (models.stream().filter(t -> t.getId().equals(entity.getParentId())).findFirst().orElse(null) == null) {
                ProjectOrganizeEntity info = projectOrganizeService.getInfo(entity.getParentId());
                if (info != null) {
                    OrganizeByAuthModel jsonToBean = JsonUtil.getJsonToBean(info, OrganizeByAuthModel.class);
                    jsonToBean.setDisabled(true);
                    models.add(jsonToBean);
                }
            }
        }
        List<OrganizeByAuthModel> finalModels = models;
        models.forEach(t -> {
            if (PermissionConst.COMPANY.equals(t.getType())) {
                t.setIcon("icon-jk icon-jk-tree-organization3");
            } else {
                t.setIcon("icon-jk icon-jk-tree-department1");
            }
            // 处理断层
            if (StringUtil.isNotEmpty(t.getOrganizeIdTree())) {
                String[] split = t.getOrganizeIdTree().split(",");
                List<String> list1 = Arrays.asList(split);
                t.setOrganizeIds(list1);
                t.setOrganize(projectOrganizeService.getFullNameByOrgIdTree(t.getOrganizeIdTree(), "/"));
                List<String> list2 = new ArrayList<>(list1);
                Collections.reverse(list2);
                for (String orgId : list2) {
                    OrganizeModel organizeEntity1 = finalModels.stream().filter(organizeEntity -> organizeEntity.getId().equals(orgId)).findFirst().orElse(null);
                    if (organizeEntity1 != null && !organizeEntity1.getId().equals(t.getId())) {
                        t.setParentId(organizeEntity1.getId());
                        String[] split1 = t.getOrganizeIdTree().split(organizeEntity1.getId());
                        if (split1.length > 1) {
                            t.setFullName(projectOrganizeService.getFullNameByOrgIdTree(split1[1], "/"));
                        }
                        break;
                    }
                }
            }
        });
        List<SumTree<OrganizeByAuthModel>> trees = TreeDotUtils.convertListToTreeDot(models);
        List<OrganizeSelectorByAuthVO> listVO = JsonUtil.getJsonToList(trees, OrganizeSelectorByAuthVO.class);
        listVO.forEach(t -> {
            t.setFullName(projectOrganizeService.getFullNameByOrgIdTree(t.getOrganizeIdTree(), "/"));
        });
        ListVO<OrganizeSelectorByAuthVO> vo = new ListVO<>();
        vo.setList(listVO);
        return ActionResult.success(vo);
    }

    /**
     * 通过部门id获取部门下拉框下拉框
     *
     * @return
     */
    @ApiOperation("通过部门id获取部门下拉框")
    @PostMapping("/OrganizeCondition")
    public ActionResult organizeCondition(@RequestBody OrganizeConditionModel organizeConditionModel) {
        List<String> idList = new ArrayList<>(16);
        // 获取所有组织
        if (organizeConditionModel.getDepartIds().size() > 0) {
            idList.addAll(organizeConditionModel.getDepartIds());
            organizeConditionModel.getDepartIds().forEach(t -> {
                List<String> underOrganizations = projectOrganizeService.getUnderOrganizations(t);
                if (underOrganizations.size() > 0) {
                    idList.addAll(underOrganizations);
                }
            });
        }
        List<ProjectOrganizeEntity> listAll = projectOrganizeService.getListAll(idList, organizeConditionModel.getKeyword());
        List<OrganizeModel> organizeList = JsonUtil.getJsonToList(listAll, OrganizeModel.class);
        organizeList.forEach(t -> {
            t.setLastFullName(t.getFullName());
            t.setFullName(projectOrganizeService.getFullNameByOrgIdTree(t.getOrganizeIdTree(), "/"));
            t.setIcon("department".equals(t.getType()) ? "icon-jk icon-jk-tree-department1" : "icon-jk icon-jk-tree-organization3");
        });
        List<String> collect = organizeList.stream().map(SumTree::getParentId).collect(Collectors.toList());
        List<OrganizeModel> noParentId = organizeList.stream().filter(t->!collect.contains(t.getId()) && !"-1".equals(t.getParentId())).collect(Collectors.toList());
        noParentId.forEach(t->{
            if (StringUtil.isNotEmpty(t.getOrganizeIdTree())) {
                String[] split = t.getOrganizeIdTree().split(",");
                List<String> list = Arrays.asList(split);
                Collections.reverse(list);
                for (int i = 1; i < list.size(); i++) {
                    String orgId = list.get(i);
                    List<OrganizeModel> collect1 = organizeList.stream().filter(tt -> orgId.equals(tt.getId())).collect(Collectors.toList());
                    if (collect1.size() > 0) {
                        String[] split1 = StringUtil.isNotEmpty(t.getOrganizeIdTree()) ? t.getOrganizeIdTree().split(orgId) : new String[0];
                        if (split1.length > 0) {
                            t.setFullName(projectOrganizeService.getFullNameByOrgIdTree(split1[1], "/"));
                        }
                        t.setParentId(orgId);
                        break;
                    }
                }
            }
        });
        List<SumTree<OrganizeModel>> trees = TreeDotUtils.convertListToTreeDot(organizeList);
        List<OrganizeListVO> listVO = JsonUtil.getJsonToList(trees, OrganizeListVO.class);
        ListVO<OrganizeListVO> vo = new ListVO<>();
        vo.setList(listVO);
        return ActionResult.success(vo);
    }

    /**
     * 组织树形
     *
     * @return
     */
    @ApiOperation("获取组织/公司树形")
    @GetMapping("/Tree")
    public ActionResult<ListVO<OrganizeTreeVO>> tree() {
        List<ProjectOrganizeEntity> allList = projectOrganizeService.getList();
        List<ProjectOrganizeEntity> list = allList.stream().filter(t -> "1".equals(String.valueOf(t.getEnabledMark()))).collect(Collectors.toList());
        list = list.stream().filter(t -> "company".equals(t.getCategory())).collect(Collectors.toList());
        List<OrganizeModel> models = JsonUtil.getJsonToList(list, OrganizeModel.class);
        for (OrganizeModel model : models) {
            model.setIcon("icon-jk icon-jk-tree-organization3");
        }
        List<SumTree<OrganizeModel>> trees = TreeDotUtils.convertListToTreeDot(models);
        List<OrganizeTreeVO> listVO = JsonUtil.getJsonToList(trees, OrganizeTreeVO.class);
        //将子节点全部删除
        Iterator<OrganizeTreeVO> iterator = listVO.iterator();
        while (iterator.hasNext()) {
            OrganizeTreeVO orananizeTreeVO = iterator.next();
            if (!"-1".equals(orananizeTreeVO.getParentId())) {
                iterator.remove();
            }
        }
        ListVO vo = new ListVO();
        vo.setList(listVO);
        return ActionResult.success(vo);
    }

    /**
     * 获取组织信息
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("获取组织信息")
    @GetMapping("/{id}")
    public ActionResult<OrganizeInfoVO> info(@PathVariable("id") String id) throws DataException {
        ProjectOrganizeEntity entity = projectOrganizeService.getInfo(id);
        OrganizeInfoVO vo = JsonUtilEx.getJsonToBeanEx(entity, OrganizeInfoVO.class);
        if (StringUtil.isNotEmpty(entity.getOrganizeIdTree())) {
            String replace = entity.getOrganizeIdTree().replace(entity.getId(), "");
            if (StringUtil.isNotEmpty(replace) && !",".equals(replace)) {
                vo.setOrganizeIdTree(Arrays.asList(replace.split(",")));
            } else {
                vo.setOrganizeIdTree(Arrays.asList(new String[]{"-1"}));
            }
        }
        return ActionResult.success(vo);
    }

    /**
     * 新建组织
     *
     * @param organizeCrForm
     * @return
     */
    @OrganizePermission
    @ApiOperation("新建项目组织")
    @PostMapping("/project")
    public ActionResult createProject(@RequestBody @Valid OrganizeCrForm organizeCrForm) {
        ProjectOrganizeEntity entity = JsonUtil.getJsonToBean(organizeCrForm, ProjectOrganizeEntity.class);
        entity.setCategory("project");
        if (projectOrganizeService.isExistByFullName(entity, false, false)) {
            return ActionResult.fail("项目名称不能重复");
        }
        if (projectOrganizeService.isExistByEnCode(entity.getEnCode(), entity.getId())) {
            return ActionResult.fail("项目编号不能重复");
        }

        // 通过组织id获取父级组织
        String organizeIdTree = getOrganizeIdTree(entity);
        entity.setOrganizeIdTree(organizeIdTree);

        return ActionResult.success(MsgCode.SU001.get());
    }


    /**
     * 新建组织
     *
     * @param organizeCrForm
     * @return
     */
    @OrganizePermission
    @ApiOperation("新建组织")
    @PostMapping
    public ActionResult create(@RequestBody @Valid OrganizeCrForm organizeCrForm) {
        ProjectOrganizeEntity entity = JsonUtil.getJsonToBean(organizeCrForm, ProjectOrganizeEntity.class);
        entity.setCategory("company");
        if (projectOrganizeService.isExistByFullName(entity, false, false)) {
            return ActionResult.fail("公司名称不能重复");
        }
        if (projectOrganizeService.isExistByEnCode(entity.getEnCode(), entity.getId())) {
            return ActionResult.fail("公司名称不能重复");
        }

        // 通过组织id获取父级组织
        String organizeIdTree = getOrganizeIdTree(entity);
        entity.setOrganizeIdTree(organizeIdTree);

        return ActionResult.success(MsgCode.SU001.get());
    }

    /**
     * 更新组织
     *
     * @param id              主键值
     * @param organizeUpForm 实体对象
     * @return
     */
    @OrganizePermission
    @ApiOperation("更新组织")
    @PostMapping("/Update/{id}")
    public ActionResult update(@PathVariable("id") String id, @RequestBody @Valid OrganizeUpForm organizeUpForm) {
        List<ProjectOrganizeEntity> synList = new ArrayList<>();
        ProjectOrganizeEntity entity = JsonUtil.getJsonToBean(organizeUpForm, ProjectOrganizeEntity.class);
        ProjectOrganizeEntity info = projectOrganizeService.getInfo(organizeUpForm.getParentId());
        if (id.equals(entity.getParentId()) || (info != null && info.getOrganizeIdTree() != null && info.getOrganizeIdTree().contains(id))) {
            return ActionResult.fail("当前机构Id不能与父机构Id相同");
        }
        entity.setId(id);
        if (projectOrganizeService.isExistByFullName(entity, false, true)) {
            return ActionResult.fail("公司名称不能重复");
        }
        if (projectOrganizeService.isExistByEnCode(entity.getEnCode(), entity.getId())) {
            return ActionResult.fail("公司名称不能重复");
        }
        // 通过组织id获取父级组织
        String organizeIdTree = getOrganizeIdTree(entity);
        entity.setOrganizeIdTree(organizeIdTree);

        boolean flag = projectOrganizeService.update(id, entity);
        synList.add(entity);

        // 得到所有子组织或部门id
        if (info != null && info.getParentId() != null && !entity.getParentId().equals(info.getParentId())) {
            List<String> underOrganizations = projectOrganizeService.getUnderOrganizations(id);
            underOrganizations.forEach(t -> {
                ProjectOrganizeEntity info1 = projectOrganizeService.getInfo(t);
                if (StringUtil.isNotEmpty(info1.getOrganizeIdTree())) {
                    String organizeIdTrees = getOrganizeIdTree(info1);
                    info1.setOrganizeIdTree(organizeIdTrees);
                    projectOrganizeService.update(info1.getId(), info1);
                    synList.add(info1);
                }
            });
        }

        if (!flag) {
            return ActionResult.fail(MsgCode.FA002.get());
        }
        return ActionResult.success(MsgCode.SU004.get());
    }

    /**
     * 删除组织
     *
     * @param orgId 组织主键
     * @return
     */
    @OrganizePermission
    @ApiOperation("删除组织")
    @GetMapping("/Delete/{id}")
    public ActionResult<String> delete(@PathVariable("id") String orgId) {
        return projectOrganizeService.delete(orgId);
    }

    /**
     * 删除部门
     *
     * @param orgId 部门主键
     * @return
     */
    @OrganizePermission
    @ApiOperation("删除部门")
    @GetMapping("/Department/Delete/{id}")
    public ActionResult<String> deleteDepartment(@PathVariable("id") String orgId) {
        return projectOrganizeService.delete(orgId);
    }

    /**
     * 更新组织状态
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("更新组织状态")
    @PostMapping("/{id}/Actions/State")
    public ActionResult update(@PathVariable("id") String id) {
        ProjectOrganizeEntity organizeEntity = projectOrganizeService.getInfo(id);
        if (organizeEntity != null) {
            if ("1".equals(String.valueOf(organizeEntity.getEnabledMark()))) {
                organizeEntity.setEnabledMark(0);
            } else {
                organizeEntity.setEnabledMark(1);
            }
            projectOrganizeService.update(organizeEntity.getId(), organizeEntity);
            return ActionResult.success(MsgCode.SU004.get());
        }
        return ActionResult.success(MsgCode.FA002.get());
    }


    //---------------------------部门管理--------------------------------------------

    /**
     * 获取部门列表
     *
     * @param companyId
     * @return
     */
    @ApiOperation("获取部门列表")
    @GetMapping("/{companyId}/Department")
    public ActionResult<ListVO<OrganizeDepartListVO>> getListDepartment(@PathVariable("companyId") String companyId, Pagination pagination) {
        List<ProjectOrganizeEntity> dataAll = projectOrganizeService.getParentIdList(companyId);
        List<String> childId = dataAll.stream().map(t -> t.getId()).collect(Collectors.toList());
        List<ProjectOrganizeEntity> data = projectOrganizeService.getListAll(childId, pagination.getKeyword());
        //正序显示
        data = data.stream().sorted(Comparator.comparing(ProjectOrganizeEntity::getSortCode)).collect(Collectors.toList());
        List<OrganizeModel> models = JsonUtil.getJsonToList(data, OrganizeModel.class);
        if (!userProvider.get().getIsAdministrator()) {
            // 通过权限转树
            List<ProjectOrganizeAdministratorEntity> listss = projectOrganizeAdministratorService.getProjectOrganizeAdministratorEntity(UserProvider.getLoginUserId());
            Set<String> orgIds = new HashSet<>(16);
            // 判断自己是哪些组织的管理员
            listss.stream().forEach(t-> {
                if (t != null) {
                    if (t.getThisLayerSelect() != null && t.getThisLayerSelect() == 1) {
                        orgIds.add(t.getOrganizeId());
                    }
                    if (t.getSubLayerSelect() != null && t.getSubLayerSelect() == 1) {
                        List<String> underOrganizations = projectOrganizeService.getUnderOrganizations(t.getOrganizeId());
                        orgIds.addAll(underOrganizations);
                    }
                }
            });
            List<String> list1 = new ArrayList<>(orgIds);
            List<OrganizeModel> organizeModels = new ArrayList<>(16);

            models.forEach(t -> {
                list1.forEach(tt -> {
                    if (t.getId() != null && t.getId().equals(tt)) {
                        organizeModels.add(t);
                    }
                });
            });
            models = organizeModels;
        }
        // 给部门经理赋值
        for (OrganizeModel model : models) {
            if (!StringUtil.isEmpty(model.getManager())) {
                UserEntity entity = userService.getById(model.getManager());
                model.setManager(entity != null ? entity.getRealName() + "/" + entity.getAccount() : null);
            }
        }
        List<OrganizeDepartListVO> listvo = JsonUtil.getJsonToList(models, OrganizeDepartListVO.class);
        ListVO vo = new ListVO();
        vo.setList(listvo);
        return ActionResult.success(vo);
    }



    /**
     * 获取部门下拉框列表
     *
     * @return
     */
    @ApiOperation("获取部门下拉框列表")
    @GetMapping("/Department/Selector/{id}")
    public ActionResult<ListVO<OrganizeDepartSelectorListVO>> getListDepartment(@PathVariable("id") String id) {
        List<ProjectOrganizeEntity> allList = projectOrganizeService.getList();
        if (!"0".equals(id)) {
            allList.remove(projectOrganizeService.getInfo(id));
        }
        List<ProjectOrganizeEntity> data = allList.stream().filter(t -> "1".equals(String.valueOf(t.getEnabledMark()))).collect(Collectors.toList());
        List<OrganizeModel> models = JsonUtil.getJsonToList(data, OrganizeModel.class);
        for (OrganizeModel model : models) {
            if ("department".equals(model.getType())) {
                model.setIcon("icon-jk icon-jk-tree-department1");
            } else if ("company".equals(model.getType())) {
                model.setIcon("icon-jk icon-jk-tree-organization3");
            }
        }

        models.forEach(t -> {
            t.setOrganize(projectOrganizeService.getFullNameByOrgIdTree(t.getOrganizeIdTree(), "/"));
            if (StringUtil.isNotEmpty(t.getOrganizeIdTree())) {
                String[] split = t.getOrganizeIdTree().split(",");
                if (split.length > 0) {
                    t.setOrganizeIds(Arrays.asList(split));
                } else {
                    t.setOrganizeIds(new ArrayList<>());
                }
            }
        });

        List<SumTree<OrganizeModel>> trees = TreeDotUtils.convertListToTreeDotFilter(models);
        List<OrganizeDepartSelectorListVO> listVO = JsonUtil.getJsonToList(trees, OrganizeDepartSelectorListVO.class);
        ListVO vo = new ListVO();
        vo.setList(listVO);
        return ActionResult.success(vo);
    }

    /**
     * 获取部门下拉框列表
     *
     * @return
     */
    @ApiOperation("获取部门下拉框列表")
    @GetMapping("/Department/SelectorByAuth/{id}")
    public ActionResult<ListVO<OrganizeSelectorByAuthVO>> getDepartmentSelectorByAuth(@PathVariable("id") String id) {
        List<ProjectOrganizeEntity> allList = projectOrganizeService.getList();
        ProjectOrganizeEntity entity = projectOrganizeService.getInfo(id);
        if (!"0".equals(id)) {
            allList.remove(entity);
        }
        List<ProjectOrganizeEntity> data = allList.stream().filter(t -> "1".equals(String.valueOf(t.getEnabledMark()))).collect(Collectors.toList());
        List<OrganizeByAuthModel> models = JsonUtil.getJsonToList(data, OrganizeByAuthModel.class);
        if (!userProvider.get().getIsAdministrator()) {
            // 通过权限转树
            List<ProjectOrganizeAdministratorEntity> listss = projectOrganizeAdministratorService.getProjectOrganizeAdministratorEntity(UserProvider.getLoginUserId());
            Set<String> orgIds = new HashSet<>(16);
            // 判断自己是哪些组织的管理员
            listss.stream().forEach(t-> {
                if (t != null) {
                    if (t.getThisLayerSelect() != null && t.getThisLayerSelect() == 1) {
                        orgIds.add(t.getOrganizeId());
                    }
                    if (t.getSubLayerSelect() != null && t.getSubLayerSelect() == 1) {
                        List<String> underOrganizations = projectOrganizeService.getUnderOrganizations(t.getOrganizeId());
                        orgIds.addAll(underOrganizations);
                    }
                }
            });
            List<String> list1 = new ArrayList<>(orgIds);
            // 得到所有有权限的组织
            List<ProjectOrganizeEntity> organizeName = projectOrganizeService.getOrganizeName(list1);
            models = JsonUtil.getJsonToList(organizeName, OrganizeByAuthModel.class);
        }

        // 判断当前编辑的权限时候是否有上级
        if (entity != null) {
            if (models.stream().filter(t -> t.getId().equals(entity.getParentId())).findFirst().orElse(null) == null) {
                ProjectOrganizeEntity info = projectOrganizeService.getInfo(entity.getParentId());
                if (info != null) {
                    OrganizeByAuthModel jsonToBean = JsonUtil.getJsonToBean(info, OrganizeByAuthModel.class);
                    jsonToBean.setDisabled(true);
                    models.add(jsonToBean);
                }
            }
        }
        List<OrganizeByAuthModel> finalModels = models;
        models.forEach(t -> {
            if (PermissionConst.COMPANY.equals(t.getType())) {
                t.setIcon("icon-jk icon-jk-tree-organization3");
            } else {
                t.setIcon("icon-jk icon-jk-tree-department1");
            }
            // 处理断层
            if (StringUtil.isNotEmpty(t.getOrganizeIdTree())) {
                List<String> list1 = new ArrayList<>();
                String[] split = t.getOrganizeIdTree().split(",");
                list1 = Arrays.asList(split);
                List<String> list = new ArrayList<>(16);
                list1.forEach(orgId -> {
                    if (StringUtil.isNotEmpty(orgId)) {
                        list.add(orgId);
                    }
                });
                t.setOrganizeIds(list);
                t.setOrganize(projectOrganizeService.getFullNameByOrgIdTree(t.getOrganizeIdTree(), "/"));
                Collections.reverse(list1);
                for (String orgId : list1) {
                    OrganizeModel organizeEntity1 = finalModels.stream().filter(organizeEntity -> organizeEntity.getId().equals(orgId)).findFirst().orElse(null);
                    if (organizeEntity1 != null && !organizeEntity1.getId().equals(t.getId())) {
                        t.setParentId(organizeEntity1.getId());
                        String[] split1 = t.getOrganizeIdTree().split(organizeEntity1.getId());
                        if (split1.length > 1) {
                            t.setFullName(projectOrganizeService.getFullNameByOrgIdTree(split1[1], "/"));
                        }
                        break;
                    }
                }
            }
        });
        List<SumTree<OrganizeByAuthModel>> trees = TreeDotUtils.convertListToTreeDot(models);
        List<OrganizeSelectorByAuthVO> listVO = JsonUtil.getJsonToList(trees, OrganizeSelectorByAuthVO.class);
        listVO.forEach(t -> {
            t.setFullName(projectOrganizeService.getFullNameByOrgIdTree(t.getOrganizeIdTree(), "/"));
        });
        ListVO vo = new ListVO();
        vo.setList(listVO);
        return ActionResult.success(vo);
    }


    /**
     * 新建部门
     *
     * @param organizeDepartCrForm
     * @return
     */
    @OrganizePermission
    @ApiOperation("新建部门")
    @PostMapping("/Department")
    public ActionResult createDepartment(@RequestBody @Valid OrganizeDepartCrForm organizeDepartCrForm) {
        ProjectOrganizeEntity entity = JsonUtil.getJsonToBean(organizeDepartCrForm, ProjectOrganizeEntity.class);
        entity.setCategory("department");
        //判断同一个父级下是否含有同一个名称
        if (projectOrganizeService.isExistByFullName(entity, false, false)) {
            return ActionResult.fail("部门名称不能重复");
        }
        //判断同一个父级下是否含有同一个编码
        if (projectOrganizeService.isExistByEnCode(entity.getEnCode(), entity.getId())) {
            return ActionResult.fail("部门编码不能重复");
        }

        // 通过组织id获取父级组织
        String organizeIdTree = getOrganizeIdTree(entity);
        entity.setOrganizeIdTree(organizeIdTree);

        projectOrganizeService.create(entity);
        return ActionResult.success(MsgCode.SU001.get());
    }

    /**
     * 更新部门
     *
     * @param id                    主键值
     * @param oraganizeDepartUpForm
     * @return
     */
    @OrganizePermission
    @ApiOperation("更新部门")
    @PostMapping("/Department/{id}")
    public ActionResult updateDepartment(@PathVariable("id") String id, @RequestBody @Valid OrganizeDepartUpForm oraganizeDepartUpForm) {
        List<ProjectOrganizeEntity> synList = new ArrayList<>();
        ProjectOrganizeEntity entity = JsonUtil.getJsonToBean(oraganizeDepartUpForm, ProjectOrganizeEntity.class);
        ProjectOrganizeEntity info = projectOrganizeService.getInfo(oraganizeDepartUpForm.getParentId());
        if (id.equals(entity.getParentId()) || (info != null && info.getOrganizeIdTree() != null && info.getOrganizeIdTree().contains(id))) {
            return ActionResult.fail("当前机构Id不能与父机构Id相同");
        }
        entity.setId(id);

        //判断同一个父级下是否含有同一个名称
        if (projectOrganizeService.isExistByFullName(entity, false, true)) {
            return ActionResult.fail("部门名称不能重复");
        }
        //判断同一个父级下是否含有同一个编码
        if (projectOrganizeService.isExistByEnCode(entity.getEnCode(), entity.getId())) {
            return ActionResult.fail("部门编码不能重复");
        }

        // 通过组织id获取父级组织
        String organizeIdTree = getOrganizeIdTree(entity);
        entity.setOrganizeIdTree(organizeIdTree);

        boolean flag = projectOrganizeService.update(id, entity);
        synList.add(entity);

        // 得到所有子组织或部门id
        if (info.getParentId() != null && !entity.getParentId().equals(info.getParentId())) {
            List<String> underOrganizations = projectOrganizeService.getUnderOrganizations(id);
            underOrganizations.forEach(t -> {
                ProjectOrganizeEntity info1 = projectOrganizeService.getInfo(t);
                if (StringUtil.isNotEmpty(info1.getOrganizeIdTree())) {
                    String organizeIdTrees = getOrganizeIdTree(info1);
                    info1.setOrganizeIdTree(organizeIdTrees);
                    projectOrganizeService.update(info1.getId(), info1);
                    synList.add(info1);
                }
            });
        }

        if (!flag) {
            return ActionResult.fail(MsgCode.FA002.get());
        }
        return ActionResult.success(MsgCode.SU004.get());
    }



    /**
     * 更新部门状态
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("更新部门状态")
    @PostMapping("/Department/{id}/Actions/State")
    public ActionResult updateDepartment(@PathVariable("id") String id) {
        ProjectOrganizeEntity organizeEntity = projectOrganizeService.getInfo(id);
        if (organizeEntity != null) {
            if ("1".equals(String.valueOf(organizeEntity.getEnabledMark()))) {
                organizeEntity.setEnabledMark(0);
            } else {
                organizeEntity.setEnabledMark(1);
            }
            projectOrganizeService.update(organizeEntity.getId(), organizeEntity);
            return ActionResult.success(MsgCode.SU004.get());
        }
        return ActionResult.fail(MsgCode.FA002.get());
    }

    /**
     * 获取部门信息
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("获取部门信息")
    @GetMapping("/Department/{id}")
    public ActionResult<OrganizeDepartInfoVO> infoDepartment(@PathVariable("id") String id) throws DataException {
        ProjectOrganizeEntity entity = projectOrganizeService.getInfo(id);
        OrganizeDepartInfoVO vo = JsonUtilEx.getJsonToBeanEx(entity, OrganizeDepartInfoVO.class);
        List<String> list = new ArrayList<>();
        if (StringUtil.isNotEmpty(entity.getOrganizeIdTree())) {
            String[] split = entity.getOrganizeIdTree().split(",");
            if (split.length > 1) {
                for (int i = 0; i < split.length - 1; i++) {
                    list.add(split[i]);
                }
            }
        }
        vo.setOrganizeIdTree(list);
        return ActionResult.success(vo);
    }

    /**
     * 获取父级组织id
     *
     * @param entity
     * @return
     */
//    private String getOrganizeIdTree(ProjectOrganizeEntity entity) {
//        List<String> list = new ArrayList<>();
//        projectOrganizeService.getOrganizeIdTree(entity.getParentId(), list);
//        // 倒叙排放
//        Collections.reverse(list);
//        StringBuffer organizeIdTree = new StringBuffer();
//        for (String organizeParentId : list) {
//            organizeIdTree.append("," + organizeParentId);
//        }
//        String organizeParentIdTree = organizeIdTree.toString();
//        if (StringUtil.isNotEmpty(organizeParentIdTree)) {
//            organizeParentIdTree = organizeParentIdTree.replaceFirst(",", "");
//        }
//        return organizeParentIdTree;
//    }

    /**
     * 获取父级组织id
     *
     * @return
     */
    @Override
    @PostMapping("/getOrganizeIdTree")
    public String getOrganizeIdTree(@RequestBody ProjectOrganizeEntity entity) {
        List<String> list = new ArrayList<>();
        projectOrganizeService.getOrganizeIdTree(entity.getParentId(), list);
        // 倒叙排放
        Collections.reverse(list);
        StringBuffer organizeIdTree = new StringBuffer();
        for (String organizeParentId : list) {
            organizeIdTree.append("," + organizeParentId);
        }
        String organizeParentIdTree = organizeIdTree.toString();
        if (StringUtil.isNotEmpty(organizeParentIdTree)) {
            organizeParentIdTree = organizeParentIdTree.replaceFirst(",", "");
        }
        return organizeParentIdTree;
    }

    @Override
    @GetMapping("/getInfoById/{organizeId}")
    public ProjectOrganizeEntity getInfoById(@PathVariable("organizeId") String organizeId) {
        return Optional.ofNullable(projectOrganizeService.getInfo(organizeId)).orElse(new ProjectOrganizeEntity());
    }

    @Override
    @GetMapping("/getList")
    public List<ProjectOrganizeEntity> getList() {
        return projectOrganizeService.getList();
    }

    @Override
    @PostMapping("/getOrganizeName")
    public List<ProjectOrganizeEntity> getOrganizeName(@RequestBody List<String> id){
        return projectOrganizeService.getOrganizeName(id);
    }

    @Override
    @GetMapping("/getByFullName/{fullName}")
    public ProjectOrganizeEntity getByFullName(@PathVariable("fullName") String fullName){
        return projectOrganizeService.getByFullName(fullName);
    }

    @Override
    @GetMapping("/getOrganizeId/{organizeId}")
    public List<ProjectOrganizeEntity> getOrganizeId(@PathVariable("organizeId") String organizeId){
        List<ProjectOrganizeEntity> organizeList = new ArrayList<>();
        projectOrganizeService.getOrganizeId(organizeId, organizeList);
        return organizeList;
    }

    @Override
    @GetMapping("/organizeIdTree")
    public String getFullNameByOrgIdTree(@RequestParam("organizeIdTree") String organizeIdTree) {
        return projectOrganizeService.getFullNameByOrgIdTree(organizeIdTree, "/");
    }

    @Override
    @GetMapping("/getOrgMap")
    public Map<String, Object> getOrgMap(@RequestParam("type") String type, @RequestParam(value = "category",required = false) String category) {
        if (type.equals("id-fullName")){
            return projectOrganizeService.getOrgMap();
        } else if (type.equals("fullName-id")){
            return projectOrganizeService.getOrgNameAndId(category);
        } else {
            return projectOrganizeService.getOrgEncodeAndName(category);
        }
    }

    @Override
    @PostMapping("/save")
    public void save(@RequestBody ProjectOrganizeEntity entity) {
        projectOrganizeService.save(entity);
    }

    @Override
    @GetMapping("/getOrganizeByParentId")
    public List<ProjectOrganizeEntity> getOrganizeByParentId(){
        return projectOrganizeService.getOrganizeByParentId();
    }

    @Override
    @PostMapping("/updateOrganizeEntity/{organizeId}")
    public void updateOrganizeEntity(@PathVariable("organizeId") String organizeId,@RequestBody ProjectOrganizeEntity organizeEntity){
        projectOrganizeService.update(organizeId, organizeEntity);
    }

    @Override
    @GetMapping("/getOrganizeDepartmentAll/{organize}")
    public List<ProjectOrganizeEntity> getOrganizeDepartmentAll(@PathVariable("organize") String organize) {
        List<ProjectOrganizeEntity> list = new ArrayList<>();
        list.addAll(projectOrganizeService.getDepartmentAll(organize));
        return list;
    }

    @Override
    @GetMapping("/getUnderOrganizations/{organizeId}")
    public List<String> getUnderOrganizations(@PathVariable("organizeId")String organizeId) {
        return projectOrganizeService.getUnderOrganizations(organizeId);
    }

    @Override
    @GetMapping("/upWardRecursion")
    public List<String> upWardRecursion(String organizeId) {
        List<String> allUpOrgIDs = new ArrayList<>();
        projectOrganizeService.upWardRecursion(allUpOrgIDs,organizeId);
        return allUpOrgIDs;
    }

}
