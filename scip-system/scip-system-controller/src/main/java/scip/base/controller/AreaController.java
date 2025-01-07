package scip.base.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.AreaApi;
import scip.exception.DataException;
import scip.util.JsonUtil;
import scip.util.JsonUtilEx;
import scip.util.StringUtil;
import scip.base.ActionResult;
import scip.base.vo.ListVO;
import scip.base.Page;
import scip.base.model.province.*;
import scip.base.entity.ProvinceEntity;
import scip.base.service.ProvinceService;
import scip.util.treeutil.ListToTreeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 行政区划
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Api(tags = "行政区划", value = "Area")
@RestController
@RequestMapping("/Area")
public class AreaController implements AreaApi {

    @Autowired
    private ProvinceService provinceService;

    /**
     * 列表（异步加载）
     *
     * @return
     */
    @ApiOperation("列表（异步加载）")
    @GetMapping("/{nodeId}")
    public ActionResult list(@PathVariable("nodeId") String nodeId, Page page) {
        List<ProvinceEntity> data = provinceService.getList(nodeId, page);
        List<ProvinceEntity> dataAll = data;
        List<ProvinceEntity> result = JsonUtil.getJsonToList(ListToTreeUtil.treeWhere(data, dataAll), ProvinceEntity.class);
        List<ProvinceListVO> treeList = JsonUtil.getJsonToList(result, ProvinceListVO.class);
        int i = 0;
        for (ProvinceListVO entity : treeList) {
            boolean childNode = provinceService.getList(entity.getId()).size() <= 0;
            ProvinceListVO provinceListVO = JsonUtil.getJsonToBean(entity, ProvinceListVO.class);
            provinceListVO.setIsLeaf(childNode);
            provinceListVO.setHasChildren(!childNode);
            treeList.set(i, provinceListVO);
            i++;
        }
        ListVO<ProvinceListVO> vo = new ListVO<>();
        vo.setList(treeList);
        return ActionResult.success(vo);
    }

    /**
     * 获取行政区划下拉框数据
     *
     * @return
     */
    @ApiOperation("获取行政区划下拉框数据")
    @GetMapping("/{id}/Selector/{ids}")
    public ActionResult selectList(@PathVariable("id") String id, @PathVariable("ids") String ids) {
        List<ProvinceEntity> data = provinceService.getList(id);
        data = data.stream().filter(t -> t.getEnabledMark() == 1).collect(Collectors.toList());
        if (!"0".equals(ids)) {
            //排除子集
            filterData(data, new ArrayList<>(Arrays.asList(new String[]{ids})));
        }
        List<ProvinceSelectListVO> treeList = JsonUtil.getJsonToList(data, ProvinceSelectListVO.class);
        int i = 0;
        for (ProvinceSelectListVO entity : treeList) {
//            boolean childNode = provinceService.getList(entity.getId()).size() <= 0;
            ProvinceSelectListVO provinceListVO = JsonUtil.getJsonToBean(entity, ProvinceSelectListVO.class);
            provinceListVO.setIsLeaf(false);
            treeList.set(i, provinceListVO);
            i++;
        }
        ListVO<ProvinceSelectListVO> vo = new ListVO<>();
        vo.setList(treeList);
        return ActionResult.success(vo);
    }

    /**
     * 递归排除子集
     *
     * @param data
     * @param id
     */
    private void filterData(List<ProvinceEntity> data, List<String> id) {
        List<ProvinceEntity> collect = null;
        //获取子集信息
        for (String ids : id) {
            collect = data.stream().filter(t -> ids.equals(t.getParentId())).collect(Collectors.toList());
            data.removeAll(collect);
        }
        //递归移除子集的子集
        if (collect.size() > 0) {
            filterData(data, collect.stream().map(t -> t.getId()).collect(Collectors.toList()));
        }
    }

