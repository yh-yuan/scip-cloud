package scip.engine.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.dynamic.datasource.annotation.DSTransactional;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.engine.entity.FlowTemplateJsonEntity;
import scip.engine.mapper.FlowTemplateJsonMapper;
import scip.engine.model.flowengine.shuntjson.childnode.ChildNode;
import scip.engine.model.flowengine.shuntjson.childnode.MsgConfig;
import scip.engine.model.flowengine.shuntjson.childnode.Properties;
import scip.engine.model.flowengine.shuntjson.nodejson.ChildNodeList;
import scip.engine.model.flowengine.shuntjson.nodejson.ConditionList;
import scip.engine.model.flowtemplatejson.FlowTemplateJsonPage;
import scip.engine.util.FlowJsonUtil;
import scip.base.UserInfo;
import scip.constant.MsgCode;
import scip.engine.service.FlowTemplateJsonService;
import scip.engine.util.ServiceAllUtil;
import scip.entity.FlowFormEntity;
import scip.exception.WorkFlowException;
import scip.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 流程引擎
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Service
public class FlowTemplateJsonServiceImpl extends ServiceImpl<FlowTemplateJsonMapper, FlowTemplateJsonEntity> implements FlowTemplateJsonService {

    @Autowired
    private UserProvider userProvider;
    @Autowired
    private ServiceAllUtil serviceUtil;

