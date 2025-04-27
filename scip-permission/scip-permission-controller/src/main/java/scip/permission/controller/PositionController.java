package scip.permission.controller;

import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import scip.annotation.PositionPermission;
import scip.base.ActionResult;
import scip.base.DictionaryDataApi;
import scip.base.entity.DictionaryDataEntity;
import scip.base.vo.ListVO;
import scip.base.vo.PageListVO;
import scip.base.vo.PaginationVO;
import scip.constant.MsgCode;
import scip.exception.DataException;
import scip.permission.PositionApi;
import scip.permission.constant.PermissionConst;
import scip.permission.entity.OrganizeEntity;
import scip.permission.entity.OrganizeRelationEntity;
import scip.permission.entity.PositionEntity;
import scip.permission.entity.UserEntity;
import scip.permission.entity.UserRelationEntity;
import scip.permission.model.permission.PermissionModel;
import scip.permission.model.position.PaginationPosition;
import scip.permission.model.position.PosOrgConditionModel;
import scip.permission.model.position.PosOrgModel;
import scip.permission.model.position.PositionConditionModel;
import scip.permission.model.position.PositionConditionSelectorVO;
import scip.permission.model.position.PositionCrForm;
import scip.permission.model.position.PositionInfoVO;
import scip.permission.model.position.PositionListAllVO;
import scip.permission.model.position.PositionListVO;
import scip.permission.model.position.PositionSelectorVO;
import scip.permission.model.position.PositionUpForm;
import scip.permission.model.position.PositionVo;
import scip.permission.service.OrganizeRelationService;
import scip.permission.service.OrganizeService;
import scip.permission.service.PositionService;
import scip.permission.service.UserRelationService;
import scip.permission.service.UserService;
import scip.permission.util.PermissionUtil;
import scip.util.JsonUtil;
import scip.util.JsonUtilEx;
import scip.util.RandomUtil;
import scip.util.StringUtil;
import scip.util.treeutil.ListToTreeUtil;
import scip.util.treeutil.SumTree;
import scip.util.treeutil.newtreeutil.TreeDotUtils;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 岗位信息
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Api(tags = "岗位管理", value = "Position")
@RestController
@RequestMapping("/Position")
public class PositionController implements PositionApi {
    @Autowired
    private UserRelationService userRelationService;
    @Autowired
    private UserService userService;
    @Autowired
    private PositionService positionService;
    @Autowired
    private OrganizeService organizeService;
    @Autowired
    private DictionaryDataApi dictionaryDataApi;
    @Autowired
    private OrganizeRelationService organizeRelationService;

    /**
     * 获取岗位管理信息列表
     *
     * @param paginationPosition
     * @return
     */
    @ApiOperation("获取岗位列表（分页）")
    @GetMapping
    public ActionResult<PageListVO<PositionListVO>> list(PaginationPosition paginationPosition) {
        List<OrganizeEntity> list = organizeService.getList().stream().filter(t -> "1".equals(String.valueOf(t.getEnabledMark()))).collect(Collectors.toList());
        List<PositionEntity> data = positionService.getList(paginationPosition);
        //添加部门信息，部门映射到organizeId
        List<PositionListVO> voList = JsonUtil.getJsonToList(data, PositionListVO.class);
        //添加部门信息
        for (PositionListVO entity1 : voList) {
            OrganizeEntity entity = list.stream().filter(t -> t.getId().equals(entity1.getOrganizeId())).findFirst().orElse(new OrganizeEntity());
            if (entity1.getOrganizeId().equals(entity.getId())) {
                entity1.setDepartment(entity.getFullName());
            }
            entity1.setDepartment(PermissionUtil.getLinkInfoByOrgId(entity1.getOrganizeId(), organizeService, false));
        }
        //将type成中文名
        List<DictionaryDataEntity> dictionaryDataEntities = dictionaryDataApi.getDicList("dae93f2fd7cd4df999d32f8750fa6a1e");
        for (PositionListVO entity1 : voList) {
            DictionaryDataEntity entity = dictionaryDataEntities.stream().filter(t -> t.getEnCode().equals(entity1.getType())).findFirst().orElse(null);
            if (entity != null) {
                entity1.setType(entity.getFullName());
            }
        }
        PaginationVO paginationVO = JsonUtil.getJsonToBean(paginationPosition, PaginationVO.class);
        return ActionResult.page(voList, paginationVO);
    }

