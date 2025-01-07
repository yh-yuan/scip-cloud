package scip.message.controller;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.*;
import scip.base.model.synthirdinfo.DingTalkModel;
import scip.base.model.synthirdinfo.QyWebChatModel;
import scip.message.SentMessageApi;
import scip.message.entity.*;
import scip.message.model.SentFlowMessageModel;
import scip.message.model.SentMessageForm;
import scip.message.service.MessageService;
import scip.message.service.SendConfigTemplateService;
import scip.message.service.SendMessageConfigService;
import scip.util.JsonUtil;
import scip.util.NoDataSourceBind;
import scip.util.StringUtil;
import scip.util.UserProvider;
import scip.util.third.DingTalkUtil;
import scip.util.third.QyWebChatUtil;
import scip.util.wxutil.HttpUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.messaging.Source;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.*;

/**
 * 发送消息模型
 *
 * @版本： V1.0.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2021/4/21 10:28
 */
@Api(tags = "发送消息", value = "MessageAll")
@RestController
@RequestMapping("/MessageAll")
@Slf4j
public class SentMessageController implements SentMessageApi {

    @Autowired
    private UserProvider userProvider;
    @Autowired
    private Source source;
    @Autowired
    private MessageService messageService;
    @Autowired
    private SendMessageConfigService sendMessageConfigService;

    @Autowired
    private SendConfigTemplateService sendConfigTemplateService;


    /**
     * @param sentMessageForm
     * @return
     */
    @Override
    @ApiOperation("发送消息")
    @PostMapping
    public void sendMessage(@RequestBody SentMessageForm sentMessageForm) {
        List<String> toUserIdsList = sentMessageForm.getToUserIds();
        // 模板id
        String templateId = sentMessageForm.getTemplateId();
        // 参数
        Map<String, Object> parameterMap = sentMessageForm.getParameterMap();
        UserInfo userInfo = sentMessageForm.getUserInfo();
        if (userInfo == null) {
            userInfo = userProvider.get();
        }
        boolean flag = true;
        if (!(toUserIdsList != null && toUserIdsList.size() > 0)) {
            log.error("接收人员为空");
            flag = false;
        }
        if (StringUtil.isEmpty(templateId)) {
            log.error("模板Id为空");
            flag = false;
        }
        UserProvider.setLocalLoginUser(userInfo);
        if (flag) {
            //获取发送配置详情
            SendMessageConfigEntity entity = sendMessageConfigService.getInfoByEnCode(templateId);
            if(entity!= null){
                templateId = entity.getId();
            }else {
                entity = sendMessageConfigService.getInfo(templateId);
            }
            if(entity != null) {
                List<SendConfigTemplateEntity> list = sendConfigTemplateService.getDetailListByParentId(templateId);
                if (list != null && list.size() > 0) {
                    for (SendConfigTemplateEntity entity1 : list) {
                        String sendType = entity1.getMessageType();
                        // 构建消息模型
                        SentFlowMessageModel sentFlowMessageModel = new SentFlowMessageModel(toUserIdsList, entity1, sentMessageForm.getContent(), parameterMap, userInfo,sendType, sentMessageForm.getTitle());
                        sentFlowMessageModel.setContentMsg(sentMessageForm.getContentMsg());
                        source.output().send(
                                MessageBuilder.withPayload(
                                        JsonUtil.getObjectToString(sentFlowMessageModel)
                                ).
                                        setHeader(
                                                "type", "sentMessage"
                                        ).
                                        build()
                        );
                    }
                }
            }
        }
        UserProvider.clearLocalUser();
    }


    //=====================================测试企业微信、钉钉的连接=====================================

    /**
     * 测试企业微信配置的连接功能
     *
     * @param qyWebChatModel
     * @return
     */
    @ApiOperation("测试企业微信配置的连接")
    @PostMapping("/testQyWebChatConnect")
    public ActionResult testQyWebChatConnect(@RequestBody @Valid QyWebChatModel qyWebChatModel) {
        // 测试发送消息、组织同步的连接
        String corpId = qyWebChatModel.getQyhCorpId();
        String agentSecret = qyWebChatModel.getQyhAgentSecret();
        String corpSecret = qyWebChatModel.getQyhCorpSecret();
        // 测试发送消息的连接
        JSONObject retMsg = QyWebChatUtil.getAccessToken(corpId, agentSecret);
        if (HttpUtil.isWxError(retMsg)) {
            return ActionResult.fail("测试发送消息的连接失败：" + retMsg.getString("errmsg"));
        }

        // 测试发送组织同步的连接
        retMsg = QyWebChatUtil.getAccessToken(corpId, corpSecret);
        if (HttpUtil.isWxError(retMsg)) {
            return ActionResult.fail("测试组织同步的连接失败：" + retMsg.getString("errmsg"));
        }

        return ActionResult.success("测试连接成功");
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
        // 测试钉钉配置的连接
        String appKey = dingTalkModel.getDingSynAppKey();
        String appSecret = dingTalkModel.getDingSynAppSecret();
        String agentId = dingTalkModel.getDingAgentId();
        // 测试钉钉的连接
        JSONObject retMsg = DingTalkUtil.getAccessToken(appKey, appSecret);
        if (!retMsg.getBoolean("code")) {
            return ActionResult.fail("测试连接失败：" + retMsg.getString("error"));
        }

        return ActionResult.success("测试连接成功");
    }

    /**
     * 发送消息
     *
     * @param toUserIds 发送用户
     * @param title     标题
     * @param bodyText  内容
     */
    @Override
    @ApiOperation("发送消息")
    @PostMapping("/sentMessage")
    public void sentMessage(@RequestParam("toUserIds")  List<String> toUserIds, @RequestParam("title") String title , @RequestParam("bodyText") String bodyText, @RequestBody UserInfo userInfo){
        messageService.sentMessage(toUserIds,title,bodyText,userInfo);
    }

    /**
     * 发送消息
     *
     * @param sentMessageForm  内容
     */
    @Override
    @ApiOperation("发送消息")
    @PostMapping("/sentMessageByMessageType")
    public boolean sentMessageByMessageType(@RequestBody SentMessageForm sentMessageForm){
       return messageService.sentMessageByMessageType(sentMessageForm);
    }

    /**
     * 退出在线的WebSocket
     * @param token
     */
    @ApiOperation("退出在线的WebSocket")
    @NoDataSourceBind
    @GetMapping("/logoutWS")
    public void logoutWebsocketByToken(@RequestParam(name = "token", required = false) String token, @RequestParam(name = "userId", required = false) String userId){
        if(StringUtil.isNotEmpty(token)) {
            UserProvider.removeWebSocketByToken(token.split(","));
        }else{
            UserProvider.removeWebSocketByUser(userId);
        }
    }


//===================================== webhook ====================================

    /**
     * 发送消息
     *
     * @param flowMessageModel  发送体
     */
    @Override
    @ApiOperation("发送消息")
    @PostMapping("/sentMessageByType")
    public void sentMessageByType(@RequestBody SentFlowMessageModel flowMessageModel){
        String data=JsonUtil.getObjectToString(flowMessageModel);
        messageService.sentMessage(data);
    }

}
