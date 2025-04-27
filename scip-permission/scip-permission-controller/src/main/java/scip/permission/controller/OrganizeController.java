package scip.permission.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import scip.annotation.OrganizePermission;
import scip.base.ActionResult;
import scip.base.Pagination;
import scip.base.SynThirdInfoApi;
import scip.base.vo.ListVO;
import scip.constant.MsgCode;
import scip.exception.DataException;
import scip.intercept.IgnoreTenant;
import scip.permission.OrganizeApi;
import scip.permission.constant.PermissionConst;
import scip.permission.entity.OrganizeAdministratorEntity;
import scip.permission.entity.OrganizeEntity;
import scip.permission.entity.UserEntity;
import scip.permission.model.SynOrganizeModel;
import scip.permission.model.organize.*;
import scip.permission.service.OrganizeAdministratorService;
import scip.permission.service.OrganizeService;
import scip.permission.service.UserService;
import scip.util.JsonUtil;
import scip.util.JsonUtilEx;
import scip.util.StringUtil;
import scip.util.UserProvider;
import scip.util.treeutil.ListToTreeUtil;
import scip.util.treeutil.SumTree;
import scip.util.treeutil.newtreeutil.TreeDotUtils;

import javax.validation.Valid;
import java.util.*;
import java.util.concurrent.Executor;
import java.util.stream.Collectors;

