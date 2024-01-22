package scip.base.controller;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import scip.base.ActionResult;
import scip.base.DictionaryTyepApi;
import scip.base.entity.DictionaryTypeEntity;
import scip.base.model.column.ColumnModel;
import scip.base.model.dictionarytype.*;
import scip.base.service.DictionaryTypeService;
import scip.base.vo.ListVO;
import scip.exception.DataException;
import scip.util.JsonUtil;
import scip.util.treeutil.SumTree;
import scip.util.treeutil.TreeDotUtils;

import javax.validation.Valid;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 字典分类
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Api(tags = "租户数据字典分类", value = "TenantDictionaryType")
@RestController
@RequestMapping("/TenantDictionaryType")
public class TenantDictionaryTypeController implements DictionaryTyepApi {

    @Autowired
    private DictionaryTypeService dictionaryTypeService;

    /**
     * 获取字典分类
     *
     * @return
     */
    @ApiOperation("获取字典分类")
    @GetMapping
    public ActionResult treeView() {
        List<DictionaryTypeEntity> data = dictionaryTypeService.getAllList();

//        List<DictionaryTypeEntity> templateList = Optional.ofNullable(data).orElse(new ArrayList<>()).stream().filter(a->a.getTenantId()==null).collect(Collectors.toList());
//        List<DictionaryTypeEntity> tenantList = Optional.ofNullable(data).orElse(new ArrayList<>()).stream().filter(a->a.getTenantId()!=null).collect(Collectors.toList());
//        Map<String,DictionaryTypeEntity> modelMap = tenantList.stream().collect(Collectors.toMap(DictionaryTypeEntity::getTemplateId, DictionaryTypeEntity->DictionaryTypeEntity));
//        List<String> ids = new ArrayList<>();
//        List<DictionaryTypeModel> voListVO = JsonUtil.getJsonToList(templateList, DictionaryTypeModel.class);
//        List<SumTree<DictionaryTypeModel>> sumTrees = TreeDotUtils.convertListToTreeDot(voListVO);
//        List<DictionaryTypeListVO> list = JsonUtil.getJsonToList(sumTrees, DictionaryTypeListVO.class);
//        List<DictionaryTypeListVO> listVo = new LinkedList<>();
//        for (DictionaryTypeListVO dictionaryTypeListVO : list) {
//            DictionaryTypeEntity model = modelMap.get(dictionaryTypeListVO.getId());
//            dictionaryTypeListVO.setItemId(model!=null?model.getId():null);
//            dictionaryTypeListVO.setFullName(dictionaryTypeListVO.getFullName());
//            dictionaryTypeListVO.setNewFullName((model!=null?model.getFullName():null));
//            if (model!=null){
//                ids.add(dictionaryTypeListVO.getId());
//            }
//            if ("-1".equals(dictionaryTypeListVO.getParentId())) {
//                listVo.add(dictionaryTypeListVO);
//            }
//        }
//        List<String> moduleModeId = listVo.stream().map(t -> t.getId()).collect(Collectors.toList());
//        ListVO<DictionaryTypeListVO> vo = new ListVO<>();
//        DictonaryTypeReturnVO dictonaryTypeReturnVO = new DictonaryTypeReturnVO();
//        dictonaryTypeReturnVO.setList(listVo);
//        dictonaryTypeReturnVO.setIds(ids);
//        dictonaryTypeReturnVO.setAll(moduleModeId);

        QueryWrapper<DictionaryTypeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().orderByAsc(DictionaryTypeEntity::getSortCode)
                .orderByDesc(DictionaryTypeEntity::getCreatorTime);

        List list = dictionaryTypeService.list(queryWrapper);
        return ActionResult.success(data);
    }


