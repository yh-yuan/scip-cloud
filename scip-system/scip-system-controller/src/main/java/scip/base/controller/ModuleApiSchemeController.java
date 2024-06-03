package scip.base.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import scip.base.ActionResult;
import scip.base.entity.BaseApiEntity;
import scip.base.entity.VisualdevReleaseEntity;
import scip.base.model.baseApi.vo.PaginationModuleApiVO;
import scip.base.model.module.MenuListVO;
import scip.base.service.BaseApiService;
import scip.base.service.VisualdevReleaseService;
import scip.base.vo.ListVO;
import scip.base.vo.PaginationVO;
import scip.util.JsonUtil;

import java.util.List;
import java.util.Map;

@Api(tags = "接口管理", value = "api")
@RestController
@RequestMapping("/ModuleApi")
public class ModuleApiSchemeController {
    @Autowired
    private BaseApiService moduleApiService;


    /**
     * 获取接口列表
     *
     * @param pagination
     * @return
     */
    @ApiOperation("获取接口列表")
    @PostMapping("/ModuleApiList")
    public ActionResult list(@RequestBody  PaginationModuleApiVO pagination) {
        List<Map<String, Object>>  realList = moduleApiService.getList(pagination);

        PaginationVO paginationVO = JsonUtil.getJsonToBean(pagination, PaginationVO.class);

        return ActionResult.page(realList, paginationVO);
    }
}
