package scip.message.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.util.AuthUtil;
import scip.base.ActionResult;
import scip.config.ConfigValueUtil;
import scip.config.ScipOauthConfig;
import scip.consts.DeviceType;
import scip.database.util.TenantDataSourceUtil;
import scip.exception.LoginException;
import scip.message.entity.ShortLinkEntity;
import scip.message.service.ShortLinkService;
import scip.permission.UserApi;
import scip.util.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Slf4j
@RestController
@Api(tags = "短链接跳转", value = "message")
@RequestMapping("/api/message/ShortLink")
public class ShortLinkController {
    @Autowired
    private UserProvider userProvider;
    @Autowired
    private UserApi userApi;
    @Autowired
    private ShortLinkService shortLinkService;
    @Autowired
    private ConfigValueUtil configValueUtil;
    @Autowired
    private ScipOauthConfig scipOauthConfig;
    @Autowired
    protected AuthUtil authUtil;



    /**
     * 消息发送配置弹窗列表
     *
     *
     * @return
     */
    @NoDataSourceBind
    @ApiOperation("根据短链接获取实际链接地址")
    @GetMapping(value = {"/{shortLink}/{tenant}","/{shortLink}"})
    public ActionResult getShortUrl(@PathVariable("shortLink") String shortLink,@PathVariable(value = "tenant" , required = false) String tenant,HttpServletResponse response) throws LoginException, IOException {
        if (configValueUtil.isMultiTenancy()) {
            if (StringUtil.isNotEmpty(tenant)) {
                //切换成租户库
                TenantDataSourceUtil.switchTenant(tenant);
            } else {
                return ActionResult.fail("缺少租户信息");
            }
        }
        String link = new String();
        ShortLinkEntity entity = shortLinkService.getInfoByLink(shortLink);
        DeviceType type = UserProvider.getDeviceForAgent();
        if (entity != null) {
//            String encode = "";
            String token = authUtil.loginTempUser(entity.getUserId(), tenant);
            if (StringUtil.isEmpty(token)) {
                return ActionResult.fail("获取token失败");
            }
//            if(StringUtil.isNotEmpty(entity.getShortLink())) {
//                String bodyText = entity.getBodyText();
//                Map<String, Object> map = new HashMap<>();
//                map = JsonUtil.stringToMap(bodyText);
//                map.put("token", token);
//                bodyText = map.toString();
//                byte[] bytes = bodyText.getBytes(StandardCharsets.UTF_8);
//                encode = Base64.getEncoder().encodeToString(bytes);
//            }
            if (entity.getIsUsed() == 1) {
                if (entity.getClickNum() < entity.getUnableNum() && entity.getUnableTime().after(DateUtil.getNowDate())) {
                    if (DeviceType.PC.equals(type)) {
                        link = entity.getRealPcLink() + "&token=" + token;
                        entity.setClickNum(entity.getClickNum()+1);
                        shortLinkService.updateById(entity);
                    } else {
                        link = entity.getRealAppLink() + "&token=" + token;
                        entity.setClickNum(entity.getClickNum()+1);
                        shortLinkService.updateById(entity);
                    }
                } else {
                    return ActionResult.fail("链接已失效");
                }
            } else {
                if (entity.getUnableTime().after(DateUtil.getNowDate())) {
                    if (DeviceType.PC.equals(type)) {
                        link = entity.getRealPcLink() + "&token=" + token;
                        entity.setClickNum(entity.getClickNum()+1);
                        shortLinkService.updateById(entity);
                    } else {
                        link = entity.getRealAppLink() + "&token=" + token;
                        entity.setClickNum(entity.getClickNum()+1);
                        shortLinkService.updateById(entity);
                    }
                } else {
                    return ActionResult.fail("链接已失效");
                }
            }

        } else {
            return ActionResult.fail("无效链接");
        }
        response.sendRedirect(link);
        return ActionResult.success("");
    }

}