    /**
     * 信息
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("获取行政区划信息")
    @GetMapping("/{id}/Info")
    public ActionResult info(@PathVariable("id") String id) throws DataException {
        ProvinceEntity entity = provinceService.getInfo(id);
        ProvinceInfoVO vo = JsonUtilEx.getJsonToBeanEx(entity, ProvinceInfoVO.class);
        if (!"-1".equals(entity.getParentId())) {
            ProvinceEntity parent = provinceService.getInfo(entity.getParentId());
            vo.setParentName(parent.getFullName());
        }
        return ActionResult.success(vo);
    }

    /**
     * 新建
     *
     * @param provinceCrForm 实体对象
     * @return
     */
    @ApiOperation("添加行政区划")
    @PostMapping
    public ActionResult create(@RequestBody @Valid ProvinceCrForm provinceCrForm) {
        ProvinceEntity entity = JsonUtil.getJsonToBean(provinceCrForm, ProvinceEntity.class);
        if (provinceService.isExistByEnCode(provinceCrForm.getEnCode(), entity.getId())) {
            return ActionResult.fail("区域编码不能重复");
        }
        if (StringUtil.isEmpty(provinceCrForm.getParentId())) {
            entity.setParentId("-1");
        }
        if (entity.getParentId().equals("-1")){
            entity.setType("1");
        }else {
            ProvinceEntity info = provinceService.getInfo(provinceCrForm.getParentId());
            int i = Integer.valueOf(info.getType()) + 1;
            entity.setType(String.valueOf(i));
        }
        provinceService.create(entity);
        return ActionResult.success("新建成功");
    }

    /**
     * 更新
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("修改行政区划")
    @PostMapping("/Update/{id}")
    public ActionResult update(@PathVariable("id") String id, @RequestBody @Valid ProvinceUpForm provinceUpForm) {
        ProvinceEntity entity = JsonUtil.getJsonToBean(provinceUpForm, ProvinceEntity.class);
        if (provinceService.isExistByEnCode(provinceUpForm.getEnCode(), id)) {
            return ActionResult.fail("区域编码不能重复");
        }
        boolean flag = provinceService.update(id, entity);
        if (!flag) {
            return ActionResult.fail("更新失败，数据不存在");
        }
        return ActionResult.success("更新成功");
    }

    /**
     * 删除
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("删除")
    @GetMapping("/Delete/{id}")
    public ActionResult delete(@PathVariable("id") String id) {
        if (provinceService.getList(id).size() == 0) {
            ProvinceEntity entity = provinceService.getInfo(id);
            if (entity != null) {
                provinceService.delete(entity);
                return ActionResult.success("删除成功");
            }
            return ActionResult.fail("删除失败，数据不存在");
        } else {
            return ActionResult.fail("删除失败，当前有子节点数据");
        }
    }

    /**
     * 更新行政区划状态
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("更新行政区划状态")
    @PostMapping("/{id}/Actions/State")
    public ActionResult upState(@PathVariable("id") String id) {
        ProvinceEntity entity = provinceService.getInfo(id);
        if (entity.getEnabledMark() == null || "1".equals(String.valueOf(entity.getEnabledMark()))) {
            entity.setEnabledMark(0);
        } else {
            entity.setEnabledMark(1);
        }
        boolean flag = provinceService.update(id, entity);
        if (!flag) {
            return ActionResult.fail("更新失败，数据不存在");
        }
        return ActionResult.success("更新成功");
    }

    /**
     * 行政区划id转名称
     *
     * @param model 二维数组
     * @return ignore
     */
    @ApiOperation("行政区划id转名称")
    @PostMapping("/GetAreaByIds")
    public ActionResult getAreaByIds(@RequestBody AreaModel model) {
        // 返回给前端的list
        List<List<String>> list = new LinkedList<>();
        for (List<String> idList : model.getIdsList()) {
            List<ProvinceEntity> proList = provinceService.getProList(idList);
            List<String> collect = proList.stream().map(ProvinceEntity::getFullName).collect(Collectors.toList());
            list.add(collect);
        }
        return ActionResult.success(list);
    }

    /**
     * 获取行政区划列表
     * @param id
     * @return
     */
    @Override
    @GetMapping("/getList/{id}")
    public List<ProvinceEntity> getList(@PathVariable("id") String id) {
        List<ProvinceEntity> list = provinceService.getList(id);
        return list;
    }

    @Override
    @PostMapping("/getByIdList")
    public List<ProvinceEntity> getByIdList(@RequestBody List<String> ids) {
        List<ProvinceEntity> proList = provinceService.getProList(ids);
        return proList;
    }

    @Override
    @GetMapping("/getAllProList")
    public List<ProvinceEntity> getAllProList() {
        List<ProvinceEntity> proList = provinceService.getAllProList();
        return proList;
    }

    @Override
    public List<ProvinceEntity> getProListBytype(String type) {
        return provinceService.getProListBytype(type);
    }

    @Override
    @PostMapping("/getProvinceByParent")
    public ProvinceEntity getProListBytype(@RequestParam("id") String id,@RequestBody List<String> parentIds){
        return provinceService.getInfo(id,parentIds);
    }


}