    /**
     * 列表
     *
     * @return
     */
    @ApiOperation("列表")
    @GetMapping("/All")
    public ActionResult<ListVO<PositionListAllVO>> listAll() {
        List<PositionEntity> list = positionService.getList().stream().filter(
                t -> "1".equals(String.valueOf(t.getEnabledMark()))
        ).collect(Collectors.toList());
        List<PositionListAllVO> vos = JsonUtil.getJsonToList(list, PositionListAllVO.class);
        ListVO<PositionListAllVO> vo = new ListVO<>();
        vo.setList(vos);
        return ActionResult.success(vo);
    }

    /**
     * 树形（机构+岗位）
     *
     * @return
     */
    @ApiOperation("获取岗位下拉列表（公司+部门+岗位）")
    @GetMapping("/Selector")
    public ActionResult selector() {
        List<PositionEntity> list1 = positionService.getList();
        List<OrganizeEntity> list2 = organizeService.getList();
        List<PosOrgModel> posList = new ArrayList<>();
        for (PositionEntity entity : list1) {
            PosOrgModel posOrgModel = JsonUtil.getJsonToBean(entity, PosOrgModel.class);
            String organizeId = entity.getOrganizeId();
            posOrgModel.setParentId(organizeId);
            posOrgModel.setType("position");
            posOrgModel.setIcon("icon-jk icon-jk-tree-position1");
            OrganizeEntity organizeEntity = organizeService.getInfo(organizeId);
            if (organizeEntity != null) {
                posOrgModel.setOrganize(organizeService.getFullNameByOrgIdTree(organizeEntity.getOrganizeIdTree(), "/"));
                posOrgModel.setOrganizeIds(organizeService.getOrgIdTree(organizeEntity));
            } else {
                posOrgModel.setOrganizeIds(new ArrayList<>());
            }
            posList.add(posOrgModel);
        }
        List<PosOrgModel> orgList = JsonUtil.getJsonToList(list2, PosOrgModel.class);
        for (PosOrgModel entity1 : orgList) {
            if ("department".equals(entity1.getType())) {
                entity1.setIcon("icon-jk icon-jk-tree-department1");
            } else if ("company".equals(entity1.getType())) {
                entity1.setIcon("icon-jk icon-jk-tree-organization3");
            }
            OrganizeEntity organizeEntity = organizeService.getInfo(entity1.getId());
            if (organizeEntity != null) {
                entity1.setOrganize(organizeService.getFullNameByOrgIdTree(organizeEntity.getOrganizeIdTree(), "/"));
                entity1.setOrganizeIds(organizeService.getOrgIdTree(organizeEntity));
            } else {
                entity1.setOrganizeIds(new ArrayList<>());
            }
            entity1.setOrganizeIds(new ArrayList<>());
        }
        JSONArray objects = ListToTreeUtil.treeWhere(posList, orgList);
        List<PosOrgModel> jsonToList = JsonUtil.getJsonToList(objects, PosOrgModel.class);

        List<PosOrgModel> list = new ArrayList<>(16);
        // 得到角色的值
        List<PosOrgModel> collect = jsonToList.stream().filter(t -> "position".equals(t.getType())).sorted(Comparator.comparing(PosOrgModel::getSortCode)).collect(Collectors.toList());
        list.addAll(collect);
        jsonToList.removeAll(collect);

        List<PosOrgModel> collect1 = jsonToList.stream()
                .sorted(Comparator.comparing((PosOrgModel pos) -> {
                            return pos.getSortCode() == null ? "0" : pos.getSortCode(); // 处理空值
                        }
                ).thenComparing(PosOrgModel::getCreatorTime, Comparator.reverseOrder())).collect(Collectors.toList());
        list.addAll(collect1);
        List<SumTree<PosOrgModel>> trees = TreeDotUtils.convertListToTreeDot(list);
        List<PositionSelectorVO> jsonToList1 = JsonUtil.getJsonToList(trees, PositionSelectorVO.class);
        ListVO vo = new ListVO();
        vo.setList(jsonToList1);
        return ActionResult.success(vo);
    }

