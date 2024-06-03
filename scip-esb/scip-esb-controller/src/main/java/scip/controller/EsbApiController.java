package scip.controller;


import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import scip.base.ActionResult;
import scip.service.EsbApiService;
import scip.vo.HawtioRouteMessageVO;

import javax.annotation.Resource;

/**
 * exb-api
 * 版本： V3.0.0
 * 版权： 上海建科(https://www.scipsoft.com)
 * 作者： scip
 * 日期： 2020-12-31
 * <p>
 *
 * @author ly
 */
@RestController
@Api(value = "esb-api", tags = "esb-api")
@RequestMapping("/api/esb/apisix")
public class EsbApiController {

    @Resource
    private EsbApiService esbApiService;

    /**
     * 创建路由 如果发布则设置状态即可 单个API路由
     *
     * @param interfaceId api接口路由ID
     * @return
     */
    @ApiOperation("创建/更新路由")
    @GetMapping("/publish/{interfaceId}")
    public ActionResult publish(@PathVariable String interfaceId) throws Exception {
        esbApiService.apiSixUpdate(interfaceId);
        return ActionResult.success(interfaceId);
    }

    /**
     * 停止/启动 单个路由配置 status：0 停止 1 启动
     *
     * @param interfaceId 路由接口请求ID
     * @param status
     * @return
     * @throws Exception
     */
    @ApiOperation("停止单个路由配置")
    @PutMapping("/admin/routes/{interfaceId}")
    public ActionResult put(@PathVariable String interfaceId, @RequestParam("status") Integer status) throws Exception {
        esbApiService.put(interfaceId, "startOrStop", status);
        return ActionResult.success(interfaceId);
    }

    /**
     * 删除单个路由配置
     *
     * @param interfaceId 路由接口请求ID
     * @return
     * @throws Exception
     */
    @ApiOperation("删除单个路由配置")
    @DeleteMapping("/admin/routes/{interfaceId}")
    public ActionResult delete(@PathVariable String interfaceId) throws Exception {
        esbApiService.put(interfaceId, "delete", null);
        return ActionResult.success(interfaceId);
    }

    @ApiOperation("test")
    @PostMapping("/test")
    public ActionResult messagePage(@RequestBody HawtioRouteMessageVO hawtioRouteMessageVO) throws Exception {
        return ActionResult.success(hawtioRouteMessageVO);
    }

}
