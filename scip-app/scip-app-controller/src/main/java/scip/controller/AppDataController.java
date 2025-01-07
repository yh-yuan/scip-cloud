package scip.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.app.AppApi;
import scip.base.ActionResult;
import scip.base.vo.ListVO;
import scip.base.vo.PaginationVO;
import scip.engine.model.flowengine.FlowPagination;
import scip.entity.AppDataEntity;
import scip.model.AppDataCrForm;
import scip.model.AppDataListAllVO;
import scip.model.AppDataListVO;
import scip.model.AppFlowListAllVO;
import scip.service.AppDataService;
import scip.util.JsonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import scip.util.StringUtil;

import javax.validation.Valid;
import java.util.List;

/**
 * app常用数据
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Api(tags = "app常用数据", value = "data")
@RestController
@RequestMapping("/Data")
public class AppDataController implements AppApi {

    @Autowired
    private AppDataService appDataService;

    /**
     * 常用数据
     *
     * @return
     */
    @ApiOperation("常用数据")
    @GetMapping
    public ActionResult list(String type) {
        List<AppDataEntity> list = appDataService.getList(type);
        List<AppDataListVO> data = JsonUtil.getJsonToList(list, AppDataListVO.class);
        ListVO listVO = new ListVO();
        listVO.setList(data);
        return ActionResult.success(listVO);
    }

    /**
     * 新建
     *
     * @param appDataCrForm dto实体
     * @return
     */
    @PostMapping
    @ApiOperation("新建")
    public ActionResult create(@RequestBody @Valid AppDataCrForm appDataCrForm) {
        AppDataEntity entity = JsonUtil.getJsonToBean(appDataCrForm, AppDataEntity.class);
        if(StringUtil.isEmpty(appDataCrForm.getSystemId())) {
            appDataCrForm.setSystemId("554944734133505861");
        }
        if (appDataService.isExistByObjectId(entity.getObjectId(),appDataCrForm.getSystemId())) {
            return ActionResult.fail("常用数据已存在");
        }
        appDataService.create(entity);
        return ActionResult.success("创建成功");
    }

    /**
     * 删除
     *
     * @param objectId 对象主键
     * @return
     */
    @ApiOperation("删除")
    @GetMapping("/{objectId}")
    public ActionResult create(@PathVariable("objectId") String objectId) {
        AppDataEntity entity = appDataService.getInfo(objectId);
        if (entity != null) {
            appDataService.delete(entity);
            return ActionResult.success("删除成功");
        }
        return ActionResult.fail("删除失败，数据不存在");
    }

    /**
     * 所有流程
     *
     * @return
     */
    @ApiOperation("所有流程")
    @GetMapping("/getFlowList")
    public ActionResult getFlowList(FlowPagination pagination) {
        List<AppFlowListAllVO> list = appDataService.getFlowList(pagination);
        PaginationVO paginationVO = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
        return ActionResult.page(list, paginationVO);
    }

    /**
     * 所有应用
     *
     * @return
     */
    @ApiOperation("所有应用")
    @GetMapping("/getDataList")
    public ActionResult getAllList() throws Exception {
        List<AppDataListAllVO> result = appDataService.getDataList("2");
        ListVO listVO = new ListVO();
        listVO.setList(result);
        return ActionResult.success(listVO);
    }

    /**
     * 删除app常用数据
     *
     * @return
     */
    @Override
    @GetMapping("/deleObject/{id}")
    public void deleObject(@PathVariable("id") String id){
        appDataService.delete(id);
    }

    @Override
    @GetMapping("/getInfo")
    public AppDataEntity getData(@RequestParam("id") String id) {
        return appDataService.getInfo(id);
    }

    /**
     * 修改常用菜单
     *
     * @return
     */
    @Override
    @PostMapping("/updateData")
    public void updateData(@RequestBody AppDataEntity appDataEntity) {
        appDataService.updateById(appDataEntity);
    }
}
