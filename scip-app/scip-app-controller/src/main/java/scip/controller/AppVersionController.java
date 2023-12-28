package scip.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.ActionResult;
import scip.base.SysConfigApi;
import scip.model.BaseSystemInfo;
import scip.util.NoDataSourceBind;
import org.apache.commons.collections4.map.HashedMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 获取AppVersion
 *
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Api(tags = "获取APP版本号", value = "AppVersion")
@RestController
@RequestMapping
public class AppVersionController {

    @Autowired
    private SysConfigApi sysConfigApi;

    /**
     * 判断是否需要验证码
     *
     * @return
     */
    @NoDataSourceBind
    @ApiOperation("判断是否需要验证码")
    @GetMapping("/Version")
    public ActionResult getAppVersion() {
        BaseSystemInfo sysConfigInfo = sysConfigApi.getSysConfigInfo();
        String sysVersion = "";
        Map<String, String> map = new HashedMap<>();
        if (sysConfigInfo != null) {
            sysVersion = sysConfigInfo.getSysVersion();
        }
        map.put("sysVersion", sysVersion);
        return ActionResult.success(map);
    }
}
