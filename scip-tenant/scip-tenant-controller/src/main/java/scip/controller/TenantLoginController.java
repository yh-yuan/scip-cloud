package scip.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.TenantAccountEntity;
import scip.base.ActionResult;
import scip.model.login.LoginForm;
import scip.model.login.LoginVO;
import scip.service.TenantAccountService;
import scip.util.JsonUtil;
import scip.util.Md5Util;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 登录控制器
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Api(tags = "登陆数据", value = "oauth")
@Slf4j
@RestController
@RequestMapping
public class TenantLoginController {

    @Autowired
    private TenantAccountService tenantAccountService;


    @ApiOperation("登陆")
    @PostMapping(value = "/login")
    public ActionResult<LoginVO> login(@RequestBody Map<String, String> parameters) {
        LoginForm loginForm = JsonUtil.getJsonToBean(parameters, LoginForm.class);

        String possWordMd5 = Md5Util.getStringMd5((loginForm.getPassword().toLowerCase()));

        TenantAccountEntity tenantAccountEntity = tenantAccountService.getInfoByAccount(loginForm.getAccount());
        if (tenantAccountEntity == null) {
            return ActionResult.fail("账号不存在");
        }
        if (tenantAccountEntity.getEnabledmark() == 0) {
            return ActionResult.fail("账号不可登录");
        }
        if (!tenantAccountEntity.getPassword().toLowerCase().equals(possWordMd5)) {
            return ActionResult.fail("密码错误");
        }

        LoginVO loginVO = new LoginVO();
        loginVO.setToken(tenantAccountEntity.getId());
        loginVO.setAccount(tenantAccountEntity.getAccount());
        loginVO.setRealName(tenantAccountEntity.getRealname());
        return ActionResult.success(loginVO);
    }

    /**
     * 登录注销
     *
     * @return
     */
    @ApiOperation("退出")
    @GetMapping("/logout")
    public ActionResult logout() {
        return ActionResult.success("注销成功");
    }


}
