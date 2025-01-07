package scip.base.controller;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import scip.base.ActionResult;
import scip.base.SysConfigApi;
import scip.base.entity.EmailConfigEntity;
import scip.base.entity.InterfaceOauthEntity;
import scip.base.entity.SysConfigEntity;
import scip.base.model.synthirdinfo.DingTalkModel;
import scip.base.model.synthirdinfo.QyWebChatModel;
import scip.base.model.systemconfig.EmailTestForm;
import scip.base.model.systemconfig.SysConfigModel;
import scip.base.service.CheckLoginService;
import scip.base.service.InterfaceOauthService;
import scip.base.service.SysconfigService;
import scip.config.ConfigValueUtil;
import scip.constant.MsgCode;
import scip.intercept.IgnoreTenant;
import scip.model.BaseSystemInfo;
import scip.permission.UserApi;
import scip.permission.model.user.UserAdminVO;
import scip.permission.model.user.UserUpAdminForm;
import scip.util.JsonUtil;
import scip.util.NoDataSourceBind;
import scip.util.RandomUtil;
import scip.util.UserProvider;
import scip.util.data.DataSourceContextHolder;
import scip.util.third.DingTalkUtil;
import scip.util.third.QyWebChatUtil;
import scip.util.wxutil.HttpUtil;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统配置
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 */
@Api(tags = "系统配置", value = "SysConfig")
@RestController
@RequestMapping("/SysConfig")
public class SysConfigController implements SysConfigApi {

    @Autowired
    private SysconfigService sysconfigService;
    @Autowired
    private CheckLoginService checkLoginService;
    @Autowired
    private ConfigValueUtil configValueUtil;

    @Autowired
    private UserApi userApi;
    @Autowired
    private UserProvider userProvider;
    @Autowired
    private InterfaceOauthService interfaceOauthService;
    /**
     * 列表
     *
     * @return
     */
    @ApiOperation("列表")
    @GetMapping
    public ActionResult list() {
        List<SysConfigEntity> list = sysconfigService.getList("SysConfig");
        HashMap<String, String> map = new HashMap<>();
        for (SysConfigEntity sys : list) {
            map.put(sys.getFkey(), sys.getValue());
        }
        SysConfigModel sysConfigModel = JsonUtil.getJsonToBean(map, SysConfigModel.class);
        return ActionResult.success(sysConfigModel);
    }

    /**
     * 保存设置
     *
     * @return
     */
    @ApiOperation("更新系统配置")
    @PostMapping("/Update")
    public ActionResult save(@RequestBody SysConfigModel sysConfigModel) {
        List<SysConfigEntity> entitys = new ArrayList<>();
        Map<String, Object> map = JsonUtil.entityToMap(sysConfigModel);
        map.put("isLog", "1");
        map.put("sysTheme", "1");
        map.put("pageSize", "30");
        map.put("lastLoginTime", 1);
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            SysConfigEntity entity = new SysConfigEntity();
            entity.setId(RandomUtil.uuId());
            entity.setFkey(entry.getKey());
            entity.setValue(String.valueOf(entry.getValue()));
            entitys.add(entity);
        }
        sysconfigService.save(entitys);
        return ActionResult.success("操作成功");
    }

    /**
     * 获取BaseSystemInfo
     *
     * @return
     */
    @Override
    @NoDataSourceBind
    @IgnoreTenant
    @GetMapping("/getInfo")
    public BaseSystemInfo getSysInfo(@RequestParam("tenantId") String tenantId, @RequestParam(value = "dbName", required = false) String dbName, @RequestParam("isAssign") boolean isAssign) {
        //判断是否为多租户
        if (configValueUtil.isMultiTenancy()) {
            DataSourceContextHolder.setDatasource(tenantId, dbName, isAssign);
            return sysconfigService.getSysInfoForLocal(tenantId);
        }
        //判断平台类型
        String platformType = configValueUtil.getPlatformType();
        if ("LOCAL".equals(platformType)) {
            return sysconfigService.getSysInfoForLocal(tenantId);
        } else if ("CLOUD".equals(platformType)) {
            return sysconfigService.getSysInfoForCloud();
        }
        return null;
    }

    @Override