    /**
     * 获取字典分类
     *
     * @return
     */
    @ApiOperation("获取所有字典分类下拉框列表")
    @GetMapping("/Selector/{id}")
    public ActionResult selectorTreeView(@PathVariable("id") String id) {
        List<DictionaryTypeEntity> data = dictionaryTypeService.getList();
        if (!"0".equals(id)) {
            data.remove(dictionaryTypeService.getInfo(id));
        }
        List<DictionaryTypeSelectModel> voListVO = JsonUtil.getJsonToList(data, DictionaryTypeSelectModel.class);
        List<SumTree<DictionaryTypeSelectModel>> sumTrees = TreeDotUtils.convertListToTreeDotFilter(voListVO);
        List<DictionaryTypeSelectVO> list = JsonUtil.getJsonToList(sumTrees, DictionaryTypeSelectVO.class);
        List<DictionaryTypeSelectVO> listVo = new LinkedList<>();
        for (DictionaryTypeSelectVO dictionaryTypeListVO : list) {
            if ("-1".equals(dictionaryTypeListVO.getParentId())) {
                listVo.add(dictionaryTypeListVO);
            }
        }
        ListVO<DictionaryTypeSelectVO> vo = new ListVO<>();
        vo.setList(listVo);
        return ActionResult.success(vo);
    }

    /**
     * 获取字典分类信息
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("获取字典分类信息")
    @GetMapping("/{id}")
    public ActionResult info(@PathVariable("id") String id) throws DataException {
        DictionaryTypeEntity entity = dictionaryTypeService.getInfo(id);
        DictionaryTypeInfoVO vo = JsonUtil.getJsonToBeanEx(entity, DictionaryTypeInfoVO.class);
        return ActionResult.success(vo);
    }

    /**
     * 添加字典分类
     *
     * @param dictionaryTypeCrForm 实体对象
     * @return
     */
    @ApiOperation("添加字典分类")
    @PostMapping
    public ActionResult create(@RequestBody @Valid DictionaryTypeCrForm dictionaryTypeCrForm) {
        DictionaryTypeEntity entity = JsonUtil.getJsonToBean(dictionaryTypeCrForm, DictionaryTypeEntity.class);
        entity.setParentId(entity.getParentId());
        if (dictionaryTypeService.isExistByFullName(entity.getFullName(), entity.getId())) {
            return ActionResult.fail("名称不能重复");
        }
        if (dictionaryTypeService.isExistByEnCode(entity.getEnCode(), entity.getId())) {
            return ActionResult.fail("编码不能重复");
        }
        dictionaryTypeService.create(entity);
        return ActionResult.success("新建成功");
    }

    /**
     * 修改字典分类
     *
     * @param dictionaryTypeUpForm 实体对象
     * @param id                   主键值
     * @return
     */
    @ApiOperation("修改字典分类")
    @PutMapping("/{id}")
    public ActionResult update(@PathVariable("id") String id, @RequestBody @Valid DictionaryTypeUpForm dictionaryTypeUpForm) {
        DictionaryTypeEntity entity = JsonUtil.getJsonToBean(dictionaryTypeUpForm, DictionaryTypeEntity.class);
        if (dictionaryTypeService.isExistByFullName(entity.getFullName(), id)) {
            return ActionResult.fail("名称不能重复");
        }
        if (dictionaryTypeService.isExistByEnCode(entity.getEnCode(), id)) {
            return ActionResult.fail("编码不能重复");
        }
        boolean flag = dictionaryTypeService.update(id, entity);
        if (flag == false) {
            return ActionResult.success("更新失败，数据不存在");
        }
        return ActionResult.success("更新成功");
    }

    /**
     * 删除字典分类
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("删除字典分类")
    @DeleteMapping("/{id}")
    public ActionResult delete(@PathVariable("id") String id) {
        DictionaryTypeEntity entity = dictionaryTypeService.getInfo(id);
        if (entity != null) {
            boolean isOk = dictionaryTypeService.delete(entity);
            if (isOk) {
                return ActionResult.success("删除成功");
            } else {
                return ActionResult.fail("字典类型下面有字典值禁止删除");
            }
        }
        return ActionResult.fail("删除失败，数据不存在");
    }

}