    /**
     * 通过部门、岗位获取岗位下拉框
     *
     * @return
     */
    @ApiOperation("通过部门、岗位获取岗位下拉框")
    @PostMapping("/PositionCondition")
    public ActionResult<ListVO<PositionConditionSelectorVO>> positionCondition(@RequestBody PositionConditionModel positionConditionModel) {
        // 定义返回对象
        List<PositionConditionSelectorVO> modelList = new ArrayList<>();
        List<String> list = new ArrayList<>(16);
        if (positionConditionModel.getDepartIds() != null) {
            list.addAll(positionConditionModel.getDepartIds());
        }
        // 获取岗位关系
        List<String> collect = organizeRelationService.getRelationListByOrganizeId(list, PermissionConst.POSITION).stream().map(OrganizeRelationEntity::getObjectId).collect(Collectors.toList());
        if (positionConditionModel.getPositionIds() != null) {
            collect.addAll(positionConditionModel.getPositionIds());
        }
        collect = collect.stream().distinct().collect(Collectors.toList());
        // 岗位信息
        List<PositionEntity> positionName = positionService.getPositionName(collect, positionConditionModel.getKeyword());
        positionName = positionName.stream().filter(t -> "1".equals(String.valueOf(t.getEnabledMark()))).collect(Collectors.toList());
        List<PosOrgConditionModel> posOrgModels = new ArrayList<>(16);
        positionName.forEach(t -> {
            PosOrgConditionModel posOrgModel = JsonUtil.getJsonToBean(t, PosOrgConditionModel.class);
            posOrgModel.setOrganizeId(t.getOrganizeId());
            posOrgModel.setParentId(t.getOrganizeId());
            posOrgModel.setType("position");
            posOrgModel.setIcon("icon-jk icon-jk-tree-position1");
            posOrgModels.add(posOrgModel);
        });

        // 处理组织
        // 得到组织的id
        List<String> collect2 = posOrgModels.stream().map(PosOrgConditionModel::getOrganizeId).distinct().collect(Collectors.toList());
        // 得到所有的组织信息
        List<OrganizeEntity> organizeName = organizeService.getOrganizeName(collect2);
        organizeName.forEach(org -> {
            PosOrgConditionModel orgVo = JsonUtil.getJsonToBean(org, PosOrgConditionModel.class);
            if ("department".equals(orgVo.getType())) {
                orgVo.setIcon("icon-jk icon-jk-tree-department1");
            } else if ("company".equals(orgVo.getType())) {
                orgVo.setIcon("icon-jk icon-jk-tree-organization3");
            }
            // 处理断层
            if (StringUtil.isNotEmpty(org.getOrganizeIdTree())) {
                List<String> list1 = new ArrayList<>();
                String[] split = org.getOrganizeIdTree().split(",");
                list1 = Arrays.asList(split);
                Collections.reverse(list1);
                for (String orgId : list1) {
                    OrganizeEntity organizeEntity1 = organizeName.stream().filter(organizeEntity -> organizeEntity.getId().equals(orgId)).findFirst().orElse(null);
                    if (organizeEntity1 != null && !organizeEntity1.getId().equals(orgVo.getId())) {
                        orgVo.setParentId(organizeEntity1.getId());
                        String[] split1 = org.getOrganizeIdTree().split(organizeEntity1.getId());
                        if (split1.length > 1) {
                            orgVo.setFullName(organizeService.getFullNameByOrgIdTree(split1[1], "/"));
                        }
                        break;
                    }
                }
            }
            posOrgModels.add(orgVo);
        });

        List<SumTree<PosOrgConditionModel>> trees = TreeDotUtils.convertListToTreeDot(posOrgModels);
        List<PositionConditionSelectorVO> positionSelectorVO = JsonUtil.getJsonToList(trees, PositionConditionSelectorVO.class);
        // 处理数据
        positionSelectorVO.forEach(t -> {
            if (!"position".equals(t.getType())) {
                t.setFullName(organizeService.getFullNameByOrgIdTree(t.getOrganizeIdTree(), "/"));
            }
        });
        modelList.addAll(positionSelectorVO);
        ListVO vo = new ListVO();
        vo.setList(modelList);
        return ActionResult.success(vo);
    }

    /**
     * 通过组织id获取岗位列表
     *
     * @param organizeId 主键值
     * @return
     */
    @ApiOperation("通过组织id获取岗位列表")
    @GetMapping("/getList/{organizeId}")
    public ActionResult<List<PositionVo>> getListByOrganizeId(@PathVariable("organizeId") String organizeId) {
        List<PositionEntity> list = positionService.getListByOrganizeId(organizeId);
        List<PositionVo> jsonToList = JsonUtil.getJsonToList(list, PositionVo.class);
        return ActionResult.success(jsonToList);
    }

