package scip.base.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.ActionResult;
import scip.base.model.monitor.MonitorListVO;
import scip.util.JsonUtil;
import scip.base.util.MonitorUtil;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * 系统监控
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Api(tags = "系统监控", value = "Monitor")
@RestController
@RequestMapping("/Monitor")
public class MonitorController {

    /**
     * 系统监控
     *
     * @return
     */
    @ApiOperation("系统监控")
    @GetMapping
    public ActionResult list() {
        MonitorUtil monitorUtil = new MonitorUtil();
        MonitorListVO vo = JsonUtil.getJsonToBean(monitorUtil, MonitorListVO.class);
        vo.setTime(System.currentTimeMillis());
        return ActionResult.success(vo);
    }
}
