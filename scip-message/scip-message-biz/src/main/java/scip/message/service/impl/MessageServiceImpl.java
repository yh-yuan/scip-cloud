package scip.message.service.impl;

import cn.hutool.core.text.StrPool;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.Cleanup;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.annotation.EnableBinding;
import org.springframework.cloud.stream.annotation.StreamListener;
import org.springframework.cloud.stream.messaging.Sink;
import org.springframework.cloud.stream.messaging.Source;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import scip.base.OnlineUserModel;
import scip.base.OnlineUserProvider;
import scip.base.Pagination;
import scip.base.UserInfo;
import scip.base.entity.DictionaryDataEntity;
import scip.base.entity.DictionaryTypeEntity;
import scip.base.service.DictionaryDataService;
import scip.base.service.DictionaryTypeService;
import scip.config.ConfigValueUtil;
import scip.config.ScipOauthConfig;
import scip.database.util.ConnUtil;
import scip.database.util.DataSourceUtil;
import scip.database.util.TenantDataSourceUtil;
import scip.engine.model.flowengine.FlowTaskOperatorVO;
import scip.engine.service.FlowTaskNodeService;
import scip.engine.service.FlowTaskOperatorService;
import scip.engine.service.FlowTaskService;
import scip.message.entity.MessageEntity;
import scip.message.entity.MessageMonitorEntity;
import scip.message.entity.MessageReceiveEntity;
import scip.message.entity.MessageTemplateConfigEntity;
import scip.message.mapper.MessageMapper;
import scip.message.model.*;
import scip.message.model.mq.SentMessageModel;
import scip.message.service.*;
import scip.message.util.PushMessageUtil;
import scip.message.util.SentMessageUtil;
import scip.message.util.unipush.UinPush;
import scip.permission.UserApi;
import scip.permission.entity.UserEntity;
import scip.util.*;
import scip.util.data.DataSourceContextHolder;

import javax.annotation.Resource;
import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 消息实例
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Service
@Slf4j
@EnableBinding(Source.class)
public class MessageServiceImpl extends ServiceImpl<MessageMapper, MessageEntity> implements MessageService {

    @Autowired
    private UserProvider userProvider;
    @Autowired
    private MessagereceiveService messagereceiveService;
    @Autowired
    private ConfigValueUtil configValueUtil;
    @Autowired
    private DataSourceUtil dataSourceUtils;
    @Autowired
    private Source source;
    @Autowired
    private SentMessageUtil sentMessageUtil;
    @Autowired
    private MessageTemplateConfigService messageTemplateConfigService;
    @Autowired
    private MessageMonitorService messageMonitorService;
    @Autowired
    private ShortLinkService shortLinkService;
    @Autowired
    private ScipOauthConfig scipOauthConfig;
    @Autowired
    private WechatUserService wechatUserService;
    @Autowired
    private UinPush uinPush;
    @Autowired
    private UserDeviceService userDeviceService;
    @Autowired
    private FlowTaskNodeService flowTaskNodeService;
    @Autowired
    private FlowTaskService flowTaskService;
    @Autowired
    private FlowTaskOperatorService flowTaskOperatorService;

    @Autowired
    private DictionaryTypeService dictionaryTypeService;
    @Autowired
    private DictionaryDataService dictionaryDataService;

    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private DataSource dataSource;
    @Resource
    private UserApi usersApi;
    private final String cacheKey = "message_";

    @Override
    public List<MessageEntity> getNoticeList(Pagination pagination) {
        // 定义变量判断是否需要使用修改时间倒序
        boolean flag = false;
        QueryWrapper<MessageEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(MessageEntity::getType, 1);
        //关键词（消息标题）
        if (!StringUtils.isEmpty(pagination.getKeyword())) {
            flag = true;
            queryWrapper.lambda().like(MessageEntity::getTitle, pagination.getKeyword());
        }
        //默认排序
        queryWrapper.lambda().orderByAsc(MessageEntity::getEnabledMark).orderByDesc(MessageEntity::getCreatorTime);
        if (flag) {
            queryWrapper.lambda().orderByDesc(MessageEntity::getLastModifyTime);
        }
        queryWrapper.lambda().select(MessageEntity::getId, MessageEntity::getCreatorUser, MessageEntity::getEnabledMark, MessageEntity::getLastModifyTime, MessageEntity::getTitle, MessageEntity::getCreatorTime, MessageEntity::getLastModifyUserId);
        Page<MessageEntity> page = new Page<>(pagination.getCurrentPage(), pagination.getPageSize());
        IPage<MessageEntity> userIPage = this.page(page, queryWrapper);
        return pagination.setData(userIPage.getRecords(), page.getTotal());
    }