//    @IgnoreTenant
    @GetMapping("/getSysConfigInfo")
    public BaseSystemInfo getSysConfigInfo() {
        //判断平台类型
        String platformType = configValueUtil.getPlatformType();
        BaseSystemInfo sysInfo = new BaseSystemInfo();
        if ("LOCAL".equals(platformType)) {
            sysInfo = sysconfigService.getSysInfoForLocal(null);
        } else if ("CLOUD".equals(platformType)) {
            sysInfo = sysconfigService.getSysInfoForCloud();
        }
        return sysInfo;
    }

    @Override
    @NoDataSourceBind
    @GetMapping("/getSysConfigInfoByType")
    public List<SysConfigEntity> getSysConfigInfoByType(@RequestParam("type") String type, @RequestParam("tenantId") String tenantId, @RequestParam("dbName") String dbName, @RequestParam("isAssign") boolean isAssign) {
        //判断是否为多租户
        if (configValueUtil.isMultiTenancy()) {
            DataSourceContextHolder.setDatasource(tenantId, dbName, isAssign);
        }
        return sysconfigService.getList(type);
    }

    /**
     * 邮箱账户密码验证
     *
     * @return
     */
    @ApiOperation("邮箱连接测试")
    @PostMapping("/Email/Test")
    public ActionResult checkLogin(@RequestBody EmailTestForm emailTestForm) {
        EmailConfigEntity entity = JsonUtil.getJsonToBean(emailTestForm, EmailConfigEntity.class);
        entity.setEmailSsl(Integer.valueOf(emailTestForm.getSsl()));
        String result = checkLoginService.checkLogin(entity);
        if ("true".equals(result)) {
            return ActionResult.success("验证成功");
        } else {
            return ActionResult.fail(result);
        }
    }


    //=====================================测试企业微信、钉钉的连接=====================================

    /**
     * 测试企业微信配置的连接功能
     *
     * @param qyWebChatModel
     * @param type           0-发送消息,1-同步组织
     * @return
     */
    @ApiOperation("测试企业微信配置的连接")
    @PostMapping("{type}/testQyWebChatConnect")
    public ActionResult testQyWebChatConnect(@PathVariable("type") String type, @RequestBody @Valid QyWebChatModel qyWebChatModel) {
        JSONObject retMsg = new JSONObject();
        // 测试发送消息、组织同步的连接
        String corpId = qyWebChatModel.getQyhCorpId();
        String agentSecret = qyWebChatModel.getQyhAgentSecret();
        String corpSecret = qyWebChatModel.getQyhCorpSecret();
        // 测试发送消息的连接
        if ("0".equals(type)) {
            retMsg = QyWebChatUtil.getAccessToken(corpId, agentSecret);
            if (HttpUtil.isWxError(retMsg)) {
                return ActionResult.fail("测试发送消息的连接失败：" + retMsg.getString("errmsg"));
            }
            return ActionResult.success("测试发送消息连接成功");
        } else if ("1".equals(type)) {
            retMsg = QyWebChatUtil.getAccessToken(corpId, corpSecret);
            if (HttpUtil.isWxError(retMsg)) {
                return ActionResult.fail("测试组织同步的连接失败：" + retMsg.getString("errmsg"));
            }
            return ActionResult.success("测试组织同步连接成功");
        }
        return ActionResult.fail("测试连接类型错误");
    }

    /**
     * 测试钉钉配置的连接功能
     *
     * @param dingTalkModel
     * @return
     */
    @ApiOperation("测试钉钉配置的连接")
    @PostMapping("/testDingTalkConnect")
    public ActionResult testDingTalkConnect(@RequestBody @Valid DingTalkModel dingTalkModel) {
        JSONObject retMsg = new JSONObject();
        // 测试钉钉配置的连接
        String appKey = dingTalkModel.getDingSynAppKey();
        String appSecret = dingTalkModel.getDingSynAppSecret();
        String agentId = dingTalkModel.getDingAgentId();
        // 测试钉钉的连接
        retMsg = DingTalkUtil.getAccessToken(appKey, appSecret);
        if (!retMsg.getBoolean("code")) {
            return ActionResult.fail("测试钉钉连接失败：" + retMsg.getString("error"));
        }

        return ActionResult.success("测试钉钉连接成功");
    }

    @ApiOperation("获取管理员集合")
    @GetMapping("/getAdminList")
    public ActionResult<List<UserAdminVO>> getAdminList() {
        List<UserAdminVO> admins = JsonUtil.getJsonToList(userApi.getAdminList(), UserAdminVO.class);
        return ActionResult.success(admins);
    }

    @ApiOperation("获取管理员集合")
    @PostMapping("/setAdminList")
    public ActionResult<String> setAdminList(@RequestBody UserUpAdminForm userUpAdminForm) {
        userApi.setAdminListByIds(userUpAdminForm.getAdminIds());
        return ActionResult.success(MsgCode.SU004.get());
    }

    @GetMapping("/getListByIds")
    @IgnoreTenant
    public List<InterfaceOauthEntity> getListByIds(){

        return interfaceOauthService.getListByIds();
    }

}