/**
 * 组织机构
 * 组织架构：公司》部门》岗位》用户
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Api(tags = "组织管理", value = "Organize")
@RestController
@RequestMapping("/Organize")
@Slf4j
public class OrganizeController implements OrganizeApi {

    @Autowired
    private OrganizeService organizeService;
    @Autowired
    private UserService userService;
    @Autowired
    private SynThirdInfoApi synThirdInfoApi;
    /**
     * 取出线程池
     */
    @Autowired
    private Executor threadPoolExecutor;
    @Autowired
    private OrganizeAdministratorService organizeAdministratorService;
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
                .getJsonToList(organizeService.getAllCompanyList(pagination.getKeyword()), OrganizeModel.class);
        Map<String, OrganizeModel> organizeModelMap = new HashMap<>();
        organizeList.forEach(x -> {
            organizeModelMap.put(x.getId(), x);
        });
        if (!userProvider.get().getIsAdministrator()) {
            // 通过权限转树
            List<OrganizeAdministratorEntity> listss = organizeAdministratorService.getOrganizeAdministratorEntity(UserProvider.getLoginUserId());
            Set<String> orgIds = new HashSet<>(16);
            // 判断自己是哪些组织的管理员
            listss.stream().forEach(t -> {
                if (t != null) {
                    if (t.getThisLayerSelect() != null && t.getThisLayerSelect() == 1) {
                        orgIds.add(t.getOrganizeId());
                    }
                    if (t.getSubLayerSelect() != null && t.getSubLayerSelect() == 1) {
                        List<String> underOrganizations = organizeService.getUnderOrganizations(t.getOrganizeId());
                        orgIds.addAll(underOrganizations);
                    }
                }
            });
            List<String> list1 = new ArrayList<>(orgIds);
            // 得到所有有权限的组织
            List<OrganizeEntity> organizeName = organizeService.getOrganizeName(list1, pagination.getKeyword());
            organizeList = JsonUtil.getJsonToList(organizeName, OrganizeModel.class);
        }
        List<OrganizeModel> finalOrganizeList = organizeList;
        Map<String, OrganizeModel> finalOrganizeModelMap = new HashMap<>();
        finalOrganizeList.forEach(t -> {
            String orgId = t.getId();
            OrganizeModel organizeModel = finalOrganizeModelMap.getOrDefault(orgId, null);
            if (organizeModel == null) {
                finalOrganizeModelMap.put(orgId, organizeModel);
            }
        });
        organizeList.parallelStream().forEach(t -> {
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
//                    OrganizeModel organizeEntity1 = finalOrganizeList.stream().filter(organizeEntity -> organizeEntity.getId().equals(orgId)).findFirst().orElse(null);
                    OrganizeModel organizeEntity1 = finalOrganizeModelMap.getOrDefault(orgId, null);
                    if (organizeEntity1 != null && !organizeEntity1.getId().equals(t.getId())) {
                        t.setParentId(organizeEntity1.getId());
                        String[] split1 = t.getOrganizeIdTree().split(organizeEntity1.getId());
                        if (split1.length > 1) {
                            t.setFullName(organizeService.getFullNameByOrgIdTree(split1[1], "/", organizeModelMap));
                        }
                        break;
                    }
                }
            }
        });
        List<SumTree<OrganizeModel>> trees = TreeDotUtils.convertListToTreeDot(organizeList);
        List<OrganizeListVO> listVO = JsonUtil.getJsonToList(trees, OrganizeListVO.class);
        listVO.forEach(t -> {
            t.setFullName(organizeService.getFullNameByOrgIdTree(t.getOrganizeIdTree(), "/"));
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
        List<OrganizeEntity> allList = organizeService.getList();
        if (!"0".equals(id)) {
            allList.remove(organizeService.getInfo(id));
        }
        allList = allList.stream().filter(t -> "1".equals(String.valueOf(t.getEnabledMark()))).collect(Collectors.toList());
        List<OrganizeEntity> dataAll = allList;
        if (!StringUtil.isEmpty(pagination.getKeyword())) {
            allList = allList.stream().filter(
                    t -> t.getFullName().contains(pagination.getKeyword()) || t.getEnCode().contains(pagination.getKeyword())
            ).collect(Collectors.toList());
        }
        List<OrganizeEntity> list = JsonUtil.getJsonToList(ListToTreeUtil.treeWhere(allList, dataAll), OrganizeEntity.class);
        list = list.stream().filter(t -> "company".equals(t.getCategory())).collect(Collectors.toList());
        List<OrganizeModel> models = JsonUtil.getJsonToList(list, OrganizeModel.class);
        for (OrganizeModel model : models) {
            model.setIcon("icon-jk icon-jk-tree-organization3");
        }

        models.forEach(t -> {
            t.setOrganize(organizeService.getFullNameByOrgIdTree(t.getOrganizeIdTree(), "/"));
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
        List<OrganizeEntity> allList = organizeService.getList();
        OrganizeEntity entity = organizeService.getInfo(id);
        allList = allList.stream().filter(t -> "1".equals(String.valueOf(t.getEnabledMark()))).collect(Collectors.toList());
        List<OrganizeEntity> dataAll = allList;
        if (!StringUtil.isEmpty(pagination.getKeyword())) {
            allList = allList.stream().filter(
                    t -> t.getFullName().contains(pagination.getKeyword()) || t.getEnCode().contains(pagination.getKeyword())
            ).collect(Collectors.toList());
        }
        List<OrganizeEntity> list = JsonUtil.getJsonToList(ListToTreeUtil.treeWhere(allList, dataAll), OrganizeEntity.class);
        list = list.stream().filter(t -> "company".equals(t.getCategory())).collect(Collectors.toList());

        List<OrganizeByAuthModel> models = JsonUtil.getJsonToList(list, OrganizeByAuthModel.class);
        Map<String, OrganizeModel> finalOrganizeModelMap = new HashMap<>();
        models.forEach(x -> {
            finalOrganizeModelMap.put(x.getId(), x);
        });
        if (!userProvider.get().getIsAdministrator()) {
            // 通过权限转树
            List<OrganizeAdministratorEntity> listss = organizeAdministratorService.getOrganizeAdministratorEntity(UserProvider.getLoginUserId());
            Set<String> orgIds = new HashSet<>(16);
            // 判断自己是哪些组织的管理员
            listss.stream().forEach(t -> {
                if (t != null) {
                    if (t.getThisLayerSelect() != null && t.getThisLayerSelect() == 1) {
                        orgIds.add(t.getOrganizeId());
                    }
                    if (t.getSubLayerSelect() != null && t.getSubLayerSelect() == 1) {
                        List<String> underOrganizations = organizeService.getUnderOrganizations(t.getOrganizeId());
                        orgIds.addAll(underOrganizations);
                    }
                }
            });
            List<String> list1 = new ArrayList<>(orgIds);
            // 得到所有有权限的组织
            List<OrganizeEntity> organizeName = organizeService.getOrganizeName(list1);
            organizeName = organizeName.stream().filter(t -> PermissionConst.COMPANY.equals(t.getCategory())).collect(Collectors.toList());
            models = JsonUtil.getJsonToList(organizeName, OrganizeByAuthModel.class);
        }

        // 判断当前编辑的权限时候是否有上级
        if (entity != null) {
            if (models.stream().filter(t -> t.getId().equals(entity.getParentId())).findFirst().orElse(null) == null) {
                OrganizeEntity info = organizeService.getInfo(entity.getParentId());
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
                t.setOrganize(organizeService.getFullNameByOrgIdTree(t.getOrganizeIdTree(), "/", finalOrganizeModelMap));
                List<String> list2 = new ArrayList<>(list1);
                Collections.reverse(list2);
                for (String orgId : list2) {
                    OrganizeModel organizeEntity1 = finalModels.stream().filter(organizeEntity -> organizeEntity.getId().equals(orgId)).findFirst().orElse(null);
                    if (organizeEntity1 != null && !organizeEntity1.getId().equals(t.getId())) {
                        t.setParentId(organizeEntity1.getId());
                        String[] split1 = t.getOrganizeIdTree().split(organizeEntity1.getId());
                        if (split1.length > 1) {
                            t.setFullName(organizeService.getFullNameByOrgIdTree(split1[1], "/",finalOrganizeModelMap));
                        }
                        break;
                    }
                }
            }
        });
        List<SumTree<OrganizeByAuthModel>> trees = TreeDotUtils.convertListToTreeDot(models);
        List<OrganizeSelectorByAuthVO> listVO = JsonUtil.getJsonToList(trees, OrganizeSelectorByAuthVO.class);
        listVO.forEach(t -> {
            t.setFullName(organizeService.getFullNameByOrgIdTree(t.getOrganizeIdTree(), "/"));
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
                List<String> underOrganizations = organizeService.getUnderOrganizations(t);
                if (underOrganizations.size() > 0) {
                    idList.addAll(underOrganizations);
                }
            });
        }
        List<OrganizeEntity> listAll = organizeService.getListAll(idList, organizeConditionModel.getKeyword());
        List<OrganizeModel> organizeList = JsonUtil.getJsonToList(listAll, OrganizeModel.class);
        organizeList.forEach(t -> {
            t.setLastFullName(t.getFullName());
            t.setFullName(organizeService.getFullNameByOrgIdTree(t.getOrganizeIdTree(), "/"));
            t.setIcon("department".equals(t.getType()) ? "icon-jk icon-jk-tree-department1" : "icon-jk icon-jk-tree-organization3");
        });
        List<String> collect = organizeList.stream().map(SumTree::getParentId).collect(Collectors.toList());
        List<OrganizeModel> noParentId = organizeList.stream().filter(t -> !collect.contains(t.getId()) && !"-1".equals(t.getParentId())).collect(Collectors.toList());
        noParentId.forEach(t -> {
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
                            t.setFullName(organizeService.getFullNameByOrgIdTree(split1[1], "/"));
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
        List<OrganizeEntity> allList = organizeService.getList();
        List<OrganizeEntity> list = allList.stream().filter(t -> "1".equals(String.valueOf(t.getEnabledMark()))).collect(Collectors.toList());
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
        OrganizeEntity entity = organizeService.getInfo(id);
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
    @ApiOperation("新建组织")
    @PostMapping
    public ActionResult create(@RequestBody @Valid OrganizeCrForm organizeCrForm) {
        OrganizeEntity entity = JsonUtil.getJsonToBean(organizeCrForm, OrganizeEntity.class);
        entity.setCategory("company");
        if (organizeService.isExistByFullName(entity, false, false)) {
            return ActionResult.fail("公司名称不能重复");
        }
        if (organizeService.isExistByEnCode(entity.getEnCode(), entity.getId())) {
            return ActionResult.fail("公司编码不能重复");
        }

        // 通过组织id获取父级组织
        String organizeIdTree = getOrganizeIdTree(entity);
        entity.setOrganizeIdTree(organizeIdTree);

      String orgId=   organizeService.create(entity);
        threadPoolExecutor.execute(() -> {
            try {
                //创建组织后判断是否需要同步到企业微信
                synThirdInfoApi.createDepartmentSysToQy(new SynOrganizeModel(false, entity, ""));
                //创建组织后判断是否需要同步到钉钉
                synThirdInfoApi.createDepartmentSysToDing(new SynOrganizeModel(false, entity, ""));
            } catch (Exception e) {
                log.error("创建组织后同步失败到企业微信或钉钉失败，异常：" + e.getMessage());
            }
        });
        return ActionResult.success((Object) orgId);
    }

    /**
     * 新建组织
     *
     * @param organizeCrForm
     * @return
     */

    @ApiOperation("新建组织(无权限)")
    @PostMapping("/create")
    public ActionResult createByForm(@RequestBody @Valid OrganizeCrForm organizeCrForm) {
        OrganizeEntity entity = JsonUtil.getJsonToBean(organizeCrForm, OrganizeEntity.class);
        entity.setCategory("company");
        if (organizeService.isExistByFullName(entity, false, false)) {
            return ActionResult.fail("公司名称不能重复");
        }
        if (organizeService.isExistByEnCode(entity.getEnCode(), entity.getId())) {
            return ActionResult.fail("公司编码不能重复");
        }

        // 通过组织id获取父级组织
        String organizeIdTree = getOrganizeIdTree(entity);
        entity.setOrganizeIdTree(organizeIdTree);

        String orgId=   organizeService.create(entity);

        return ActionResult.success((Object) orgId);
    }


    /**
     * 更新组织
     *
     * @param id             主键值
     * @param organizeUpForm 实体对象
     * @return
     */
    @OrganizePermission
    @ApiOperation("更新组织")
    @PostMapping("/Update/{id}")
    public ActionResult update(@PathVariable("id") String id, @RequestBody @Valid OrganizeUpForm organizeUpForm) {
        List<OrganizeEntity> synList = new ArrayList<>();
        OrganizeEntity entity = JsonUtil.getJsonToBean(organizeUpForm, OrganizeEntity.class);
        OrganizeEntity info = organizeService.getInfo(organizeUpForm.getParentId());
        if (id.equals(entity.getParentId()) || (info != null && info.getOrganizeIdTree() != null && info.getOrganizeIdTree().contains(id))) {
            return ActionResult.fail("当前机构Id不能与父机构Id相同");
        }
        entity.setId(id);
        if (organizeService.isExistByFullName(entity, false, true)) {
            return ActionResult.fail("公司名称不能重复");
        }
        if (organizeService.isExistByEnCode(entity.getEnCode(), entity.getId())) {
            return ActionResult.fail("公司名称不能重复");
        }
        // 通过组织id获取父级组织
        String organizeIdTree = getOrganizeIdTree(entity);
        entity.setOrganizeIdTree(organizeIdTree);

        boolean flag = organizeService.update(id, entity);
        synList.add(entity);

        // 得到所有子组织或部门id
        if (info != null && info.getParentId() != null && !entity.getParentId().equals(info.getParentId())) {
            List<String> underOrganizations = organizeService.getUnderOrganizations(id);
            underOrganizations.forEach(t -> {
                OrganizeEntity info1 = organizeService.getInfo(t);
                if (StringUtil.isNotEmpty(info1.getOrganizeIdTree())) {
                    String organizeIdTrees = getOrganizeIdTree(info1);
                    info1.setOrganizeIdTree(organizeIdTrees);
                    organizeService.update(info1.getId(), info1);
                    synList.add(info1);
                }
            });
        }
        threadPoolExecutor.execute(() -> {
            synList.forEach(t -> {
                try {
                    //修改组织后判断是否需要同步到企业微信
                    synThirdInfoApi.updateDepartmentSysToQy(new SynOrganizeModel(false, t, ""));
                    //修改组织后判断是否需要同步到钉钉
                    synThirdInfoApi.updateDepartmentSysToDing(new SynOrganizeModel(false, t, ""));
                } catch (Exception e) {
                    log.error("修改组织后同步失败到企业微信或钉钉失败，异常：" + e.getMessage());
                }
            });
        });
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
        return organizeService.delete(orgId);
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
        return organizeService.delete(orgId);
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
        OrganizeEntity organizeEntity = organizeService.getInfo(id);
        if (organizeEntity != null) {
            if ("1".equals(String.valueOf(organizeEntity.getEnabledMark()))) {
                organizeEntity.setEnabledMark(0);
            } else {
                organizeEntity.setEnabledMark(1);
            }
            organizeService.update(organizeEntity.getId(), organizeEntity);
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
        List<OrganizeEntity> dataAll = organizeService.getParentIdList(companyId);
        List<String> childId = dataAll.stream().map(t -> t.getId()).collect(Collectors.toList());
        List<OrganizeEntity> data = organizeService.getListAll(childId, pagination.getKeyword());
        //正序显示
        data = data.stream().sorted(Comparator.comparing(OrganizeEntity::getSortCode)).collect(Collectors.toList());
        List<OrganizeModel> models = JsonUtil.getJsonToList(data, OrganizeModel.class);
        if (!userProvider.get().getIsAdministrator()) {
            // 通过权限转树
            List<OrganizeAdministratorEntity> listss = organizeAdministratorService.getOrganizeAdministratorEntity(UserProvider.getLoginUserId());
            Set<String> orgIds = new HashSet<>(16);
            // 判断自己是哪些组织的管理员
            listss.stream().forEach(t -> {
                if (t != null) {
                    if (t.getThisLayerSelect() != null && t.getThisLayerSelect() == 1) {
                        orgIds.add(t.getOrganizeId());
                    }
                    if (t.getSubLayerSelect() != null && t.getSubLayerSelect() == 1) {
                        List<String> underOrganizations = organizeService.getUnderOrganizations(t.getOrganizeId());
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
        List<OrganizeEntity> allList = organizeService.getList();
        if (!"0".equals(id)) {
            allList.remove(organizeService.getInfo(id));
        }
        Map<String, OrganizeModel> organizeEntityMap = new HashMap<>();
        List<OrganizeEntity> data = allList.stream().filter(t -> "1".equals(String.valueOf(t.getEnabledMark()))).collect(Collectors.toList());
        List<OrganizeModel> models = JsonUtil.getJsonToList(data, OrganizeModel.class);
        for (OrganizeModel model : models) {
            if ("department".equals(model.getType())) {
                model.setIcon("icon-jk icon-jk-tree-department1");
            } else if ("company".equals(model.getType())) {
                model.setIcon("icon-jk icon-jk-tree-organization3");
            }
            organizeEntityMap.put(model.getId(), model);
        }

        models.forEach(t -> {
            t.setOrganize(organizeService.getFullNameByOrgIdTree(t.getOrganizeIdTree(), "/", organizeEntityMap));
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
        List<OrganizeEntity> allList = organizeService.getList();
        OrganizeEntity entity = organizeService.getInfo(id);
        if (!"0".equals(id)) {
            allList.remove(entity);
        }
        List<OrganizeEntity> data = allList.stream().filter(t -> "1".equals(String.valueOf(t.getEnabledMark()))).collect(Collectors.toList());
        List<OrganizeByAuthModel> models = JsonUtil.getJsonToList(data, OrganizeByAuthModel.class);
        Map<String, OrganizeModel> organizeModelMap = new HashMap<>();
        models.forEach(x -> {
            organizeModelMap.put(x.getId(), x);
        });
        if (!userProvider.get().getIsAdministrator()) {
            // 通过权限转树
            List<OrganizeAdministratorEntity> listss = organizeAdministratorService.getOrganizeAdministratorEntity(UserProvider.getLoginUserId());
            Set<String> orgIds = new HashSet<>(16);
            // 判断自己是哪些组织的管理员
            listss.stream().forEach(t -> {
                if (t != null) {
                    if (t.getThisLayerSelect() != null && t.getThisLayerSelect() == 1) {
                        orgIds.add(t.getOrganizeId());
                    }
                    if (t.getSubLayerSelect() != null && t.getSubLayerSelect() == 1) {
                        List<String> underOrganizations = organizeService.getUnderOrganizations(t.getOrganizeId(), allList);
                        orgIds.addAll(underOrganizations);
                    }
                }
            });
            List<String> list1 = new ArrayList<>(orgIds);
            // 得到所有有权限的组织
            List<OrganizeEntity> organizeName = organizeService.getOrganizeName(list1);
            models = JsonUtil.getJsonToList(organizeName, OrganizeByAuthModel.class);
        }
        Map<String, OrganizeByAuthModel> finalOrganizeModelMap = new HashMap<>();
        models.forEach(t -> {
            String orgId = t.getId();
            OrganizeByAuthModel organizeModel = finalOrganizeModelMap.getOrDefault(orgId, null);
            if (organizeModel == null) {
                finalOrganizeModelMap.put(orgId, organizeModel);
            }
        });
        // 判断当前编辑的权限时候是否有上级
        if (entity != null) {
//            if (models.stream().filter(t -> t.getId().equals(entity.getParentId())).findFirst().orElse(null) == null) {
            if (finalOrganizeModelMap.getOrDefault(entity.getParentId(), null) == null) {
                OrganizeEntity info = organizeService.getInfo(entity.getParentId());
                if (info != null) {
                    OrganizeByAuthModel jsonToBean = JsonUtil.getJsonToBean(info, OrganizeByAuthModel.class);
                    jsonToBean.setDisabled(true);
                    models.add(jsonToBean);
                    finalOrganizeModelMap.put(info.getId(), jsonToBean);
                }
            }
        }
        List<OrganizeByAuthModel> finalModels = models;
        models.parallelStream().forEach(t -> {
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
                t.setOrganize(organizeService.getFullNameByOrgIdTree(t.getOrganizeIdTree(), "/", organizeModelMap));
                Collections.reverse(list1);
                for (String orgId : list1) {
//                    OrganizeModel organizeEntity1 = finalModels.stream().filter(organizeEntity -> organizeEntity.getId().equals(orgId)).findFirst().orElse(null);
                    OrganizeModel organizeEntity1 = finalOrganizeModelMap.getOrDefault(orgId, null);
                    if (organizeEntity1 != null && !organizeEntity1.getId().equals(t.getId())) {
                        t.setParentId(organizeEntity1.getId());
                        String[] split1 = t.getOrganizeIdTree().split(organizeEntity1.getId());
                        if (split1.length > 1) {
                            t.setFullName(organizeService.getFullNameByOrgIdTree(split1[1], "/", organizeModelMap));
                        }
                        break;
                    }
                }
            }
        });
        List<SumTree<OrganizeByAuthModel>> trees = TreeDotUtils.convertListToTreeDot(models);
        List<OrganizeSelectorByAuthVO> listVO = JsonUtil.getJsonToList(trees, OrganizeSelectorByAuthVO.class);
        listVO.forEach(t -> {
            t.setFullName(organizeService.getFullNameByOrgIdTree(t.getOrganizeIdTree(), "/"));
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
        OrganizeEntity entity = JsonUtil.getJsonToBean(organizeDepartCrForm, OrganizeEntity.class);
        entity.setCategory("department");
        //判断同一个父级下是否含有同一个名称
        if (organizeService.isExistByFullName(entity, false, false)) {
            return ActionResult.fail("部门名称不能重复");
        }
        //判断同一个父级下是否含有同一个编码
        if (organizeService.isExistByEnCode(entity.getEnCode(), entity.getId())) {
            return ActionResult.fail("部门编码不能重复");
        }

        // 通过组织id获取父级组织
        String organizeIdTree = getOrganizeIdTree(entity);
        entity.setOrganizeIdTree(organizeIdTree);

        organizeService.create(entity);
        threadPoolExecutor.execute(() -> {
            try {
                //创建部门后判断是否需要同步到企业微信
                synThirdInfoApi.createDepartmentSysToQy(new SynOrganizeModel(false, entity, ""));
                //创建部门后判断是否需要同步到钉钉
                synThirdInfoApi.createDepartmentSysToDing(new SynOrganizeModel(false, entity, ""));
            } catch (Exception e) {
                log.error("创建部门后同步失败到企业微信或钉钉失败，异常：" + e.getMessage());
            }
        });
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
        List<OrganizeEntity> synList = new ArrayList<>();
        OrganizeEntity entity = JsonUtil.getJsonToBean(oraganizeDepartUpForm, OrganizeEntity.class);
        OrganizeEntity info = organizeService.getInfo(oraganizeDepartUpForm.getParentId());
        if (id.equals(entity.getParentId()) || (info != null && info.getOrganizeIdTree() != null && info.getOrganizeIdTree().contains(id))) {
            return ActionResult.fail("当前机构Id不能与父机构Id相同");
        }
        entity.setId(id);

        //判断同一个父级下是否含有同一个名称
        if (organizeService.isExistByFullName(entity, false, true)) {
            return ActionResult.fail("部门名称不能重复");
        }
        //判断同一个父级下是否含有同一个编码
        if (organizeService.isExistByEnCode(entity.getEnCode(), entity.getId())) {
            return ActionResult.fail("部门编码不能重复");
        }

        // 通过组织id获取父级组织
        String organizeIdTree = getOrganizeIdTree(entity);
        entity.setOrganizeIdTree(organizeIdTree);

        boolean flag = organizeService.update(id, entity);
        synList.add(entity);

        // 得到所有子组织或部门id
        if (info.getParentId() != null && !entity.getParentId().equals(info.getParentId())) {
            List<String> underOrganizations = organizeService.getUnderOrganizations(id);
            underOrganizations.forEach(t -> {
                OrganizeEntity info1 = organizeService.getInfo(t);
                if (StringUtil.isNotEmpty(info1.getOrganizeIdTree())) {
                    String organizeIdTrees = getOrganizeIdTree(info1);
                    info1.setOrganizeIdTree(organizeIdTrees);
                    organizeService.update(info1.getId(), info1);
                    synList.add(info1);
                }
            });
        }

        threadPoolExecutor.execute(() -> {
            synList.forEach(t -> {
                try {
                    //修改部门后判断是否需要同步到企业微信
                    synThirdInfoApi.updateDepartmentSysToQy(new SynOrganizeModel(false, t, ""));
                    //修改部门后判断是否需要同步到钉钉
                    synThirdInfoApi.updateDepartmentSysToDing(new SynOrganizeModel(false, t, ""));
                } catch (Exception e) {
                    log.error("修改部门后同步失败到企业微信或钉钉失败，异常：" + e.getMessage());
                }
            });
        });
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
        OrganizeEntity organizeEntity = organizeService.getInfo(id);
        if (organizeEntity != null) {
            if ("1".equals(String.valueOf(organizeEntity.getEnabledMark()))) {
                organizeEntity.setEnabledMark(0);
            } else {
                organizeEntity.setEnabledMark(1);
            }
            organizeService.update(organizeEntity.getId(), organizeEntity);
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
        OrganizeEntity entity = organizeService.getInfo(id);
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
//    private String getOrganizeIdTree(OrganizeEntity entity) {
//        List<String> list = new ArrayList<>();
//        organizeService.getOrganizeIdTree(entity.getParentId(), list);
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
    public String getOrganizeIdTree(@RequestBody OrganizeEntity entity) {
        List<String> list = new ArrayList<>();
        organizeService.getOrganizeIdTree(entity.getParentId(), list);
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
    public OrganizeEntity getInfoById(@PathVariable("organizeId") String organizeId) {
        return Optional.ofNullable(organizeService.getInfo(organizeId)).orElse(new OrganizeEntity());
    }

    @Override
    @GetMapping("/getList")
    public List<OrganizeEntity> getList() {
        return organizeService.getList();
    }

    @Override
    @GetMapping("/getListForTenant")
    @IgnoreTenant
    public List<OrganizeEntity> getListForTenant(@RequestParam("tenantId") String tenantId) {
        return organizeService.getListForTenant(tenantId);
    }

    @Override
    @PostMapping("/getOrganizeName")
    public List<OrganizeEntity> getOrganizeName(@RequestBody List<String> id) {
        return organizeService.getOrganizeName(id);
    }

    @Override
    @GetMapping("/getByFullName/{fullName}")
    public OrganizeEntity getByFullName(@PathVariable("fullName") String fullName) {
        return organizeService.getByFullName(fullName);
    }

    @Override
    @GetMapping("/getOrganizeId/{organizeId}")
    public List<OrganizeEntity> getOrganizeId(@PathVariable("organizeId") String organizeId) {
        List<OrganizeEntity> organizeList = new ArrayList<>();
        organizeService.getOrganizeId(organizeId, organizeList);
        return organizeList;
    }

    @Override
    @GetMapping("/organizeIdTree")
    public String getFullNameByOrgIdTree(@RequestParam("organizeIdTree") String organizeIdTree) {
        return organizeService.getFullNameByOrgIdTree(organizeIdTree, "/");
    }

    @Override
    @GetMapping("/getOrgMap")
    public Map<String, Object> getOrgMap(@RequestParam("type") String type, @RequestParam(value = "category", required = false) String category) {
        if (type.equals("id-fullName")) {
            return organizeService.getOrgMap();
        } else if (type.equals("fullName-id")) {
            return organizeService.getOrgNameAndId(category);
        } else {
            return organizeService.getOrgEncodeAndName(category);
        }
    }

    @Override
    @PostMapping("/save")
    public void save(@RequestBody OrganizeEntity entity) {
        organizeService.save(entity);
    }

    @Override
    @GetMapping("/getOrganizeByParentId")
    public List<OrganizeEntity> getOrganizeByParentId() {
        return organizeService.getOrganizeByParentId();
    }

    @Override
    @PostMapping("/updateOrganizeEntity/{organizeId}")
    public void updateOrganizeEntity(@PathVariable("organizeId") String organizeId, @RequestBody OrganizeEntity organizeEntity) {
        organizeService.update(organizeId, organizeEntity);
    }

    @Override
    @GetMapping("/getOrganizeDepartmentAll/{organize}")
    public List<OrganizeEntity> getOrganizeDepartmentAll(@PathVariable("organize") String organize) {
        List<OrganizeEntity> list = new ArrayList<>();
        list.addAll(organizeService.getDepartmentAll(organize));
        return list;
    }

    @Override
    @GetMapping("/getUnderOrganizations/{organizeId}")
    public List<String> getUnderOrganizations(@PathVariable("organizeId") String organizeId) {
        return organizeService.getUnderOrganizations(organizeId);
    }

//    @Override
//    @GetMapping("/getUnderOrganizationInfos")
//    public List<OrganizeEntity> getUnderOrganizationInfos(@RequestParam("organizeId") String organizeId) {
//        if (StringUtils.isEmpty(organizeId)) {
//            organizeId = userProvider.get().getOrganizeId();
//        }
//        return organizeService.getUnderOrganizationInfos(organizeId,null);
//    }
    @Override
    @GetMapping("/getUnderOrganizationInfos")
    public List<OrganizeEntity> getUnderOrganizationInfos(@RequestParam("organizeId") String organizeId,@RequestParam(value = "organizationId",required = false)String organizationId) {
        if (StringUtils.isEmpty(organizeId)) {
            organizeId = userProvider.get().getOrganizeId();
        }
        return organizeService.getUnderOrganizationInfos(organizeId,organizationId);
    }

    @Override
    @GetMapping("/getUnderDeptment")
    public List<OrganizeEntity> getUnderDeptment(@RequestParam("organizeId") String organizeId) {
        if (StringUtils.isEmpty(organizeId)) {
            organizeId = userProvider.get().getOrganizeId();
        }
        return organizeService.getUnderDeptment(organizeId);
    }

    @GetMapping("/getChildDepartment")
    public List<OrganizeDepartListVO> getChildDepartment(@RequestParam("organizeId") String organizeId) {
        if (StringUtils.isEmpty(organizeId)) {
            organizeId = userProvider.get().getOrganizeId();
        }
        return organizeService.getChildDepartment(organizeId);
    }

    @Override
    @GetMapping("/upWardRecursion")
    public List<String> upWardRecursion(String organizeId) {
        List<String> allUpOrgIDs = new ArrayList<>();
        organizeService.upWardRecursion(allUpOrgIDs, organizeId);
        return allUpOrgIDs;
    }

    @Override
    @GetMapping("/getDepartmentSelectorByAuth/{id}")
    public ListVO<OrganizeSelectorByAuthVO> getDepartmentSelectorByAuth(@PathVariable("id") String id, @RequestParam("tenantId") String tenantId) {
        List<OrganizeEntity> allList = organizeService.getListForTenant(tenantId);
        OrganizeEntity entity = organizeService.getInfo(id, tenantId);
        if (!"0".equals(id)) {
            allList.remove(entity);
        }
        List<OrganizeEntity> data = allList.stream().filter(t -> "1".equals(String.valueOf(t.getEnabledMark()))).collect(Collectors.toList());
        List<OrganizeByAuthModel> models = JsonUtil.getJsonToList(data, OrganizeByAuthModel.class);
        if (!userProvider.get().getIsAdministrator()) {
            // 通过权限转树
            List<OrganizeAdministratorEntity> listss = organizeAdministratorService.getOrganizeAdministratorEntity(UserProvider.getLoginUserId(), tenantId);
            Set<String> orgIds = new HashSet<>(16);
            // 判断自己是哪些组织的管理员
            listss.stream().forEach(t -> {
                if (t != null) {
                    if (t.getThisLayerSelect() != null && t.getThisLayerSelect() == 1) {
                        orgIds.add(t.getOrganizeId());
                    }
                    if (t.getSubLayerSelect() != null && t.getSubLayerSelect() == 1) {
                        List<String> underOrganizations = organizeService.getUnderOrganizations(t.getOrganizeId(), tenantId);
                        orgIds.addAll(underOrganizations);
                    }
                }
            });
            List<String> list1 = new ArrayList<>(orgIds);
            // 得到所有有权限的组织
            List<OrganizeEntity> organizeName = organizeService.getOrganizeName(list1);
            models = JsonUtil.getJsonToList(organizeName, OrganizeByAuthModel.class);
        }

        // 判断当前编辑的权限时候是否有上级
        if (entity != null) {
            if (models.stream().filter(t -> t.getId().equals(entity.getParentId())).findFirst().orElse(null) == null) {
                OrganizeEntity info = organizeService.getInfo(entity.getParentId(), tenantId);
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
                t.setOrganize(organizeService.getFullNameByOrgIdTree(t.getOrganizeIdTree(), "/", tenantId));
                Collections.reverse(list1);
                for (String orgId : list1) {
                    OrganizeModel organizeEntity1 = finalModels.stream().filter(organizeEntity -> organizeEntity.getId().equals(orgId)).findFirst().orElse(null);
                    if (organizeEntity1 != null && !organizeEntity1.getId().equals(t.getId())) {
                        t.setParentId(organizeEntity1.getId());
                        String[] split1 = t.getOrganizeIdTree().split(organizeEntity1.getId());
                        if (split1.length > 1) {
                            t.setFullName(organizeService.getFullNameByOrgIdTree(split1[1], "/", tenantId));
                        }
                        break;
                    }
                }
            }
        });
        List<SumTree<OrganizeByAuthModel>> trees = TreeDotUtils.convertListToTreeDot(models);
        List<OrganizeSelectorByAuthVO> listVO = JsonUtil.getJsonToList(trees, OrganizeSelectorByAuthVO.class);
        listVO.forEach(t -> {
            t.setFullName(organizeService.getFullNameByOrgIdTree(t.getOrganizeIdTree(), "/", tenantId));
        });
        ListVO vo = new ListVO();
        vo.setList(listVO);
        return vo;
    }

    @Override
    @GetMapping("/Department/Selector/{id}/{tenantId}")
    public ListVO<OrganizeDepartSelectorListVO> getListDepartmentForTenant(@PathVariable("id") String id, @PathVariable("tenantId") String tenantId) {
        List<OrganizeEntity> allList = organizeService.getList();
        if (!"0".equals(id)) {
            allList.remove(organizeService.getInfo(id, tenantId));
        }
        List<OrganizeEntity> data = allList.stream().filter(t -> "1".equals(String.valueOf(t.getEnabledMark()))).collect(Collectors.toList());
        List<OrganizeModel> models = JsonUtil.getJsonToList(data, OrganizeModel.class);
        for (OrganizeModel model : models) {
            if ("department".equals(model.getType())) {
                model.setIcon("icon-jk icon-jk-tree-department1");
            } else if ("company".equals(model.getType())) {
                model.setIcon("icon-jk icon-jk-tree-organization3");
            }
        }

        models.forEach(t -> {
            t.setOrganize(organizeService.getFullNameByOrgIdTree(t.getOrganizeIdTree(), "/", tenantId));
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
        return vo;
    }


    @Override
    @GetMapping("/getParentOrgByIds")
    public OrganizeEntity getParentOrgByIds(@RequestParam("ids") String ids) {
        return organizeService.getParentOrgByIds(ids);
    }


}