    /**
     * 获取岗位管理信息
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("获取岗位管理信息")
    @GetMapping("/{id}")
    public ActionResult<PositionInfoVO> getInfo(@PathVariable("id") String id) throws DataException {
        PositionEntity entity = positionService.getInfo(id);
        PositionInfoVO vo = JsonUtilEx.getJsonToBeanEx(entity, PositionInfoVO.class);
        String organizeId = entity.getOrganizeId();
        OrganizeEntity organizeEntity = organizeService.getInfo(organizeId);
        vo.setOrganizeIdTree(StringUtil.isNotEmpty(organizeEntity.getOrganizeIdTree()) ? Arrays.asList(organizeEntity.getOrganizeIdTree().split(",")) : new ArrayList<>());
        return ActionResult.success(vo);
    }


    /**
     * 新建岗位管理
     *
     * @param positionCrForm 实体对象
     * @return
     */
    @PositionPermission
    @ApiOperation("新建岗位管理")
    @PostMapping
    public ActionResult create(@RequestBody @Valid PositionCrForm positionCrForm) {
        PositionEntity entity = JsonUtil.getJsonToBean(positionCrForm, PositionEntity.class);
        if (positionService.isExistByFullName(entity, false)) {
            return ActionResult.fail("岗位名称不能重复");
        }
        if (positionService.isExistByEnCode(entity, false)) {
            return ActionResult.fail("岗位编码不能重复");
        }
        // 设置岗位id
        entity.setId(RandomUtil.uuId());
        createOrganizeRoleRelation(entity.getOrganizeId(), entity.getId());
        positionService.create(entity);
        return ActionResult.success(MsgCode.SU001.get());
    }

    /**
     * 更新岗位管理
     *
     * @param id             主键值
     * @param positionUpForm 实体对象
     * @return
     */
    @PositionPermission
    @ApiOperation("更新岗位管理")
    @PostMapping("/Update/{id}")
    public ActionResult update(@PathVariable("id") String id, @RequestBody @Valid PositionUpForm positionUpForm) {
        // 当岗位绑定用户不让其更改
        if (userRelationService.existByObj(PermissionConst.POSITION, id)) {
            if (!positionService.getInfo(id).getOrganizeId().equals(positionUpForm.getOrganizeId())) {
                return ActionResult.fail(MsgCode.FA023.get());
            }
        }
        PositionEntity entity = JsonUtil.getJsonToBean(positionUpForm, PositionEntity.class);
        entity.setId(id);
        if (positionService.isExistByFullName(entity, true)) {
            return ActionResult.fail("岗位名称不能重复");
        }
        if (positionService.isExistByEnCode(entity, true)) {
            return ActionResult.fail("岗位编码不能重复");
        }
        createOrganizeRoleRelation(entity.getOrganizeId(), id);
        boolean flag = positionService.update(id, entity);
        if (flag == false) {
            return ActionResult.fail(MsgCode.FA002.get());
        }
        return ActionResult.success(MsgCode.SU004.get());
    }

    /**
     * 删除岗位管理
     *
     * @param id 主键值
     * @return
     */
    @PositionPermission
    @ApiOperation("删除岗位管理")
    @GetMapping("/Delete/{id}")
    public ActionResult delete(@PathVariable("id") String id) {
        // 当岗位绑定用户不让其更改
        if (userRelationService.existByObj(PermissionConst.POSITION, id)) {
            return ActionResult.fail(MsgCode.FA024.get());
        }
        PositionEntity entity = positionService.getInfo(id);
        if (entity != null) {
            List<UserRelationEntity> userRelList = userRelationService.getListByObjectId(id);
            if (userRelList.size() > 0) {
                return ActionResult.
                        fail("该岗位下有用户");
            }
            for (UserRelationEntity entity1 : userRelList) {
                UserEntity entity2 = userService.getById(entity1.getUserId());
                if (entity2 != null) {
                    String newPositionId = entity2.getPositionId().replace(id, "");
                    if (entity2.getPositionId().contains(id)) {
                        if (newPositionId.length() != 0 && newPositionId.substring(0, 1) == ",") {
                            entity2.setPositionId(newPositionId.substring(1));
                        } else if (newPositionId.length() != 0) {
                            entity2.setPositionId(newPositionId.replace(",,", ","));
                        }
                    }
                }
            }
            userRelationService.deleteAllByObjId(id);

            // 删除岗位与组织之间的关联数据
            QueryWrapper<OrganizeRelationEntity> query = new QueryWrapper<>();
            query.lambda().eq(OrganizeRelationEntity::getObjectType, PermissionConst.POSITION);
            query.lambda().eq(OrganizeRelationEntity::getObjectId, id);
            organizeRelationService.remove(query);

            positionService.delete(entity);
            return ActionResult.success(MsgCode.SU003.get());
        }
        return ActionResult.fail(MsgCode.FA003.get());
    }

