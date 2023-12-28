package scip.message.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.base.PageModel;
import scip.message.entity.IMContentEntity;
import scip.message.entity.ImReplyEntity;
import scip.message.mapper.IMContentMapper;
import scip.message.model.IMUnreadNumModel;
import scip.message.model.ImReplySavaModel;
import scip.message.model.imrecord.PaginationImRecordModel;
import scip.message.service.IMContentService;
import scip.message.service.ImReplyService;
import scip.util.JsonUtil;
import scip.util.RandomUtil;
import org.codehaus.plexus.util.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Date;
import java.util.List;

/**
 * 聊天内容
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Service
public class IMContentServiceImpl extends ServiceImpl<IMContentMapper, IMContentEntity> implements IMContentService {
    @Autowired
    private ImReplyService imReplyService;

    @Override
    public List<IMContentEntity> getMessageList(String sendUserId, String receiveUserId, PageModel pageModel) {
        QueryWrapper<IMContentEntity> queryWrapper = new QueryWrapper<>();
        //发件人、收件人
        if (!org.codehaus.plexus.util.StringUtils.isEmpty(sendUserId) && !org.codehaus.plexus.util.StringUtils.isEmpty(receiveUserId)) {
            queryWrapper.lambda().and(wrapper -> {
                wrapper.eq(IMContentEntity::getSendUserId, sendUserId);
                wrapper.eq(IMContentEntity::getReceiveUserId, receiveUserId);
                wrapper.or().eq(IMContentEntity::getSendUserId, receiveUserId);
                wrapper.eq(IMContentEntity::getReceiveUserId, sendUserId);
            });
            queryWrapper.lambda().and(wrapper -> {
                wrapper.isNull(IMContentEntity::getSendDeleteMark);
                wrapper.or().ne(IMContentEntity::getSendDeleteMark,receiveUserId);
//                wrapper.ne(ImContentEntity::getDeleteMark, 1);
            });
        }
        //关键字查询
        if (pageModel != null && pageModel.getKeyword() != null) {
            queryWrapper.lambda().like(IMContentEntity::getContent, pageModel.getKeyword());
        }
        //排序
        pageModel.setSidx("F_SendTime");
        if (StringUtils.isEmpty(pageModel.getSidx())) {
            queryWrapper.lambda().orderByDesc(IMContentEntity::getSendTime);
        } else {
            queryWrapper = "asc".equals(pageModel.getSord().toLowerCase()) ? queryWrapper.orderByAsc(pageModel.getSidx()) : queryWrapper.orderByDesc(pageModel.getSidx());
        }
        Page<IMContentEntity> page = new Page<>(pageModel.getPage(), pageModel.getRows());
        IPage<IMContentEntity> userIPage = this.page(page, queryWrapper);
        return pageModel.setData(userIPage.getRecords(), page.getTotal());
    }

    @Override
    public List<IMContentEntity> getMessageList(PaginationImRecordModel imRecordModel) {
        QueryWrapper<IMContentEntity> queryWrapper = new QueryWrapper<>();
        //发件人、收件人
        if (!org.codehaus.plexus.util.StringUtils.isEmpty(imRecordModel.getToUserId()) && !org.codehaus.plexus.util.StringUtils.isEmpty(imRecordModel.getFormUserId())) {
            queryWrapper.lambda().and(wrapper -> {
                wrapper.eq(IMContentEntity::getSendUserId, imRecordModel.getToUserId());
                wrapper.eq(IMContentEntity::getReceiveUserId, imRecordModel.getFormUserId());
                wrapper.or().eq(IMContentEntity::getSendUserId, imRecordModel.getFormUserId());
                wrapper.eq(IMContentEntity::getReceiveUserId, imRecordModel.getToUserId());
            });
        }
        //关键字查询
        if (imRecordModel != null && imRecordModel.getKeyword() != null) {
            queryWrapper.lambda().like(IMContentEntity::getContent, imRecordModel.getKeyword());
        }
        //排序
        imRecordModel.setSidx("F_SendTime");
        if (StringUtils.isEmpty(imRecordModel.getSidx())) {
            queryWrapper.lambda().orderByDesc(IMContentEntity::getSendTime);
        } else {
            queryWrapper = "asc".equals(imRecordModel.getSort().toLowerCase()) ? queryWrapper.orderByAsc(imRecordModel.getSort()) : queryWrapper.orderByDesc(imRecordModel.getSidx());
        }
//        queryWrapper.lambda().orderByDesc(IMContentEntity::getSendTime);
        Page<IMContentEntity> page = new Page<>(imRecordModel.getCurrentPage(), imRecordModel.getPageSize());
        IPage<IMContentEntity> userIPage = this.page(page, queryWrapper);
        return imRecordModel.setData(userIPage.getRecords(), page.getTotal());
    }

    @Override
    public List<IMUnreadNumModel> getUnreadList(String receiveUserId) {
        List<IMUnreadNumModel> list = this.baseMapper.getUnreadList(receiveUserId);
        List<IMUnreadNumModel> list1 = this.baseMapper.getUnreadLists(receiveUserId);
        for (IMUnreadNumModel item : list) {
            IMUnreadNumModel defaultItem = list1.stream().filter(q -> q.getSendUserId().equals(item.getSendUserId())).findFirst().get();
            item.setDefaultMessage(defaultItem.getDefaultMessage());
            item.setDefaultMessageType(defaultItem.getDefaultMessageType());
            item.setDefaultMessageTime(defaultItem.getDefaultMessageTime());
        }
        return list;
    }

    @Override
    public int getUnreadCount(String sendUserId, String receiveUserId) {
        QueryWrapper<IMContentEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(IMContentEntity::getSendUserId, sendUserId).eq(IMContentEntity::getReceiveUserId, receiveUserId).eq(IMContentEntity::getState, 0);
        return (int)this.count(queryWrapper);
    }

    @Override
    public void sendMessage(String sendUserId, String receiveUserId, String message, String messageType) {
        IMContentEntity entity = new IMContentEntity();
        entity.setId(RandomUtil.uuId());
        entity.setSendUserId(sendUserId);
        entity.setSendTime(new Date());
        entity.setReceiveUserId(receiveUserId);
        entity.setState(0);
        entity.setContent(message);
        entity.setContentType(messageType);
        this.save(entity);

        //写入到会话表中
        ImReplySavaModel imReplySavaModel = new ImReplySavaModel(sendUserId, receiveUserId, entity.getSendTime());
        ImReplyEntity imReplyEntity = JsonUtil.getJsonToBean(imReplySavaModel, ImReplyEntity.class);
        imReplyService.savaImReply(imReplyEntity);
    }

    @Override
    public void readMessage(String sendUserId, String receiveUserId) {
        QueryWrapper<IMContentEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(IMContentEntity::getSendUserId, sendUserId);
        queryWrapper.lambda().eq(IMContentEntity::getReceiveUserId, receiveUserId);
        queryWrapper.lambda().eq(IMContentEntity::getState, 0);
        List<IMContentEntity> list = this.list(queryWrapper);
        for (IMContentEntity entity : list) {
            entity.setState(1);
            entity.setReceiveTime(new Date());
            this.updateById(entity);
        }
    }

    @Bean
    @LoadBalanced
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Override
    public boolean deleteChatRecord(String sendUserId, String receiveUserId) {
        QueryWrapper<IMContentEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().and(t-> {
            t.eq(IMContentEntity::getSendUserId, receiveUserId)
                    .eq(IMContentEntity::getReceiveUserId, sendUserId).or();
            t.eq(IMContentEntity::getReceiveUserId, receiveUserId)
                    .eq(IMContentEntity::getSendUserId, sendUserId);
        });
        List<IMContentEntity> list = this.list(queryWrapper);
        for (IMContentEntity entity : list) {
            if(entity.getSendDeleteMark()!=null){
                if(!entity.getSendDeleteMark().equals(sendUserId)) {
                    entity.setDeleteMark(1);
                    this.updateById(entity);
                }
            }
            entity.setSendDeleteMark(sendUserId);
            this.updateById(entity);
        }
        QueryWrapper<IMContentEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(IMContentEntity::getDeleteMark,1);
        this.remove(wrapper);
        return false;
    }

}