    @Override
    public List<MessageEntity> getNoticeList() {
        QueryWrapper<MessageEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(MessageEntity::getType, 1).eq(MessageEntity::getEnabledMark, 1);
        queryWrapper.lambda().orderByDesc(MessageEntity::getLastModifyTime);
        return this.baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<MessageEntity> getDashboardNoticeList() {
        List<MessageReceiveEntity> list = new ArrayList<>(16);
        QueryWrapper<MessageEntity> queryWrapper1 = new QueryWrapper<>();
        if (!userProvider.get().getIsAdministrator()) {
            // 判断哪些消息是自己接收的
            QueryWrapper<MessageReceiveEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().eq(MessageReceiveEntity::getUserId, userProvider.get().getUserId());
            list = messagereceiveService.list(queryWrapper);
            List<String> collect = new ArrayList<>(16);
            if (list.size() > 0) {
                collect = list.stream().map(MessageReceiveEntity::getMessageId).collect(Collectors.toList());
            } else {
                collect.add("");
            }
            queryWrapper1.lambda().in(MessageEntity::getId, collect);
        }
        // 得到公告内容
        queryWrapper1.lambda().eq(MessageEntity::getType, 1).eq(MessageEntity::getEnabledMark, 1);
        queryWrapper1.lambda().orderByAsc(MessageEntity::getSortCode).orderByDesc(MessageEntity::getCreatorTime);
        Page<MessageEntity> page = new Page<>(1, 20);
        IPage<MessageEntity> iPage = this.page(page, queryWrapper1);
        return iPage.getRecords();
    }

//    @Override
//    public List<MessageEntity> getNoticeList(Pagination pagination, String type, UserInfo user, String bussinessType) {
//        return getNoticeList1(pagination, type, user, bussinessType);
//    }

    @Override
    public List<MessageEntity> getMessageList1(Pagination pagination, String type,String isRead) {
        return getMessageList2(pagination, type, null,isRead);
    }

    public List<MessageEntity> getMessageList2(Pagination pagination, String type, String user, String isRead) {
        String userId = StringUtil.isEmpty(user) ? userProvider.get().getUserId() : user;
        Map<String, String> map = new HashMap<>(16);
        map.put("userId", userId);
        //关键词（消息标题）
        String keyword = pagination.getKeyword();
        if (!StringUtil.isEmpty(keyword)) {
            map.put("keyword", "%" + keyword + "%");
        }
        //消息类别
        if (!StringUtil.isEmpty(type)) {
            map.put("type", type);
        }
        //消息是否已读
        if (!StringUtil.isEmpty(isRead)) {
            map.put("isRead", isRead);
        }

        List<MessageEntity> lists = this.baseMapper.getMessageList(map);
        return pagination.setData(PageUtil.getListPage((int) pagination.getCurrentPage(), (int) pagination.getPageSize(), lists), lists.size());
    }

    @Override
    public List<MessageEntity> getMessageList3(Pagination pagination, String type, String user,String isRead) {
        String userId = StringUtil.isEmpty(user) ? userProvider.get().getUserId() : user;
        Map<String, String> map = new HashMap<>(16);
        map.put("userId", userId);
        //关键词（消息标题）
        String keyword = pagination.getKeyword();
        if (!StringUtil.isEmpty(keyword)) {
            map.put("keyword", "%" + keyword + "%");
        }
        //消息类别
        if (!StringUtil.isEmpty(type)) {
            map.put("type", type);
        }
        //消息是否已读
        if (!StringUtil.isEmpty(isRead)) {
            map.put("isRead", isRead);
        }
        List<MessageEntity> lists = this.baseMapper.getMessageList(map);
        return lists;
    }


    @Override
    public List<MessageEntity> getMessageList(Pagination pagination, String type, String user) {
        String userId = StringUtil.isEmpty(user) ? userProvider.get().getUserId() : user;
        Map<String, String> map = new HashMap<>(16);
        map.put("userId", userId);
        //关键词（消息标题）
        String keyword = pagination.getKeyword();
        if (!StringUtil.isEmpty(keyword)) {
            map.put("keyword", "%" + keyword + "%");
        }
        //消息类别
        if (!StringUtil.isEmpty(type)) {
            map.put("type", type);
        }
        List<MessageEntity> lists = this.baseMapper.getMessageList(map);
        return pagination.setData(PageUtil.getListPage((int) pagination.getCurrentPage(), (int) pagination.getPageSize(), lists), lists.size());
    }

    @Override
    public List<MessageEntity> getMessageList(Pagination pagination) {
        return this.getMessageList(pagination, null,null);
    }

    @Override
    public MessageEntity getInfo(String id) {
        QueryWrapper<MessageEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(MessageEntity::getId, id);
        return this.getOne(queryWrapper);
    }

    @Override
    public MessageEntity getInfoDefault(int type) {
        QueryWrapper<MessageEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(MessageEntity::getType, type).eq(MessageEntity::getEnabledMark, 1);
        if (type == 1) {
            queryWrapper.lambda().orderByDesc(MessageEntity::getCreatorTime);
        } else {
            queryWrapper.lambda().orderByDesc(MessageEntity::getLastModifyTime);
        }
        // 只查询id
        queryWrapper.lambda().select(MessageEntity::getId, MessageEntity::getTitle, MessageEntity::getCreatorTime);
        List<MessageEntity> list = this.page(new Page<>(1, 1), queryWrapper).getRecords();
        MessageEntity entity = new MessageEntity();
        if (list.size() > 0) {
            entity = list.get(0);
        }
        return entity;
    }

    @Override
    @Transactional
    public void delete(MessageEntity entity) {
        this.removeById(entity.getId());
        QueryWrapper<MessageReceiveEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(MessageReceiveEntity::getMessageId, entity.getId());
        messagereceiveService.remove(queryWrapper);
    }

    @Override
    public void create(MessageEntity entity) {
        entity.setId(RandomUtil.uuId());
        entity.setBodyText(entity.getBodyText());
        entity.setType(1);
        entity.setEnabledMark(0);
        entity.setCreatorUser(userProvider.get().getUserId());
        this.save(entity);
    }

    @Override
    public boolean update(String id, MessageEntity entity) {
        entity.setId(id);
        entity.setBodyText(entity.getBodyText());
        entity.setCreatorUser(userProvider.get().getUserId());
        return this.updateById(entity);
    }

    @Override
    public MessageReceiveEntity messageRead(String messageId) {
        String userId = userProvider.get().getUserId();
        QueryWrapper<MessageReceiveEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(MessageReceiveEntity::getUserId, userId).eq(MessageReceiveEntity::getMessageId, messageId);
        MessageReceiveEntity entity = messagereceiveService.getOne(queryWrapper);
        if (entity != null) {
            entity.setIsRead(1);
            entity.setReadCount(entity.getReadCount() == null ? 1 : entity.getReadCount() + 1);
            entity.setReadTime(new Date());
            messagereceiveService.updateById(entity);
        }
        return entity;
    }

    @Override
    @DSTransactional
    public void messageRead(List<String> idList) {
        String userId = userProvider.get().getUserId();
        QueryWrapper<MessageReceiveEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(MessageReceiveEntity::getUserId, userId).eq(MessageReceiveEntity::getIsRead, 0);
        queryWrapper.lambda().in(MessageReceiveEntity::getMessageId,idList);
        List<MessageReceiveEntity> entitys = messagereceiveService.list(queryWrapper);
        if (entitys.size() > 0) {
            for (MessageReceiveEntity entity : entitys) {
                entity.setIsRead(1);
                entity.setReadCount(entity.getReadCount() == null ? 1 : entity.getReadCount() + 1);
                entity.setReadTime(new Date());
                messagereceiveService.updateById(entity);
            }
        }
    }

    @Override
    @Transactional
    public void deleteRecord(List<String> messageIds) {
        // 删除已读表
        String userId = userProvider.get().getUserId();
        QueryWrapper<MessageReceiveEntity> queryWrapper = new QueryWrapper<>();
        // 通过id删除无需判断接收人
        // .eq(MessageReceiveEntity::getUserId, userId)
        queryWrapper.lambda().in(MessageReceiveEntity::getMessageId, messageIds);
        messagereceiveService.remove(queryWrapper);
        // 删除消息表
        QueryWrapper<MessageEntity> queryWrapper1 = new QueryWrapper<>();
        queryWrapper1.lambda().in(MessageEntity::getId, messageIds);
        this.remove(queryWrapper1);
    }

    @Override
    public int getUnreadCount(String userId) {
        QueryWrapper<MessageReceiveEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(MessageReceiveEntity::getUserId, userId).eq(MessageReceiveEntity::getIsRead, 0);
        return (int) messagereceiveService.count(queryWrapper);
    }

    @Override
    public int getUnreadNoticeCount(String userId) {
        int result = this.baseMapper.getUnreadNoticeCount(userId);
        return result;
    }

    @Override
    public int getUnreadMessageCount(String userId) {
        int result = this.baseMapper.getUnreadMessageCount(userId);
        return result;
    }

    @Override
    @Transactional
    public boolean sentNotice(List<String> toUserIds, MessageEntity entity) {
        // 将所有用户的id存储到redis中
        String key = cacheKey + RandomUtil.uuId();
        redisUtil.insert(key, toUserIds, 3600);
        // 修改状态
        UserInfo userInfo = userProvider.get();
        entity.setEnabledMark(1);
        entity.setLastModifyTime(new Date());
        entity.setLastModifyUserId(userInfo.getUserId());
        this.updateById(entity);
        // 推送到mq
        try {
            executeInsert(toUserIds, entity, userInfo, key);
            return true;
        } catch (Exception e) {
            entity.setEnabledMark(0);
            entity.setLastModifyTime(new Date());
            entity.setLastModifyUserId(userInfo.getUserId());
            this.updateById(entity);
            log.error("发送公告失败，错误为：" + e.getMessage() + "---\n开始回滚数据，具体信息，消息Id：" + entity.getId() + "，发送人：" + userInfo.getUserId());
            return false;
        }
//        //消息推送 - APP
//        GetuiAppPushUtil getuiAppPushUtil = new GetuiAppPushUtil(configValueUtil.getIgexinAppid(), configValueUtil.getIgexinAppkey(), configValueUtil.getIgexinMastersecret(), Boolean.parseBoolean(configValueUtil.getIgexinEnabled()));
//        getuiAppPushUtil.SendNotice(userInfo.getTenantId(), toUserIds, "系统公告", entity.getTitle(), "1");
    }

    /**
     * 分段推送到mq中
     *
     * @param toUserIds 接受者id
     * @param entity
     * @param userInfo
     * @throws Exception
     */
    private void executeInsert(List<String> toUserIds, MessageEntity entity, UserInfo userInfo, String key) throws Exception {
        try {
            int frequency = 10000;
            int count = toUserIds.size() / frequency + 1;
            if (toUserIds.size() < 1) return;
            boolean countEnd = false;
            for (int i = 0; i < count; i++) {
                // 存到redis
                int endSize = Math.min(((i + 1) * frequency), toUserIds.size());
                // 开始推送
                if (i == count - 1) {
                    countEnd = true;
                }
                entity.setBodyText(null);
                SentMessageModel sentMessageModel = new SentMessageModel(toUserIds.subList(i * frequency, endSize), entity, userInfo, countEnd, key);
                source.output().send(
                        MessageBuilder.withPayload(
                                JsonUtil.getObjectToString(sentMessageModel)
                        )
                                .setHeader("type", "sentNotice")
                                .build()
                );
            }
        } catch (Exception e) {
            throw new Exception();
        }
    }

    @StreamListener(value = Sink.INPUT, condition = "headers['type']=='sentNotice'")
    public void receive(String messageBody) {
        SentMessageModel model = JsonUtil.getJsonToBean(messageBody, SentMessageModel.class);
        try {
            executeBatch(model.getIdList(), model.getEntity(), model.getUserInfo(), model.getCountEnd(), model.getCacheKey());
        } catch (Exception e) {
            QueryWrapper<MessageReceiveEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().eq(MessageReceiveEntity::getMessageId, model.getEntity().getId())
                    .eq(MessageReceiveEntity::getUserId, model.getUserInfo().getUserId());
            messagereceiveService.remove(queryWrapper);
        }
    }

    /**
     * Mq监听器
     *
     * @param flowMessageModel 发送消息模型
     */
    @Override
    @StreamListener(value = Sink.INPUT, condition = "headers['type']=='sentMessage'")
    public void sentMessage(String flowMessageModel) {
        try {
            SentFlowMessageModel sentFlowMessageModel = JsonUtil.getJsonToBean(flowMessageModel, SentFlowMessageModel.class);
            UserInfo userInfo = sentFlowMessageModel.getUserInfo();
            if (StringUtil.isNotEmpty(userInfo.getTenantId()) && StringUtil.isNotEmpty(userInfo.getTenantDbConnectionString())) {
                DataSourceContextHolder.setDatasource(userInfo.getTenantId(), userInfo.getTenantDbConnectionString(), userInfo.isAssignDataSource());
            }
            List<String> toUserIdsList = sentFlowMessageModel.getToUserIdsList();
            // 消费消息
            String sendType = sentFlowMessageModel.getSendType();
            switch (sendType) {
                case "1":
                    // 站内消息
                    for(String toUserId : toUserIdsList) {
                        List<String> toUser = new ArrayList<>();
                        Map<String, String> contentMsg = sentFlowMessageModel.getContentMsg();
                        MessageTemplateConfigEntity templateConfigEntity = messageTemplateConfigService.getInfo(sentFlowMessageModel.getEntity().getTemplateId());
                        String title = sentFlowMessageModel.getTitle();
                        if (templateConfigEntity != null && !"1".equals(templateConfigEntity.getTemplateType())) {
                            title = templateConfigEntity.getTitle();
                            String msg = contentMsg.get(toUserId) != null ? contentMsg.get(toUserId) : "{}";
                            byte[] bytes = msg.getBytes(StandardCharsets.UTF_8);
                            String encode = Base64.getEncoder().encodeToString(bytes);
                            //流程审批页面链接地址
                            //流程审批页面链接地址
                            String pcLink = scipOauthConfig.getScipFrontDomain()+"/workFlowDetail?config=" + encode;
                            String appLink = scipOauthConfig.getScipAppDomain()+"/pages/workFlow/flowBefore/index?config="+encode;
                            //转换为短链
                            String shortLink = shortLinkService.shortLink(pcLink+toUserId+templateConfigEntity.getMessageType());
                            shortLink = sentMessageUtil.getShortLink(pcLink,toUserId,shortLink,templateConfigEntity.getMessageType());
                            String link = scipOauthConfig.getScipDomain() +"/api/message/ShortLink/" + shortLink;
                            if(StringUtil.isNotBlank(userInfo.getTenantId())){
                                link = link+"/"+userInfo.getTenantId();
                            }
                            if(title.contains("{@flowLink}")) {
                                title = title.replace("{@flowLink}", link);
                                //链接数据保存
                                sentMessageUtil.saveShortLink(pcLink,appLink,shortLink,userInfo,toUserId,msg);
                            }
                            Map<String, Object> msgMap = new HashMap<>();
                            msgMap = sentMessageUtil.getParamMap(sentFlowMessageModel.getEntity().getId(),sentFlowMessageModel.getParameterMap());
                            if (StringUtil.isNotEmpty(title)) {
                                StringSubstitutor strSubstitutor = new StringSubstitutor(msgMap, "{", "}");
                                title = strSubstitutor.replace(title);
                            }
                        }
                        if (templateConfigEntity != null && "1".equals(templateConfigEntity.getTemplateType())) {
                            title = templateConfigEntity.getTitle();
                            title = title.replace("@流程发起人@流程名称", sentFlowMessageModel.getTitle());
                        }
                        toUser.add(toUserId);
                        this.sentMessage(toUser, title, sentFlowMessageModel.getContent(), contentMsg, sentFlowMessageModel.getUserInfo());
                        //消息监控写入
                        MessageMonitorEntity monitorEntity = new MessageMonitorEntity();
                        monitorEntity.setId(RandomUtil.uuId());
                        monitorEntity.setReceiveUser(JsonUtil.getObjectToString(toUser));
                        monitorEntity.setSendTime(DateUtil.getNowDate());
                        monitorEntity.setCreatorTime(DateUtil.getNowDate());
                        monitorEntity.setCreatorUserId(userInfo.getUserId());
                        sentMessageUtil.createMessageMonitor(monitorEntity, templateConfigEntity, null, null, userInfo, sentFlowMessageModel.getToUserIdsList(), title);
                        messageMonitorService.create(monitorEntity);
                    }
                    break;
                case "2":
                    // 邮件
                    sentMessageUtil.SendMail(sentFlowMessageModel.getToUserIdsList(), sentFlowMessageModel.getUserInfo(), sendType, sentFlowMessageModel.getEntity(), sentFlowMessageModel.getParameterMap(),sentFlowMessageModel.getContentMsg());
                    break;
                case "3":
                    // 发送短信
                    sentMessageUtil.sendSms(sentFlowMessageModel.getToUserIdsList(), sentFlowMessageModel.getUserInfo(), sentFlowMessageModel.getEntity(), sentFlowMessageModel.getParameterMap(),sentFlowMessageModel.getContentMsg());
                    break;
                case "4":
                    // 钉钉
                    JSONObject jsonObject1 = sentMessageUtil.SendDingTalk(sentFlowMessageModel.getToUserIdsList(), sentFlowMessageModel.getUserInfo(), sendType, sentFlowMessageModel.getEntity(), sentFlowMessageModel.getParameterMap(),sentFlowMessageModel.getContentMsg());
                    if (!(Boolean) jsonObject1.get("code")) {
                        log.error("发送企业微信消息失败，错误：" + jsonObject1.get("error"));
                    }
                    break;
                case "5":
                    // 企业微信
                    JSONObject jsonObject = sentMessageUtil.SendQyWebChat(sentFlowMessageModel.getToUserIdsList(), sentFlowMessageModel.getUserInfo(), sendType, sentFlowMessageModel.getEntity(), sentFlowMessageModel.getParameterMap(),sentFlowMessageModel.getContentMsg());
                    if (!(Boolean) jsonObject.get("code")) {
                        log.error("发送企业微信消息失败，错误：" + jsonObject.get("error"));
                    }
                    break;
                case "6":
                    // webhook
                    sentMessageUtil.SendWebHook(sendType, userInfo, sentFlowMessageModel.getEntity(), sentFlowMessageModel.getParameterMap());
                    break;
                case "7":
                    // 微信公众号
                    sentMessageUtil.SendWXGzhChat(toUserIdsList,userInfo, sendType, sentFlowMessageModel.getEntity(),sentFlowMessageModel.getContentMsg(), sentFlowMessageModel.getParameterMap());
                    break;
                default:
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    /**
     * 执行发送操作
     *
     * @param idList   存到redis中的key
     * @param entity
     * @param userInfo
     */
    private void executeBatch(List<String> idList, MessageEntity entity, UserInfo userInfo, Boolean countEnd, String cacheKey) {
        try {
            String tenantId = userInfo.getTenantId();
            String column_key = StringUtil.EMPTY, column_plceholder = StringUtil.EMPTY, column_value = TenantDataSourceUtil.getTenantColumn();
            if(StringUtil.isNotEmpty(column_value)){
                column_key = StrPool.COMMA + configValueUtil.getMultiTenantColumn();
                column_plceholder = ",?";
            }
            @Cleanup Connection conn = ConnUtil.getConnOrDefault(null);
            @Cleanup PreparedStatement pstm = null;
            String sql = "INSERT INTO base_messagereceive(F_ID,F_MESSAGEID,F_USERID,F_ISREAD,F_BODYTEXT,F_TENANTID" + column_key + ")  VALUES (?,?,?,?,?,?" + column_plceholder + ")";
            System.out.println("消息接受: " + sql);
            pstm = conn.prepareStatement(sql);
            conn.setAutoCommit(false);
            for (String toUserId : idList) {
                pstm.setString(1, RandomUtil.uuId());
                pstm.setString(2, entity.getId());
                pstm.setString(3, toUserId);
                pstm.setInt(4, 0);
                pstm.setString(5, entity.getBodyText());
                pstm.setString(6, tenantId);
                pstm.addBatch();
            }
            long time = System.currentTimeMillis();
            log.info("开始提交事务，时间：" + time);
            pstm.executeBatch();
            conn.commit();
            long endTime = System.currentTimeMillis();
            log.info("事务提交完成：" + endTime + "耗时：" + (endTime - time));
            pstm.close();
            conn.close();
        } catch (Exception e) {
            log.error(e.getMessage());
            log.error("发送消息发生错误，发送人：" + userInfo.getUserId());
        }
        if (countEnd) {
            //消息推送 - PC端
            List<List<String>> list = (List) redisUtil.get(cacheKey, 0, -1);
            PushMessageUtil.pushMessage(list.get(0), entity, userInfo, 1);
        }
    }

    @Override
    public void sentMessage(List<String> toUserIds, String title) {
        this.sentMessage(toUserIds, title, null);
    }

    @Override
    @Transactional
    public void sentMessage(List<String> toUserIds, String title, String bodyText) {
        UserInfo userInfo = userProvider.get();
        MessageEntity entity = new MessageEntity();
        entity.setTitle(title);
        entity.setBodyText(bodyText);
        entity.setId(RandomUtil.uuId());
        entity.setType(2);
        entity.setTenantId(userInfo.getTenantId());
        entity.setCreatorTime(new Date());
        entity.setCreatorUser(userInfo.getUserId());
        entity.setLastModifyTime(entity.getCreatorTime());
        entity.setLastModifyUserId(entity.getCreatorUser());
        List<MessageReceiveEntity> receiveEntityList = new ArrayList<>();
        for (String item : toUserIds) {
            MessageReceiveEntity messageReceiveEntity = new MessageReceiveEntity();
            messageReceiveEntity.setId(RandomUtil.uuId());
            messageReceiveEntity.setMessageId(entity.getId());
            messageReceiveEntity.setUserId(item);
            messageReceiveEntity.setIsRead(0);
            messageReceiveEntity.setTenantId(userInfo.getTenantId());
            messageReceiveEntity.setBodyText(bodyText);
            receiveEntityList.add(messageReceiveEntity);
        }
        this.save(entity);
        for (MessageReceiveEntity messageReceiveEntity : receiveEntityList) {
            messagereceiveService.save(messageReceiveEntity);
        }
        //直接推送给前端
        PushMessageUtil.pushMessage(toUserIds, entity, userInfo, 2);
//        //消息推送 - APP
//        GetuiAppPushUtil getuiAppPushUtil = new GetuiAppPushUtil(configValueUtil.getIgexinAppid(), configValueUtil.getIgexinAppkey(), configValueUtil.getIgexinMastersecret(), Boolean.parseBoolean(configValueUtil.getIgexinEnabled()));
//        getuiAppPushUtil.SendNotice(userInfo.getTenantId(), toUserIds, "系统消息", entity.getTitle(), "2");
    }

    @Override
    @DSTransactional
    public void sentMessage(List<String> toUserIds, String title, String bodyText, Map<String, String> contentMsg, UserInfo userInfo) {
        MessageEntity entity = new MessageEntity();
        entity.setTitle(title);
        entity.setBodyText(bodyText);
        entity.setId(RandomUtil.uuId());
        entity.setType(2);
        entity.setTenantId(userInfo.getTenantId());
        entity.setCreatorUser(userInfo.getUserId());
        entity.setCreatorTime(new Date());
        entity.setLastModifyTime(entity.getCreatorTime());
        entity.setLastModifyUserId(entity.getCreatorUser());
        List<MessageReceiveEntity> receiveEntityList = new ArrayList<>();
        for (String item : toUserIds) {
            MessageReceiveEntity messageReceiveEntity = new MessageReceiveEntity();
            messageReceiveEntity.setId(RandomUtil.uuId());
            messageReceiveEntity.setMessageId(entity.getId());
            messageReceiveEntity.setUserId(item);
            messageReceiveEntity.setIsRead(0);
            messageReceiveEntity.setTenantId(userInfo.getTenantId());
            String msg = contentMsg.get(item) != null ? contentMsg.get(item) : "{}";
            messageReceiveEntity.setBodyText(msg);
            receiveEntityList.add(messageReceiveEntity);
        }
        this.save(entity);
        for (MessageReceiveEntity messageReceiveEntity : receiveEntityList) {
            messagereceiveService.save(messageReceiveEntity);
            List<String> cidList = userDeviceService.getCidList(messageReceiveEntity.getUserId());
            //个推
            if (cidList != null && cidList.size() > 0) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("type", "2");
                jsonObject.put("id", entity.getId());
                jsonObject.put("title",title);
                String text = JSONObject.toJSONString(jsonObject);
                byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
                text = Base64.getEncoder().encodeToString(bytes);
                uinPush.sendUniPush(cidList, title, "你有一条流程消息", "2", text);
            }
        }
        //消息推送 - PC端
        PushMessageUtil.pushMessage(toUserIds, entity, userInfo, 2);
    }

    @Override
    @DSTransactional
    public void sentMessage(List<String> toUserIds, String title, String bodyText, UserInfo userInfo) {
        MessageEntity entity = new MessageEntity();
        entity.setTitle(title);
        entity.setBodyText(bodyText);
        entity.setId(RandomUtil.uuId());
        entity.setType(2);
        entity.setTenantId(userInfo.getTenantId());
        entity.setCreatorUser(userInfo.getUserId());
        entity.setCreatorTime(new Date());
        entity.setLastModifyTime(entity.getCreatorTime());
        entity.setLastModifyUserId(entity.getCreatorUser());
        List<MessageReceiveEntity> receiveEntityList = new ArrayList<>();
        for (String item : toUserIds) {
            MessageReceiveEntity messageReceiveEntity = new MessageReceiveEntity();
            messageReceiveEntity.setId(RandomUtil.uuId());
            messageReceiveEntity.setMessageId(entity.getId());
            messageReceiveEntity.setUserId(item);
            messageReceiveEntity.setIsRead(0);
            messageReceiveEntity.setTenantId(userInfo.getTenantId());
            receiveEntityList.add(messageReceiveEntity);
        }
        this.save(entity);
        for (MessageReceiveEntity messageReceiveEntity : receiveEntityList) {
            messagereceiveService.save(messageReceiveEntity);
        }
        //消息推送 - PC端
        for (int i = 0; i < toUserIds.size(); i++) {
            for (OnlineUserModel item : OnlineUserProvider.getOnlineUserList()) {
                if (toUserIds.get(i).equals(item.getUserId()) && userInfo.getTenantId().equals(item.getTenantId())) {
                    JSONObject map = new JSONObject();
                    map.put("method", "messagePush");
                    map.put("unreadNoticeCount", 1);
                    map.put("messageType", 2);
                    map.put("userId", userInfo.getTenantId());
                    map.put("toUserId", toUserIds);
                    map.put("title", entity.getTitle());
                    map.put("messageDefaultTime", entity.getLastModifyTime() != null ? entity.getLastModifyTime().getTime() : null);
                    OnlineUserProvider.sendMessage(item, map);
                }
            }
        }
    }

    @Override
    @DSTransactional
    public boolean sentMessageByMessageType(SentMessageForm sentMessageForm) {
        boolean flag = false;
        Date date = new Date();
        List<String> toUserIds = sentMessageForm.getToUserIds();
        UserInfo userInfo = sentMessageForm.getUserInfo();
        String messageType = sentMessageForm.getTemplateId(); //消息类型
        String userId = userInfo.getUserId();
        MessageEntity entity = new MessageEntity();
        entity.setTitle(sentMessageForm.getTitle());
        entity.setBodyText(sentMessageForm.getContent());
        entity.setId(RandomUtil.uuId());
        entity.setType(Integer.parseInt(sentMessageForm.getTemplateId()));
        entity.setTenantId(userInfo.getTenantId());
        entity.setCreatorUser(userId);
        entity.setEnabledMark(1);
        entity.setCreatorTime(date);
        entity.setLastModifyTime(date);
        entity.setLastModifyUserId(userId);
        List<MessageReceiveEntity> receiveEntityList = new ArrayList<>();
        for (String item : toUserIds) {
            MessageReceiveEntity messageReceiveEntity = new MessageReceiveEntity();
            messageReceiveEntity.setId(RandomUtil.uuId());
            messageReceiveEntity.setMessageId(entity.getId());
            if(!ObjectUtils.isEmpty(sentMessageForm)){
                String json = JSON.toJSONString(sentMessageForm);
                messageReceiveEntity.setBodyText(json);
            }
            messageReceiveEntity.setUserId(item);
            messageReceiveEntity.setIsRead(0);
            messageReceiveEntity.setTenantId(userInfo.getTenantId());
            receiveEntityList.add(messageReceiveEntity);
        }
        this.save(entity);
        for (MessageReceiveEntity messageReceiveEntity : receiveEntityList) {
            flag = messagereceiveService.save(messageReceiveEntity);
        }
        //消息推送 - PC端
        for (int i = 0; i < toUserIds.size(); i++) {
            for (OnlineUserModel item : OnlineUserProvider.getOnlineUserList()) {
                if (toUserIds.get(i).equals(item.getUserId()) && userInfo.getTenantId().equals(item.getTenantId())) {
                    JSONObject map = new JSONObject();
                    map.put("method", "messagePush");
                    map.put("unreadNoticeCount", 1);
                    map.put("messageType", messageType);
                    map.put("userId", userInfo.getTenantId());
                    map.put("toUserId", toUserIds);
                    map.put("title", sentMessageForm.getTitle());
                    map.put("messageDefaultTime", date);
                    OnlineUserProvider.sendMessage(item, map);
                }
            }
        }
        return flag;
    }

    /**
     * 根据业务类型获取消息中心列表
     * @return
     */
    @Override
    public List<NoticeCenterVO> getNoticeCenter(String dictionaryTypeCode, String userId) {
        List<NoticeCenterVO> listVO = new ArrayList<>();
        LambdaQueryWrapper<DictionaryTypeEntity> queryType = new LambdaQueryWrapper<>();
        queryType.eq(DictionaryTypeEntity::getEnCode, dictionaryTypeCode);
        List<DictionaryTypeEntity> typeList = dictionaryTypeService.list(queryType);
        if(typeList.size()>0) {
            LambdaQueryWrapper<DictionaryDataEntity> queryData = new LambdaQueryWrapper<>();
            queryData.eq(DictionaryDataEntity::getDictionaryTypeId, typeList.get(0).getId());
            queryData.eq(DictionaryDataEntity::getParentId,"0");
            List<DictionaryDataEntity> parentDataList = dictionaryDataService.list(queryData); //父级类型

            LambdaQueryWrapper<DictionaryDataEntity> queryChildData = new LambdaQueryWrapper<>();
            queryChildData.eq(DictionaryDataEntity::getDictionaryTypeId, typeList.get(0).getId());
            queryChildData.ne(DictionaryDataEntity::getParentId,"0");
            List<DictionaryDataEntity> childDataList = dictionaryDataService.list(queryChildData); //子类型
            Map<String, List<NoticeCenterChild>> childMap = childDataList.stream()
                    .collect(Collectors.groupingBy(DictionaryDataEntity::getParentId,
                            Collectors.mapping(dataEntity -> {
                                NoticeCenterChild child = new NoticeCenterChild();
                                child.setCode(dataEntity.getEnCode());
                                child.setName(dataEntity.getFullName());
                                child.setDictType(dataEntity.getParentId());
                                return child;
                            }, Collectors.toList())));
            Map<String, DictionaryDataEntity> childrenMap = new HashMap<>();
            Map<String, DictionaryDataEntity> childrenMap2 = new HashMap<>();
            for(DictionaryDataEntity dataEntity : childDataList) {
                String encode = dataEntity.getEnCode().replace(" ", "");
                childrenMap.put(dataEntity.getParentId()+encode, dataEntity);
                childrenMap2.put(encode, dataEntity);
            }

            Map<String, Boolean> operatorMap = new HashMap<>();
            List<FlowTaskOperatorVO> workFlowList = flowTaskOperatorService.getToDoPageByUserIdAndFlowCodes(userId,
                    0, 99999, null, null, null,
                    null, childrenMap2.keySet(), operatorMap); //待处理 所有待办流程
            Map<String, List<FlowTaskOperatorVO>> childWorkFlowMap = workFlowList.stream()
                    .collect(Collectors.groupingBy(FlowTaskOperatorVO::getFlowCode, Collectors.mapping(dataEntity -> dataEntity, Collectors.toList())));

            MessageReceiveModel messageReceiveModel = new MessageReceiveModel();
            messageReceiveModel.setUserId(userId);
            messageReceiveModel.setIsRead("0");
            List<MessageEntity> doReadList = this.baseMapper.getMessageReceiveList(messageReceiveModel); //未读
            for(DictionaryDataEntity item: parentDataList) { //父级类型
                String pid = item.getId();
                NoticeCenterVO bean = new NoticeCenterVO();
                bean.setCode(item.getEnCode());
                bean.setName(item.getFullName());
                bean.setDescription(item.getDescription());
                List<MessageEntity> msgList = new ArrayList<>();
                int size = 0;
                for(MessageEntity msgEntity: doReadList){ //所有未阅读的接收消息明细
                    String bodyText = msgEntity.getBodyText(); //接收消息明细消息体
                    if(!ObjectUtils.isEmpty(bodyText) && bodyText.startsWith("{")){
                        JSONObject jsonObject = JSONObject.parseObject(bodyText);
                        if(!ObjectUtils.isEmpty(jsonObject.get("enCode"))) {
                            String enCode = jsonObject.getString("enCode");
                            if(childrenMap.getOrDefault(pid+enCode, null) != null ){
//                            String taskOperatorId = jsonObject.getString("taskOperatorId");
//                            FlowTaskOperatorEntity flowTaskOperator = flowTaskOperatorService.getById(taskOperatorId);
//                            if(!ObjectUtils.isEmpty(flowTaskOperator)) {
                                size++; //流程未阅+通知未阅读
                                if(msgEntity.getType().equals(2)){ //流程未阅
                                    msgList.add(msgEntity);
                                }
//                            }
                            }
                        }
                    }
                }
                bean.setCount(size);
                if(msgList.size()>0){
                    bean.setTitle(msgList.get(0).getTitle());
                    bean.setCreatorTime(msgList.get(0).getCreatorTime());
                    bean.setLastModifyTime(msgList.get(0).getLastModifyTime());
                }
                bean.setChild(childMap.getOrDefault(pid,new ArrayList<>()));

                List<DictionaryDataEntity> childData = childDataList.stream().filter(v->v.getParentId().equals(pid))
                        .collect(Collectors.toList());
                int sum = 0;
                for(DictionaryDataEntity data: childData) {
                    List<FlowTaskOperatorVO> flowList = childWorkFlowMap.getOrDefault(data.getEnCode(), new ArrayList<>());
                    sum = sum + flowList.size();
                }
                bean.setFlowCount(sum);
                listVO.add(bean);
            }
        }
        return listVO;
    }

    @Override
    public NoticeCenterNmVO getNoticeNum(String dictionaryTypeCode, String userId) {
        NoticeCenterNmVO result = new NoticeCenterNmVO();

        MessageReceiveModel messageReceiveModel = new MessageReceiveModel();
        messageReceiveModel.setUserId(userId);
        List<MessageEntity> list = this.baseMapper.getMessageReceiveList(messageReceiveModel);
        List<NoticeDetailVO> listVO = JsonUtil.getJsonToList(list, NoticeDetailVO.class);

        LambdaQueryWrapper<DictionaryTypeEntity> queryType = new LambdaQueryWrapper<>();
        queryType.eq(DictionaryTypeEntity::getEnCode,dictionaryTypeCode);
        List<DictionaryTypeEntity> typeList = dictionaryTypeService.list(queryType);
        if(typeList.size() > 0) {
            LambdaQueryWrapper<DictionaryDataEntity> queryChildData = new LambdaQueryWrapper<>();
            queryChildData.eq(DictionaryDataEntity::getDictionaryTypeId, typeList.get(0).getId());
            queryChildData.ne(DictionaryDataEntity::getParentId, "0");
            List<DictionaryDataEntity> childDataList = dictionaryDataService.list(queryChildData);
            setNoticeRes(userId, result, childDataList, listVO);
        }
        return result;
    }

    @Override
    public NoticeCenterNmVO noticeDetailNum(String dictionaryTypeCode, String code,  String userId) {
        NoticeCenterNmVO result = new NoticeCenterNmVO();

        MessageReceiveModel messageReceiveModel = new MessageReceiveModel();
        messageReceiveModel.setUserId(userId);
        List<MessageEntity> list = this.baseMapper.getMessageReceiveList(messageReceiveModel);
        List<NoticeDetailVO> listVO = JsonUtil.getJsonToList(list, NoticeDetailVO.class);

        LambdaQueryWrapper<DictionaryTypeEntity> queryType = new LambdaQueryWrapper<>();
        queryType.eq(DictionaryTypeEntity::getEnCode,dictionaryTypeCode);
        List<DictionaryTypeEntity> typeList = dictionaryTypeService.list(queryType);
        if(typeList.size() > 0) {
            LambdaQueryWrapper<DictionaryDataEntity> queryParent = new LambdaQueryWrapper<>();
            queryParent.eq(DictionaryDataEntity::getDictionaryTypeId, typeList.get(0).getId());
            queryParent.eq(DictionaryDataEntity::getEnCode, code);
            List<DictionaryDataEntity> parentDataList = dictionaryDataService.list(queryParent);
            if(parentDataList.size()>0){
                LambdaQueryWrapper<DictionaryDataEntity> queryChildData = new LambdaQueryWrapper<>();
                queryChildData.eq(DictionaryDataEntity::getParentId, parentDataList.get(0).getId());
                List<DictionaryDataEntity> childDataList = dictionaryDataService.list(queryChildData);
                setNoticeRes(userId, result, childDataList, listVO);
            }
        }
        return result;
    }

    private void setNoticeRes(String userId, NoticeCenterNmVO result, List<DictionaryDataEntity> childDataList,
                              List<NoticeDetailVO> listVO){
        int unReadCount = 0; //待阅 未读流程
        int noticeCount = 0; //通知 待阅
        Map<String, DictionaryDataEntity> childrenMap = new HashMap<>();
        for(DictionaryDataEntity dataEntity : childDataList) {
            String encode = dataEntity.getEnCode().replace(" ", "");
            childrenMap.put(encode, dataEntity);
        }
        Map<String, Boolean> operatorMap = new HashMap<>();
        for(NoticeDetailVO noticeDetail: listVO){
            String bodyText = noticeDetail.getBodyText();
            if(!ObjectUtils.isEmpty(bodyText) && bodyText.startsWith("{")){
                JSONObject body = JSONObject.parseObject(noticeDetail.getBodyText());
                if(!ObjectUtils.isEmpty(body.get("enCode"))) {
                    String enCode = body.getString("enCode");
                    if (childrenMap.getOrDefault(enCode, null) != null && noticeDetail.getIsRead().equals(0)) {
                        if(noticeDetail.getType().equals(1)) { // 1公告 2流程
                            noticeCount++;
                        } else if(noticeDetail.getType().equals(2)) {
                            unReadCount++;
//                            operatorMap.put(body.getString("taskOperatorId"), true);
                        }
                    }
                }
            }
        }
        int workFlowCount = flowTaskOperatorService.getToDoNumberByUserIdAndFlowCodes(userId, childrenMap.keySet(), operatorMap); //待处理 所有待办流程
        result.setWorkFlowCount(workFlowCount); //待办
        result.setUnReadCount(unReadCount); //待阅
        result.setNoticeCount(noticeCount); //通知
    }

    /**
     * 根据流程经办id更新消息表为已阅读
     * @return
     */
    @Override
    public void toReadNotice(String taskOperatorId, UserInfo userInfo){
        LambdaQueryWrapper<MessageReceiveEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(MessageReceiveEntity::getBodyText, taskOperatorId);
        queryWrapper.eq(MessageReceiveEntity::getUserId, userInfo.getUserId());
        List<MessageReceiveEntity> receivList = messagereceiveService.list(queryWrapper);
        for(MessageReceiveEntity entity: receivList) {
            entity.setIsRead(1);
            messagereceiveService.updateById(entity);
        }
    }

    /**
     * 根据业务类型获取待办消息中心列表
     * @param pagination
     * @return
     */
    @Override
    public List<NoticeDetailVO> getToDoNoticeDetail(PaginationMessage pagination, String userId) {
        List<NoticeDetailVO> result = new ArrayList<>();
        if(StringUtil.isEmpty(pagination.getBussinessType())){
            LambdaQueryWrapper<DictionaryTypeEntity> queryType = new LambdaQueryWrapper<>();
            queryType.eq(DictionaryTypeEntity::getEnCode, pagination.getParentType()); // noticeType
            List<DictionaryTypeEntity> typeList = dictionaryTypeService.list(queryType);
            if(typeList.size()>0) {
                LambdaQueryWrapper<DictionaryDataEntity> queryData = new LambdaQueryWrapper<>();
                queryData.eq(DictionaryDataEntity::getDictionaryTypeId, typeList.get(0).getId());
                queryData.ne(DictionaryDataEntity::getParentId, 0);
                List<DictionaryDataEntity> dataList = dictionaryDataService.list(queryData);
                genNoticeDetail(pagination, userId, dataList, result);
            }
        }else{
            if(!StringUtil.isEmpty(pagination.getDictType())){
                LambdaQueryWrapper<DictionaryDataEntity> queryChildData = new LambdaQueryWrapper<>();
                queryChildData.eq(DictionaryDataEntity::getParentId, pagination.getDictType());
                queryChildData.eq(DictionaryDataEntity::getEnCode, pagination.getBussinessType());
                List<DictionaryDataEntity> childDataList = dictionaryDataService.list(queryChildData);
                genNoticeDetail(pagination, userId, childDataList, result);
            }else{
                LambdaQueryWrapper<DictionaryTypeEntity> queryType = new LambdaQueryWrapper<>();
                queryType.eq(DictionaryTypeEntity::getEnCode, pagination.getParentType()); // noticeType
                List<DictionaryTypeEntity> typeList = dictionaryTypeService.list(queryType);
                if(typeList.size()>0) {
                    LambdaQueryWrapper<DictionaryDataEntity> queryData = new LambdaQueryWrapper<>();
                    queryData.eq(DictionaryDataEntity::getDictionaryTypeId, typeList.get(0).getId());
                    queryData.eq(DictionaryDataEntity::getEnCode, pagination.getBussinessType());
                    List<DictionaryDataEntity> dataList = dictionaryDataService.list(queryData);
                    if (dataList.size() > 0) {
                        LambdaQueryWrapper<DictionaryDataEntity> queryChildData = new LambdaQueryWrapper<>();
                        queryChildData.eq(DictionaryDataEntity::getParentId, dataList.get(0).getId());
                        List<DictionaryDataEntity> childDataList = dictionaryDataService.list(queryChildData);
                        genNoticeDetail(pagination, userId, childDataList, result);
                    }
                }
            }
        }
        return result;
    }
    private void genNoticeDetail(PaginationMessage pagination, String userId, List<DictionaryDataEntity> childDataList,
                                 List<NoticeDetailVO> result){
        long offset = 0;
        if (pagination.getCurrentPage() > 0) {
            offset = (pagination.getCurrentPage() - 1) * pagination.getPageSize();
        }
        long pageSize = pagination.getPageSize();
        UserEntity userEntity = usersApi.getInfoById(userId);

        Map<String, DictionaryDataEntity> childrenMap = new HashMap<>();
        for(DictionaryDataEntity dataEntity : childDataList) {
            String encode = dataEntity.getEnCode().replace(" ", "");
            childrenMap.put(encode, dataEntity);
        }
        Map<String, Boolean> operatorMap = new HashMap<>();
        List<FlowTaskOperatorVO> allFlowList = flowTaskOperatorService.getToDoPageByUserIdAndFlowCodes(userId,
                0, 99999, pagination.getStartTime(), pagination.getEndTime(), pagination.getOperatorUserId(),
                pagination.getKeyword(), childrenMap.keySet(), operatorMap); //待处理 所有待办流程
        int total = allFlowList.size();

        List<FlowTaskOperatorVO> workFlowList = flowTaskOperatorService.getToDoPageByUserIdAndFlowCodes(userId,
                offset, pageSize, pagination.getStartTime(), pagination.getEndTime(), pagination.getOperatorUserId(),
                pagination.getKeyword(), childrenMap.keySet(), operatorMap); //待处理 所有待办流程
        for(FlowTaskOperatorVO item: workFlowList) {
            NoticeDetailVO beanVO = new NoticeDetailVO();
            beanVO.setProcessId(item.getProcessId());
            beanVO.setStatus(item.getStatus());
            beanVO.setTaskId(item.getTaskId());
            beanVO.setTaskNodeId(item.getTaskNodeId());
            beanVO.setTaskOperatorId(item.getId());
            beanVO.setFlowId(item.getFlowId());
            beanVO.setTitle(item.getFullName());
            beanVO.setFormType(item.getFormType());
            beanVO.setLastModifyTime(item.getCreatorTime());
            beanVO.setProjectId(item.getTaskId());
            beanVO.setBussinessId(item.getTaskId());
            beanVO.setFlowCode(item.getFlowCode()); //子类别（流程编号）
            beanVO.setNodeName(item.getNodeName());
            if (!ObjectUtils.isEmpty(userEntity)) {
                beanVO.setCreatorUser(userEntity.getRealName() + "/" + userEntity.getAccount());
//                    beanVO.setReleaseTime(item.getCreatorTime());
//                    UserEntity entity = usersApi.getInfoById(item.getLastModifyUserId());
//                    beanVO.setReleaseUser(entity != null ? entity.getRealName() + "/" + entity.getAccount() : "");
            }
            beanVO.setType(2);
            beanVO.setFlowName(item.getFlowName());
            beanVO.setOperatorUser(item.getOperatorUser() + "/" + item.getOperatorAccount());
            beanVO.setOperatorTime(item.getOperatorTime());
            beanVO.setLastOperatorUser(item.getLastOperatorUser() + "/" + item.getLastOperatorAccount());
            beanVO.setTotal(total);
            result.add(beanVO);
        }
    }

    /**
     * 暂时没有实现
     * @param pagination
     * @param userId
     * @return
     */
    @Override
    public List<NoticeDetailVO> getToDoNoticeDetailWithoutPage(PaginationMessage pagination, String userId) {
        long offset = 0;
        if (pagination.getCurrentPage() > 0) {
            offset = (pagination.getCurrentPage() - 1) * pagination.getPageSize();
        }
        long pageSize = pagination.getPageSize();
        List<NoticeDetailVO> result = new ArrayList<>();
        UserEntity userEntity = usersApi.getInfoById(userId);
        LambdaQueryWrapper<DictionaryTypeEntity> queryType = new LambdaQueryWrapper<>();
        queryType.eq(DictionaryTypeEntity::getEnCode,pagination.getParentType());
        List<DictionaryTypeEntity> typeList = dictionaryTypeService.list(queryType);
        if(typeList.size()>0) {
            LambdaQueryWrapper<DictionaryDataEntity> queryData = new LambdaQueryWrapper<>();
            queryData.eq(DictionaryDataEntity::getDictionaryTypeId, typeList.get(0).getId());
            queryData.eq(DictionaryDataEntity::getEnCode, pagination.getBussinessType());
            List<DictionaryDataEntity> dataList = dictionaryDataService.list(queryData);
            if (dataList.size() > 0) {
                LambdaQueryWrapper<DictionaryDataEntity> queryChildData = new LambdaQueryWrapper<>();
                queryChildData.eq(DictionaryDataEntity::getParentId, dataList.get(0).getId());
                List<DictionaryDataEntity> childDataList = dictionaryDataService.list(queryChildData);
                Map<String, DictionaryDataEntity> childrenMap = new HashMap<>();
                for(DictionaryDataEntity dataEntity : childDataList) {
                    String encode = dataEntity.getEnCode().replace(" ", "");
                    childrenMap.put(encode, dataEntity);
                }
                Map<String, Boolean> operatorMap = new HashMap<>();
                List<FlowTaskOperatorVO> workFlowList = flowTaskOperatorService.getToDoPageByUserIdAndFlowCodes(userId, offset, pageSize, null, null, null,
                        pagination.getKeyword(), childrenMap.keySet(), operatorMap); //待处理 所有待办流程
                for(FlowTaskOperatorVO item: workFlowList) {
                    NoticeDetailVO beanVO = new NoticeDetailVO();
                    beanVO.setProcessId(item.getProcessId());
                    beanVO.setStatus(item.getStatus());
                    beanVO.setTaskId(item.getTaskId());
                    beanVO.setTaskNodeId(item.getTaskNodeId());
                    beanVO.setTaskOperatorId(item.getId());
                    beanVO.setFlowId(item.getFlowId());
                    beanVO.setTitle(item.getFullName());
                    beanVO.setFormType(item.getFormType());
                    beanVO.setLastModifyTime(item.getCreatorTime());
                    beanVO.setProjectId(item.getTaskId());
                    beanVO.setBussinessId(item.getTaskId());
                    beanVO.setFlowCode(item.getFlowCode()); //子类别（流程编号）
                    beanVO.setNodeName(item.getNodeName());
                    if (!ObjectUtils.isEmpty(userEntity)) {
                        beanVO.setCreatorUser(userEntity.getRealName() + "/" + userEntity.getAccount());
//                    beanVO.setReleaseTime(item.getCreatorTime());
//                    UserEntity entity = usersApi.getInfoById(item.getLastModifyUserId());
//                    beanVO.setReleaseUser(entity != null ? entity.getRealName() + "/" + entity.getAccount() : "");
                    }
                    beanVO.setType(2);
                    beanVO.setFlowName(item.getFlowName());
                    result.add(beanVO);
                }
            }
        }
        return result;
    }


    /**
     * 根据业务类型获取消息中心列表
     * @param pagination
     * @return
     */
    @Override
    public List<NoticeDetailVO> getDoReadAndNoticeDetail(PaginationMessage pagination,  String userId) {
        long offset = 0;
        if (pagination.getCurrentPage() > 0) {
            offset = (pagination.getCurrentPage() - 1) * pagination.getPageSize();
        }
        long pageSize = pagination.getPageSize();
        List<NoticeDetailVO> result = new ArrayList<>();
        LambdaQueryWrapper<DictionaryTypeEntity> queryType = new LambdaQueryWrapper<>();
        queryType.eq(DictionaryTypeEntity::getEnCode,pagination.getParentType());
        List<DictionaryTypeEntity> typeList = dictionaryTypeService.list(queryType);
        if(typeList.size()>0){
            LambdaQueryWrapper<DictionaryDataEntity> queryData = new LambdaQueryWrapper<>();
            queryData.eq(DictionaryDataEntity::getDictionaryTypeId,typeList.get(0).getId());
            queryData.eq(DictionaryDataEntity::getEnCode,pagination.getBussinessType());
            List<DictionaryDataEntity> dataList = dictionaryDataService.list(queryData);
            if(dataList.size() > 0) {
                LambdaQueryWrapper<DictionaryDataEntity> queryChildData = new LambdaQueryWrapper<>();
                queryChildData.eq(DictionaryDataEntity::getParentId, dataList.get(0).getId());
                List<DictionaryDataEntity> childDataList = dictionaryDataService.list(queryChildData);
                Map<String, DictionaryDataEntity> childrenMap = new HashMap<>();
                for (DictionaryDataEntity dataEntity : childDataList) {
                    String encode = dataEntity.getEnCode().replace(" ", "");
                    childrenMap.put(encode, dataEntity);
                }

                MessageReceiveModel messageReceiveModel = new MessageReceiveModel();
                //关键词（消息标题）
                String keyword = pagination.getKeyword();
                if (!StringUtil.isEmpty(keyword)) {
                    messageReceiveModel.setKeyword("%" + keyword + "%");
                }
                //消息类别
                String type = pagination.getType();
                if(type.equals("doRead")){ //待阅 未读流程
                    messageReceiveModel.setType("2");
                    messageReceiveModel.setIsRead("0");
                }else if(type.equals("notice")){ //通知 待阅通知
                    messageReceiveModel.setType("1");
                    messageReceiveModel.setIsRead("0");
                }else{
                    return new ArrayList<>();
                }
                messageReceiveModel.setUserId(userId);
                List<MessageEntity> list = this.baseMapper.getMessageReceiveList(messageReceiveModel);
                List<NoticeDetailVO> listVO = JsonUtil.getJsonToList(list, NoticeDetailVO.class);
                UserEntity userEntity = usersApi.getInfoById(userId);
                Map<String, Boolean> operatorMap = new HashMap<>();
                List<FlowTaskOperatorVO> workFlowList = flowTaskOperatorService.getListByUserIdAndFlowCodes(userId,null, childrenMap.keySet(), operatorMap); //待处理 所有待办流程
                Map<String, FlowTaskOperatorVO> workFlowMap = new HashMap<>();
                for (FlowTaskOperatorVO workFlow : workFlowList) {
                    String processId = workFlow.getProcessId();
                    workFlowMap.put(processId, workFlow);
                }
                for(NoticeDetailVO noticeDetail: listVO) {
                    boolean flag = false;
                    String bodyText = noticeDetail.getBodyText();
                    if (!ObjectUtils.isEmpty(bodyText) && bodyText.startsWith("{")) {
                        JSONObject jsonObject = JSONObject.parseObject(bodyText);
                        if(!ObjectUtils.isEmpty(jsonObject.get("enCode"))) {
                            String enCode = jsonObject.getString("enCode");
                            if(childrenMap.getOrDefault(enCode, null) != null) {
                                if (noticeDetail.getType().equals(1)) { //type 1公告 2流程
                                    noticeDetail.setFlowCode(enCode); //子类别
                                } else {
                                    String processId = jsonObject.getString("processId");
                                    FlowTaskOperatorVO item = workFlowMap.get(processId);
                                    if(!ObjectUtils.isEmpty(item)){
                                        noticeDetail.setProjectId(item.getTaskId());
                                        noticeDetail.setBodyText(bodyText);
                                        noticeDetail.setBussinessId(item.getTaskId());
                                        noticeDetail.setFlowCode(item.getFlowCode()); //子类别（流程编号）
                                        noticeDetail.setFlowName(item.getFlowName());
                                        noticeDetail.setNodeName(item.getNodeName());
                                    }
                                }
                                flag = true;
                            }
                        }
                    }
                    if (flag) {
                        if (!ObjectUtils.isEmpty(userEntity)) {
                            noticeDetail.setCreatorUser(userEntity.getRealName() + "/" + userEntity.getAccount());
                            noticeDetail.setReleaseTime(noticeDetail.getLastModifyTime());
                            UserEntity entity = usersApi.getInfoById(noticeDetail.getLastModifyUserId());
                            noticeDetail.setReleaseUser(entity != null ? entity.getRealName() + "/" + entity.getAccount() : "");
                        }
                        result.add(noticeDetail);
                    }
                }
            }
        }

        List<NoticeDetailVO> listForPage = result.stream().skip(offset).limit(pageSize).collect(Collectors.toList());
        return listForPage;
    }

    @Override
    public List<NoticeDetailVO> getDoReadAndNoticeDetailWithoutPage(PaginationMessage pagination,  String userId) {
        long offset = 0;
        if (pagination.getCurrentPage() > 0) {
            offset = (pagination.getCurrentPage() - 1) * pagination.getPageSize();
        }
        long pageSize = pagination.getPageSize();
        List<NoticeDetailVO> result = new ArrayList<>();
        LambdaQueryWrapper<DictionaryTypeEntity> queryType = new LambdaQueryWrapper<>();
        queryType.eq(DictionaryTypeEntity::getEnCode,pagination.getParentType());
        List<DictionaryTypeEntity> typeList = dictionaryTypeService.list(queryType);
        if(typeList.size()>0){
            LambdaQueryWrapper<DictionaryDataEntity> queryData = new LambdaQueryWrapper<>();
            queryData.eq(DictionaryDataEntity::getDictionaryTypeId,typeList.get(0).getId());
            queryData.eq(DictionaryDataEntity::getEnCode,pagination.getBussinessType());
            List<DictionaryDataEntity> dataList = dictionaryDataService.list(queryData);
            if(dataList.size() > 0) {
                LambdaQueryWrapper<DictionaryDataEntity> queryChildData = new LambdaQueryWrapper<>();
                queryChildData.eq(DictionaryDataEntity::getParentId, dataList.get(0).getId());
                List<DictionaryDataEntity> childDataList = dictionaryDataService.list(queryChildData);
                Map<String, DictionaryDataEntity> childrenMap = new HashMap<>();
                for (DictionaryDataEntity dataEntity : childDataList) {
                    String encode = dataEntity.getEnCode().replace(" ", "");
                    childrenMap.put(encode, dataEntity);
                }

                MessageReceiveModel messageReceiveModel = new MessageReceiveModel();
                //关键词（消息标题）
                String keyword = pagination.getKeyword();
                if (!StringUtil.isEmpty(keyword)) {
                    messageReceiveModel.setKeyword("%" + keyword + "%");
                }
                //消息类别
                String type = pagination.getType();
                if(type.equals("doRead")){ //待阅 未读流程
                    messageReceiveModel.setType("2");
                    messageReceiveModel.setIsRead("0");
                }else if(type.equals("notice")){ //通知 待阅通知
                    messageReceiveModel.setType("1");
                    messageReceiveModel.setIsRead("0");
                }else{
                    return new ArrayList<>();
                }
                messageReceiveModel.setUserId(userId);
                List<MessageEntity> list = this.baseMapper.getMessageReceiveList(messageReceiveModel);
                List<NoticeDetailVO> listVO = JsonUtil.getJsonToList(list, NoticeDetailVO.class);
                UserEntity userEntity = usersApi.getInfoById(userId);
                Map<String, Boolean> operatorMap = new HashMap<>();
                List<FlowTaskOperatorVO> workFlowList = flowTaskOperatorService.getListByUserIdAndFlowCodes(userId,null, childrenMap.keySet(), operatorMap); //待处理 所有待办流程
                Map<String, FlowTaskOperatorVO> workFlowMap = new HashMap<>();
                for (FlowTaskOperatorVO workFlow : workFlowList) {
                    String processId = workFlow.getProcessId();
                    workFlowMap.put(processId, workFlow);
                }
                for(NoticeDetailVO noticeDetail: listVO) {
                    boolean flag = false;
                    String bodyText = noticeDetail.getBodyText();
                    if (!ObjectUtils.isEmpty(bodyText) && bodyText.startsWith("{")) {
                        JSONObject jsonObject = JSONObject.parseObject(bodyText);
                        if(!ObjectUtils.isEmpty(jsonObject.get("enCode"))) {
                            String enCode = jsonObject.getString("enCode");
                            if(childrenMap.getOrDefault(enCode, null) != null) {
                                if (noticeDetail.getType().equals(1)) { //type 1公告 2流程
                                    noticeDetail.setFlowCode(enCode); //子类别
                                } else {
                                    String processId = jsonObject.getString("processId");
                                    FlowTaskOperatorVO item = workFlowMap.get(processId);
                                    if(!ObjectUtils.isEmpty(item)){
                                        noticeDetail.setProjectId(item.getTaskId());
                                        noticeDetail.setBodyText(bodyText);
                                        noticeDetail.setBussinessId(item.getTaskId());
                                        noticeDetail.setFlowCode(item.getFlowCode()); //子类别（流程编号）
                                        noticeDetail.setFlowName(item.getFlowName());
                                        noticeDetail.setNodeName(item.getNodeName());
                                    }
                                }
                                flag = true;
                            }
                        }
                    }
                    if (flag) {
                        if (!ObjectUtils.isEmpty(userEntity)) {
                            noticeDetail.setCreatorUser(userEntity.getRealName() + "/" + userEntity.getAccount());
                            noticeDetail.setReleaseTime(noticeDetail.getLastModifyTime());
                            UserEntity entity = usersApi.getInfoById(noticeDetail.getLastModifyUserId());
                            noticeDetail.setReleaseUser(entity != null ? entity.getRealName() + "/" + entity.getAccount() : "");
                        }
                        result.add(noticeDetail);
                    }
                }
            }
        }
        return result;
    }






    @Override
    public List<MessageEntity> getMessageList(Map<String, String> map) {
        return this.baseMapper.getMessageList(map);
    }

    /**
     * 获取当前用户的维度未读数据
     */
    @Override
    @DSTransactional
    public List<MessageEntity> getDashboardUnReadNoticeList() {
        List<MessageReceiveEntity> list = new ArrayList<>();
        QueryWrapper<MessageEntity> queryWrapper1 = new QueryWrapper<>();
        if (!userProvider.get().getIsAdministrator()) {
            // 判断哪些消息是自己接收的
            QueryWrapper<MessageReceiveEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().eq(MessageReceiveEntity::getUserId, userProvider.get().getUserId());
            queryWrapper.lambda().eq(MessageReceiveEntity::getIsRead, 0);
            list = messagereceiveService.list(queryWrapper);
            List<String> collect = new ArrayList<>();
            if (list.size() > 0) {
                collect = list.stream().map(MessageReceiveEntity::getMessageId).collect(Collectors.toList());
            } else {
                collect.add("");
            }
            queryWrapper1.lambda().in(MessageEntity::getId, collect);
        }

        return this.list(queryWrapper1);
    }

}