    /**
     * 更新菜单状态
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("更新菜单状态")
    @PostMapping("/{id}/Actions/State")
    public ActionResult upState(@PathVariable("id") String id) {
        PositionEntity entity = positionService.getInfo(id);
        if (entity != null) {
            if (entity.getEnabledMark() == null || "1".equals(String.valueOf(entity.getEnabledMark()))) {
                entity.setEnabledMark(0);
            } else {
                entity.setEnabledMark(1);
            }
            positionService.update(id, entity);
            return ActionResult.success(MsgCode.SU004.get());
        }
        return ActionResult.fail("MsgCode.UPDATE_FAIL_NOT_EXISTS");
    }

    /**
     * 通过组织id获取岗位列表
     *
     * @param organizeIds 组织id数组
     * @return 岗位列表
     */
    @ApiOperation("获取岗位列表通过组织id数组")
    @PostMapping("/getListByOrgIds")
    public ActionResult<ListVO<PermissionModel>> getListByOrganizeIds(@RequestBody @Valid Map<String, List<String>> organizeIds) {
        List<PermissionModel> PositionModelAll = new LinkedList<>();
        for (String organizeId : organizeIds.get("organizeIds")) {
            OrganizeEntity info = organizeService.getInfo(organizeId);
            if (info != null) {
                PermissionModel parentModel = new PermissionModel();
                List<PositionEntity> list = positionService.getListByOrganizeId(organizeId);
                List<PermissionModel> positionModels = JsonUtil.getJsonToList(list, PermissionModel.class);
                parentModel.setHasChildren(true);
                parentModel.setFullName(info.getFullName());
                parentModel.setId(info.getId());
                parentModel.setChildren(positionModels);
                PositionModelAll.add(parentModel);
            }
        }
        ListVO vo = new ListVO();
        vo.setList(PositionModelAll);
        return ActionResult.success(vo);
    }

    /**
     * 添加组织角色关联关系
     *
     * @param organizeId 组织id
     * @param positionId 岗位id
     */
    private void createOrganizeRoleRelation(String organizeId, String positionId) {
        // 清除之前的关联关系
        QueryWrapper<OrganizeRelationEntity> query = new QueryWrapper<>();
        query.lambda().eq(OrganizeRelationEntity::getObjectType, PermissionConst.POSITION);
        query.lambda().eq(OrganizeRelationEntity::getObjectId, positionId);
        organizeRelationService.remove(query);
        // 添加与组织的关联关系
        OrganizeRelationEntity organizeRelationEntity = new OrganizeRelationEntity();
        organizeRelationEntity.setId(RandomUtil.uuId());
        organizeRelationEntity.setOrganizeId(organizeId);
        organizeRelationEntity.setObjectType(PermissionConst.POSITION);
        organizeRelationEntity.setObjectId(positionId);
        organizeRelationService.save(organizeRelationEntity);
    }


    @Override
    @GetMapping("/queryInfoById/{id}")
    public PositionEntity queryInfoById(@PathVariable("id") String id) {
        return positionService.getInfo(id);
    }

    @Override
    @PostMapping("/getPositionName")
    public List<PositionEntity> getPositionName(@RequestBody List<String> posiList) {
        return positionService.getPositionName(posiList);
    }

    @Override
    @GetMapping("/getByFullName/{fullName}")
    public PositionEntity getByFullName(@PathVariable("fullName") String fullName) {
        return positionService.getByFullName(fullName);
    }

    @Override
    @GetMapping("/getPosMap")
    public Map<String, Object> getPosMap(@RequestParam("type") String type) {
        return "id-fullName".equals(type) ? positionService.getPosMap() : positionService.getPosEncodeAndName();
    }

    @Override
    @GetMapping("/getList")
    public List<PositionEntity> getList() {
        List<PositionEntity> list = positionService.getList();
        return list;
    }
}