    @Override
    public List<FlowTemplateJsonEntity> getMonitorList() {
        UserInfo userInfo = userProvider.get();
        QueryWrapper<FlowTemplateJsonEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowTemplateJsonEntity::getCreatorUserId,userInfo.getUserId());
        queryWrapper.lambda().select(FlowTemplateJsonEntity::getTemplateId);
        return this.list(queryWrapper);
    }

    @Override
    public List<FlowTemplateJsonEntity> getTemplateList(List<String> id) {
        List<FlowTemplateJsonEntity> list = new ArrayList<>();
        if (id.size() > 0) {
            QueryWrapper<FlowTemplateJsonEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().in(FlowTemplateJsonEntity::getTemplateId, id);
            queryWrapper.lambda().orderByDesc(FlowTemplateJsonEntity::getDeleteMark);
            list = this.list(queryWrapper);
        }
        return list;
    }

    @Override
    public List<FlowTemplateJsonEntity> getTemplateJsonList(List<String> id) {
        List<FlowTemplateJsonEntity> list = new ArrayList<>();
        if (id.size() > 0) {
            QueryWrapper<FlowTemplateJsonEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().in(FlowTemplateJsonEntity::getId, id);
            queryWrapper.lambda().orderByDesc(FlowTemplateJsonEntity::getDeleteMark);
            list = this.list(queryWrapper);
        }
        return list;
    }

    @Override
    public List<FlowTemplateJsonEntity> getListPage(FlowTemplateJsonPage pagination) {
        QueryWrapper<FlowTemplateJsonEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowTemplateJsonEntity::getTemplateId, pagination.getTemplateId());
        //关键字（流程名称、流程编码）
        String keyWord = pagination.getKeyword() != null ? pagination.getKeyword() : null;
        if (ObjectUtil.isNotEmpty(keyWord)) {
            queryWrapper.lambda().like(FlowTemplateJsonEntity::getVersion, keyWord);
        }
        //日期范围（近7天、近1月、近3月、自定义）
        String startTime = pagination.getStartTime() != null ? pagination.getStartTime() : null;
        String endTime = pagination.getEndTime() != null ? pagination.getEndTime() : null;
        if (ObjectUtil.isNotEmpty(startTime) && ObjectUtil.isNotEmpty(endTime)) {
            Date startTimes = DateUtil.stringToDate(DateUtil.daFormatYmd(Long.parseLong(startTime)) + " 00:00:00");
            Date endTimes = DateUtil.stringToDate(DateUtil.daFormatYmd(Long.parseLong(endTime)) + " 23:59:59");
            queryWrapper.lambda().between(FlowTemplateJsonEntity::getCreatorTime, startTimes, endTimes);
        }
        queryWrapper.lambda().orderByDesc(FlowTemplateJsonEntity::getEnabledMark);
        Page<FlowTemplateJsonEntity> page = new Page<>(pagination.getCurrentPage(), pagination.getPageSize());
        IPage<FlowTemplateJsonEntity> userPage = this.page(page, queryWrapper);
        return pagination.setData(userPage.getRecords(), page.getTotal());
    }

    @Override
    public FlowTemplateJsonEntity getIsMain(String id) throws WorkFlowException {
        QueryWrapper<FlowTemplateJsonEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowTemplateJsonEntity::getTemplateId, id);
        queryWrapper.lambda().eq(FlowTemplateJsonEntity::getEnabledMark, 1);
        FlowTemplateJsonEntity templateJsonEntity = this.getOne(queryWrapper);
        if (templateJsonEntity == null) {
            throw new WorkFlowException(MsgCode.WF113.get());
        }
        return templateJsonEntity;
    }

    @Override
    public List<FlowTemplateJsonEntity> getMainList(List<String> templaIdList) {
        List<FlowTemplateJsonEntity> list = new ArrayList<>();
        if (templaIdList.size() > 0) {
            QueryWrapper<FlowTemplateJsonEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().in(FlowTemplateJsonEntity::getTemplateId, templaIdList);
            queryWrapper.lambda().eq(FlowTemplateJsonEntity::getEnabledMark, 1);
            queryWrapper.lambda().select(FlowTemplateJsonEntity::getTemplateId, FlowTemplateJsonEntity::getId);
            list.addAll(this.list(queryWrapper));
        }
        return list;
    }

    @Override
    public FlowTemplateJsonEntity getInfo(String id) throws WorkFlowException {
        QueryWrapper<FlowTemplateJsonEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowTemplateJsonEntity::getId, id);
        FlowTemplateJsonEntity templateJsonEntity = this.getOne(queryWrapper);
        if (templateJsonEntity == null) {
            throw new WorkFlowException(MsgCode.WF113.get());
        }
        return templateJsonEntity;
    }

    @Override
    public void create(FlowTemplateJsonEntity entity) {
        if (entity.getId() == null) {
            entity.setId(RandomUtil.uuId());
        }
        entity.setCreatorTime(new Date());
        entity.setCreatorUserId(userProvider.get().getUserId());
        this.save(entity);
    }

    @Override
    public void update(String id, FlowTemplateJsonEntity entity) {
        entity.setId(id);
        entity.setLastModifyTime(new Date());
        entity.setLastModifyUserId(userProvider.get().getUserId());
        this.updateById(entity);
    }

    @Override
    public void delete(FlowTemplateJsonEntity entity) {
        if (entity != null) {
            this.removeById(entity.getId());
        }
    }

    @Override
    public void deleteFormFlowId(FlowTemplateJsonEntity entity) {
        if (entity != null) {
            List<FlowFormEntity> flowIdList = serviceUtil.getFlowIdList(entity.getId());
            for (FlowFormEntity formEntity : flowIdList) {
                formEntity.setFlowId(null);
                serviceUtil.updateForm(formEntity);
            }
            this.removeById(entity.getId());
        }
    }

    @Override
    public List<FlowTemplateJsonEntity> getListAll(List<String> id) {
        QueryWrapper<FlowTemplateJsonEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowTemplateJsonEntity::getEnabledMark, 1);
        queryWrapper.lambda().and(w -> w.eq(FlowTemplateJsonEntity::getVisibleType, 0).or(!id.isEmpty()).in(!id.isEmpty(), FlowTemplateJsonEntity::getId, id));
        queryWrapper.lambda().select(FlowTemplateJsonEntity::getId, FlowTemplateJsonEntity::getTemplateId);
        List<FlowTemplateJsonEntity> list = this.list(queryWrapper);
        return list;
    }

    @Override
    @DSTransactional
    public void templateJsonMajor(String id) throws WorkFlowException {
        FlowTemplateJsonEntity templateJson = getInfo(id);
        if (StringUtil.isEmpty(templateJson.getFlowTemplateJson())) {
            throw new WorkFlowException("主版本没有内容");
        }
        List<FlowTemplateJsonEntity> list = getTemplateList(new ArrayList() {{
            add(templateJson.getTemplateId());
        }});
        for (FlowTemplateJsonEntity entity : list) {
            if(entity.getEnabledMark()==1 || entity.getId().equals(templateJson.getId())) {
                entity.setEnabledMark(entity.getId().equals(templateJson.getId()) ? 1 : 0);
                this.update(entity.getId(),entity);
            }
        }
    }

    @Override
    public List<FlowTemplateJsonEntity> getListByFormId(String formId) {
        QueryWrapper<FlowTemplateJsonEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().like(FlowTemplateJsonEntity::getFlowTemplateJson, formId);
        List<FlowTemplateJsonEntity> list = this.list(queryWrapper);
        List<FlowTemplateJsonEntity> listRes=new ArrayList<>();
        for (FlowTemplateJsonEntity entity : list) {
            ChildNode childNodeAll = JsonUtil.getJsonToBean(entity.getFlowTemplateJson(), ChildNode.class);
            List<ChildNode> chilNodeList=new ArrayList<>();
            //递归获取全部节点
            FlowJsonUtil.childListAll(childNodeAll,chilNodeList);
            for(ChildNode childNode:chilNodeList){
                Properties properties = childNode.getProperties();
                if(formId.equals(properties.getFormId())){
                    listRes.add(entity);
                }
            }
        }
        return listRes;
    }

    @Override
    public List<String> sendMsgConfigList(FlowTemplateJsonEntity engine) {
        List<String> sendConfigList = new ArrayList<>();
        ChildNode childNodeAll = JsonUtil.getJsonToBean(engine.getFlowTemplateJson(), ChildNode.class);
        //获取流程节点
        List<ChildNodeList> nodeListAll = new ArrayList<>();
        List<ConditionList> conditionListAll = new ArrayList<>();
        //递归获取条件数据和节点数据
        FlowJsonUtil.getTemplateAll(childNodeAll, nodeListAll, conditionListAll);
        for (ChildNodeList childNode : nodeListAll) {
            Properties properties = childNode.getProperties();
            MsgConfig waitMsgConfig = properties.getWaitMsgConfig();
            MsgConfig endMsgConfig = properties.getEndMsgConfig();
            MsgConfig approveMsgConfig = properties.getApproveMsgConfig();
            MsgConfig rejectMsgConfig = properties.getRejectMsgConfig();
            MsgConfig copyMsgConfig = properties.getCopyMsgConfig();
            MsgConfig launchMsgConfig = properties.getLaunchMsgConfig();
            MsgConfig overtimeMsgConfig = properties.getOvertimeMsgConfig();
            MsgConfig noticeMsgConfig = properties.getNoticeMsgConfig();
            //流程代办
            if(1==waitMsgConfig.getOn()){
                if(StringUtil.isNotBlank(waitMsgConfig.getMsgId())){
                    sendConfigList.add(waitMsgConfig.getMsgId());
                }
            }
            //流程结束
            if(1==endMsgConfig.getOn()){
                if(StringUtil.isNotBlank(endMsgConfig.getMsgId())){
                    sendConfigList.add(endMsgConfig.getMsgId());
                }
            }
            //节点同意
            if(1==approveMsgConfig.getOn()){
                if(StringUtil.isNotBlank(approveMsgConfig.getMsgId())){
                    sendConfigList.add(approveMsgConfig.getMsgId());
                }
            }
            //节点拒绝
            if(1==rejectMsgConfig.getOn()){
                if(StringUtil.isNotBlank(rejectMsgConfig.getMsgId())){
                    sendConfigList.add(rejectMsgConfig.getMsgId());
                }
            }
            //节点抄送
            if(1==copyMsgConfig.getOn()){
                if(StringUtil.isNotBlank(copyMsgConfig.getMsgId())){
                    sendConfigList.add(copyMsgConfig.getMsgId());
                }
            }
            //子流程
            if(1==launchMsgConfig.getOn()){
                if(StringUtil.isNotBlank(launchMsgConfig.getMsgId())){
                    sendConfigList.add(launchMsgConfig.getMsgId());
                }
            }
            //超时
            if(1==overtimeMsgConfig.getOn()){
                if(StringUtil.isNotBlank(overtimeMsgConfig.getMsgId())){
                    sendConfigList.add(overtimeMsgConfig.getMsgId());
                }
            }
            //提醒
            if(1==noticeMsgConfig.getOn()){
                if(StringUtil.isNotBlank(waitMsgConfig.getMsgId())){
                    sendConfigList.add(noticeMsgConfig.getMsgId());
                }
            }
        }
        sendConfigList = sendConfigList.stream().distinct().collect(Collectors.toList());
        return sendConfigList;
    }
}
