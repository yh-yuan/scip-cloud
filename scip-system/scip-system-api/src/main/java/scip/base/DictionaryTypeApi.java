package scip.base;

import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
import scip.base.entity.DictionaryTypeEntity;
import scip.base.fallback.DictionaryTypeApiFallback;
import scip.base.model.dictionarytype.*;
import scip.base.model.util.DictionaryDataVO;
import scip.exception.DataException;
import scip.utils.FeignName;

import javax.validation.Valid;
import java.util.List;

/**
 * 调用系统菜单Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.SYSTEM_SERVER_NAME , fallback = DictionaryTypeApiFallback.class, path = "/DictionaryType")
public interface DictionaryTypeApi {


    @GetMapping
    ActionResult treeView();


    /**
     * 获取字典分类
     *
     * @return
     */
    @GetMapping("/Selector/{id}")
    ActionResult selectorTreeView(@PathVariable("id") String id);

    /**
     * 获取字典分类信息
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("获取字典分类信息")
    @GetMapping("/{id}")
    ActionResult info(@PathVariable("id") String id) throws DataException ;

    /**
     * 添加字典分类
     *
     * @param dictionaryTypeCrForm 实体对象
     * @return
     */
    @ApiOperation("添加字典分类")
    @PostMapping
    ActionResult create(@RequestBody @Valid DictionaryTypeCrForm dictionaryTypeCrForm);


    /**
     * 修改字典分类
     *
     * @param dictionaryTypeUpForm 实体对象
     * @param id                   主键值
     * @return
     */
    @ApiOperation("修改字典分类")
    @PostMapping("/Update/{id}")
    ActionResult update(@PathVariable("id") String id, @RequestBody @Valid DictionaryTypeUpForm dictionaryTypeUpForm);


    /**
     * 删除字典分类
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("删除字典分类")
    @GetMapping("/Delete/{id}")
     ActionResult delete(@PathVariable("id") String id);


    /**
     * 查询typeIDs
     * @return
     */
    @ApiOperation("查询typeIDs")
    @PostMapping("/selectByCodes")
    @ResponseBody
    List<DictionaryTypeEntity> selectByCodes(@RequestBody DictionaryDataVO dictionaryDataVO);


    @GetMapping("/selectByParentId/{parentId}")
    @ResponseBody
    List<DictionaryTypeEntity> selectByParentId(@PathVariable("parentId") String parentId);
}
