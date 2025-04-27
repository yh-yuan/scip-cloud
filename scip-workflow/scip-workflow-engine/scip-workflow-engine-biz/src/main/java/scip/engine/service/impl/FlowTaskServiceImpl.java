package scip.engine.service.impl;


import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import scip.base.UserInfo;
import scip.constant.MsgCode;
import scip.database.util.DataSourceUtil;
import scip.database.util.DbTypeUtil;
import scip.engine.entity.*;
import scip.engine.enums.FlowTaskStatusEnum;
import scip.engine.mapper.FlowTaskMapper;
import scip.engine.mapper.FlowTaskOperatorRecordMapper;
import scip.engine.model.flowbefore.FlowBatchModel;
import scip.engine.model.flowengine.FlowOperatordModel;
import scip.engine.model.flowengine.FlowTaskOperatorVO;
import scip.engine.model.flowmonitor.FlowMonitorListVO;
import scip.engine.model.flowtask.FlowTaskListModel;
import scip.engine.model.flowtask.PaginationFlowTask;
import scip.engine.service.*;
import scip.engine.util.FlowNature;
import scip.engine.util.FlowTaskUtil;
import scip.engine.util.ServiceAllUtil;
import scip.exception.WorkFlowException;
import scip.permission.entity.UserRelationEntity;
import scip.util.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 流程任务
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Slf4j
@Service
public class FlowTaskServiceImpl extends ServiceImpl<FlowTaskMapper, FlowTaskEntity> implements FlowTaskService {

    @Autowired
    private UserProvider userProvider;
    @Autowired
    private ServiceAllUtil serviceUtil;
    @Autowired
    private FlowTemplateJsonService flowTemplateJsonService;
    @Autowired
    private FlowDelegateService flowDelegateService;
    @Autowired
    private FlowTaskNodeService flowTaskNodeService;
    @Autowired
    private FlowTaskOperatorService flowTaskOperatorService;
    @Autowired
    private FlowEngineVisibleService flowEngineVisibleService;
    @Autowired
    private FlowOperatorUserService flowOperatorUserService;
    @Autowired
    private FlowRejectDataService flowRejectDataService;
    @Autowired
    private FlowTaskOperatorRecordService flowTaskOperatorRecordService;
    @Autowired
    private FlowTaskCirculateService flowTaskCirculateService;
    @Autowired
    private DataSourceUtil dataSourceUtil;

    @Autowired
    private FlowTaskUtil flowTaskUtil;

    @Autowired
    private FlowTaskOperatorRecordMapper  flowTaskoperatorrecordMapper;

    @Override
    public List<FlowMonitorListVO> getMonitorList(PaginationFlowTask paginationFlowTask) {
        // 定义变量判断是否需要使用修改时间倒序
        boolean flag = false;
        UserInfo userInfo = userProvider.get();
        QueryWrapper<FlowTaskEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().select(FlowTaskEntity::getId).gt(FlowTaskEntity::getStatus, FlowTaskStatusEnum.Draft.getCode());
        if (!userInfo.getIsAdministrator()) {
            List<FlowEngineVisibleEntity> visibleFlowList = flowEngineVisibleService.getVisibleFlowList(userInfo.getUserId(), "2");
            List<String> tempId = visibleFlowList.stream().map(FlowEngineVisibleEntity::getFlowId).collect(Collectors.toList());
            tempId.addAll(flowTemplateJsonService.getMonitorList().stream().map(FlowTemplateJsonEntity::getTemplateId).collect(Collectors.toList()));
            if (tempId.size() == 0) {
                return new ArrayList<>();
            }
            queryWrapper.lambda().in(FlowTaskEntity::getTemplateId, tempId);
        }
        //关键字（流程名称、流程编码）
        String keyWord = paginationFlowTask.getKeyword() != null ? paginationFlowTask.getKeyword() : null;
        if (ObjectUtil.isNotEmpty(keyWord)) {
            flag = true;
            queryWrapper.lambda().and(
                    t -> t.like(FlowTaskEntity::getEnCode, keyWord)
                            .or().like(FlowTaskEntity::getFullName, keyWord)
            );
        }
        //日期范围（近7天、近1月、近3月、自定义）
        String startTime = paginationFlowTask.getStartTime() != null ? paginationFlowTask.getStartTime() : null;
        String endTime = paginationFlowTask.getEndTime() != null ? paginationFlowTask.getEndTime() : null;
        if (ObjectUtil.isNotEmpty(startTime) && ObjectUtil.isNotEmpty(endTime)) {
            flag = true;
            Date startTimes = DateUtil.stringToDate(DateUtil.daFormatYmd(Long.parseLong(startTime)) + " 00:00:00");
            Date endTimes = DateUtil.stringToDate(DateUtil.daFormatYmd(Long.parseLong(endTime)) + " 23:59:59");
            queryWrapper.lambda().between(FlowTaskEntity::getCreatorTime, startTimes, endTimes);
        }
        //流程状态
        Integer status = paginationFlowTask.getStatus() != null ? paginationFlowTask.getStatus() : null;
        if (ObjectUtil.isNotEmpty(status)) {
            flag = true;
            queryWrapper.lambda().eq(FlowTaskEntity::getStatus, status);
        }
        //所属流程
        String flowId = paginationFlowTask.getFlowId() != null ? paginationFlowTask.getFlowId() : null;
        if (ObjectUtil.isNotEmpty(flowId)) {
            flag = true;
            queryWrapper.lambda().eq(FlowTaskEntity::getTemplateId, flowId);
        }
        //所属分类
        String flowCategory = paginationFlowTask.getFlowCategory() != null ? paginationFlowTask.getFlowCategory() : null;
        if (ObjectUtil.isNotEmpty(flowCategory)) {
            flag = true;
            queryWrapper.lambda().eq(FlowTaskEntity::getFlowCategory, flowCategory);
        }
        //发起人员
        String creatorUserId = paginationFlowTask.getCreatorUserId() != null ? paginationFlowTask.getCreatorUserId() : null;
        if (ObjectUtil.isNotEmpty(creatorUserId)) {
            flag = true;
            queryWrapper.lambda().eq(FlowTaskEntity::getCreatorUserId, creatorUserId);
        }
        //紧急程度
        Integer flowUrgent = paginationFlowTask.getFlowUrgent() != null ? paginationFlowTask.getFlowUrgent() : null;
        if (ObjectUtil.isNotEmpty(flowUrgent)) {
            flag = true;
            queryWrapper.lambda().eq(FlowTaskEntity::getFlowUrgent, flowUrgent);
        }
        // 系统id
        String systemId = paginationFlowTask.getSystemId() != null ? paginationFlowTask.getSystemId() : null;
        if (ObjectUtil.isNotEmpty(systemId)) {
            flag = true;
            queryWrapper.lambda().eq(FlowTaskEntity::getSystemId, systemId);
        }
        //排序
//        if ("desc".equals(paginationFlowTask.getSort().toLowerCase())) {
//            queryWrapper.lambda().orderByDesc(FlowTaskEntity::getCreatorTime);
//        } else {
        queryWrapper.lambda().orderByAsc(FlowTaskEntity::getSortCode).orderByDesc(FlowTaskEntity::getCreatorTime);
//        }
        if (flag) {
            queryWrapper.lambda().orderByDesc(FlowTaskEntity::getLastModifyTime);
        }
        Page<FlowTaskEntity> page = new Page<>(paginationFlowTask.getCurrentPage(), paginationFlowTask.getPageSize());
        IPage<FlowTaskEntity> flowTaskEntityPage = this.page(page, queryWrapper);
        if (!flowTaskEntityPage.getRecords().isEmpty()) {
            List<String> ids = flowTaskEntityPage.getRecords().stream().map(m -> m.getId()).collect(Collectors.toList());
            queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().in(FlowTaskEntity::getId, ids);
            //排序
            queryWrapper.lambda().orderByAsc(FlowTaskEntity::getSortCode).orderByDesc(FlowTaskEntity::getCreatorTime);
            if (flag) {
                queryWrapper.lambda().orderByDesc(FlowTaskEntity::getLastModifyTime);
            }
            flowTaskEntityPage.setRecords(this.list(queryWrapper));
        }
        List<FlowTaskEntity> flowTaskEntities = paginationFlowTask.setData(flowTaskEntityPage.getRecords(), page.getTotal());
        List<FlowMonitorListVO> res = JsonUtil.getJsonToList(flowTaskEntities, FlowMonitorListVO.class);
        flowTaskUtil.setSystemNameAndLastOperatorUser1(res);
        return res;
    }

    @Override
    public List<FlowTaskEntity> getLaunchList(PaginationFlowTask paginationFlowTask) {
        QueryWrapper<FlowTaskEntity> queryWrapper = new QueryWrapper<>();
        String userId = userProvider.get().getUserId();
        if (paginationFlowTask.getDelegateType()) {
            queryWrapper.lambda().select(FlowTaskEntity::getId).eq(FlowTaskEntity::getDelegateUser, userId);
        } else {
            queryWrapper.lambda().select(FlowTaskEntity::getId).eq(FlowTaskEntity::getCreatorUserId, userId);
        }
        //关键字（流程名称、流程编码）
        String keyWord = paginationFlowTask.getKeyword() != null ? paginationFlowTask.getKeyword() : null;
        if (ObjectUtil.isNotEmpty(keyWord)) {
            queryWrapper.lambda().and(
                    t -> t.like(FlowTaskEntity::getEnCode, keyWord)
                            .or().like(FlowTaskEntity::getFullName, keyWord)
            );
        }
        //日期范围（近7天、近1月、近3月、自定义）
        String startTime = paginationFlowTask.getStartTime() != null ? paginationFlowTask.getStartTime() : null;
        String endTime = paginationFlowTask.getEndTime() != null ? paginationFlowTask.getEndTime() : null;
        if (ObjectUtil.isNotEmpty(startTime) && ObjectUtil.isNotEmpty(endTime)) {
            Date startTimes = DateUtil.stringToDate(DateUtil.daFormatYmd(Long.parseLong(startTime)) + " 00:00:00");
            Date endTimes = DateUtil.stringToDate(DateUtil.daFormatYmd(Long.parseLong(endTime)) + " 23:59:59");
            queryWrapper.lambda().between(FlowTaskEntity::getCreatorTime, startTimes, endTimes);
        }
        //所属流程
        String flowId = paginationFlowTask.getFlowId() != null ? paginationFlowTask.getFlowId() : null;
        if (ObjectUtil.isNotEmpty(flowId)) {
            queryWrapper.lambda().eq(FlowTaskEntity::getTemplateId, flowId);
        }
        //流程状态
        Integer status = paginationFlowTask.getStatus() != null ? paginationFlowTask.getStatus() : null;
        if (ObjectUtil.isNotEmpty(status)) {
            queryWrapper.lambda().eq(FlowTaskEntity::getStatus, status);
        }
        //紧急程度
        Integer flowUrgent = paginationFlowTask.getFlowUrgent() != null ? paginationFlowTask.getFlowUrgent() : null;
        if (ObjectUtil.isNotEmpty(flowUrgent)) {
            queryWrapper.lambda().eq(FlowTaskEntity::getFlowUrgent, flowUrgent);
        }
        // 系统id
        String systemId = paginationFlowTask.getSystemId() != null ? paginationFlowTask.getSystemId() : null;
        if (ObjectUtil.isNotEmpty(systemId)) {
            queryWrapper.lambda().eq(FlowTaskEntity::getSystemId, systemId);
        }
        //所属分类
        String flowCategory = paginationFlowTask.getFlowCategory() != null ? paginationFlowTask.getFlowCategory() : null;
        if (ObjectUtil.isNotEmpty(flowCategory)) {
            queryWrapper.lambda().eq(FlowTaskEntity::getFlowCategory, flowCategory);
        }
        //排序
        if ("asc".equals(paginationFlowTask.getSort().toLowerCase())) {
            queryWrapper.lambda().orderByAsc(FlowTaskEntity::getStatus).orderByAsc(FlowTaskEntity::getStartTime);
        } else {
            queryWrapper.lambda().orderByAsc(FlowTaskEntity::getStatus).orderByDesc(FlowTaskEntity::getStartTime);
        }
        Page<FlowTaskEntity> page = new Page<>(paginationFlowTask.getCurrentPage(), paginationFlowTask.getPageSize());
        IPage<FlowTaskEntity> flowTaskEntityPage = this.page(page, queryWrapper);
        if (!flowTaskEntityPage.getRecords().isEmpty()) {
            List<String> ids = flowTaskEntityPage.getRecords().stream().map(m -> m.getId()).collect(Collectors.toList());
            queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().in(FlowTaskEntity::getId, ids);
            //排序
            if ("asc".equals(paginationFlowTask.getSort().toLowerCase())) {
                queryWrapper.lambda().orderByAsc(FlowTaskEntity::getStatus).orderByAsc(FlowTaskEntity::getStartTime);
            } else {
                queryWrapper.lambda().orderByAsc(FlowTaskEntity::getStatus).orderByDesc(FlowTaskEntity::getStartTime);
            }
            flowTaskEntityPage.setRecords(this.list(queryWrapper));
        }
        return paginationFlowTask.setData(flowTaskEntityPage.getRecords(), page.getTotal());
    }

    @Override
    public List<FlowTaskListModel> getWaitList(PaginationFlowTask paginationFlowTask) {
        List<FlowTaskListModel> result = getWaitListAll(paginationFlowTask);
        //返回数据
        return paginationFlowTask.setData(PageUtil.getListPage((int) paginationFlowTask.getCurrentPage(), (int) paginationFlowTask.getPageSize(), result), result.size());
    }

    @Override
    public List<FlowTaskListModel> getBatchWaitList(PaginationFlowTask paginationFlowTask) {
        paginationFlowTask.setIsBatch(1);
        List<FlowTaskListModel> result = getWaitListAll(paginationFlowTask);
        //返回数据
        return paginationFlowTask.setData(PageUtil.getListPage((int) paginationFlowTask.getCurrentPage(), (int) paginationFlowTask.getPageSize(), result), result.size());
    }

    @Override
    public List<FlowTaskListModel> getWaitListAll(PaginationFlowTask paginationFlowTask) {
        String userId = userProvider.get().getUserId();
        Map<String, Object> map = new HashMap<>();
        List<String> handleId = new ArrayList<>();
        List<FlowDelegateEntity> flowDelegateList = flowDelegateService.getUser(userId);
        for (FlowDelegateEntity entity : flowDelegateList) {
            handleId.add(entity.getUserId());
        }
        handleId.add(userId);
        //代办人
        map.put("handleId", handleId);
        //关键字（流程名称、流程编码）
        String keyWord = paginationFlowTask.getKeyword() != null ? paginationFlowTask.getKeyword() : null;
        if (ObjectUtil.isNotEmpty(keyWord)) {
            map.put("keyWord", "%" + keyWord + "%");
        }
        //日期范围（近7天、近1月、近3月、自定义）
        String startTime = paginationFlowTask.getStartTime() != null ? paginationFlowTask.getStartTime() : null;
        String endTime = paginationFlowTask.getEndTime() != null ? paginationFlowTask.getEndTime() : null;
        if (ObjectUtil.isNotEmpty(startTime) && ObjectUtil.isNotEmpty(endTime)) {
            String startTimes = DateUtil.daFormatYmd(Long.parseLong(startTime)) + " 00:00:00";
            String endTimes = DateUtil.daFormatYmd(Long.parseLong(endTime)) + " 23:59:59";
            map.put("startTime", startTimes);
            map.put("endTime", endTimes);
            if (DbTypeUtil.checkOracle(dataSourceUtil)) {
                map.put("oracle", '1');
            }
        }
        //所属流程
        String flowId = paginationFlowTask.getFlowId() != null ? paginationFlowTask.getFlowId() : null;
        map.put("flowId", flowId);
        //所属分类
        String flowCategory = paginationFlowTask.getFlowCategory() != null ? paginationFlowTask.getFlowCategory() : null;
        map.put("flowCategory", flowCategory);
        //发起人员
        String creatorUserId = paginationFlowTask.getCreatorUserId() != null ? paginationFlowTask.getCreatorUserId() : null;
        map.put("creatorUserId", creatorUserId);
        //节点编码
        String nodeCode = paginationFlowTask.getNodeCode() != null ? paginationFlowTask.getNodeCode() : null;
        map.put("nodeCode", nodeCode);
        //是否批量
        Integer isBatch = paginationFlowTask.getIsBatch() != null ? paginationFlowTask.getIsBatch() : null;
        map.put("isBatch", isBatch);
        //紧急程度
        Integer flowUrgent = paginationFlowTask.getFlowUrgent() != null ? paginationFlowTask.getFlowUrgent() : null;
        map.put("flowUrgent", flowUrgent);
        //系统id
        map.put("systemId", paginationFlowTask.getSystemId());
        List<FlowTaskListModel> data = this.baseMapper.getWaitList(map);
        List<FlowTaskListModel> result = new LinkedList<>();
        for (FlowTaskListModel entity : data) {
            List<Date> list = StringUtil.isNotEmpty(entity.getDescription()) ? JsonUtil.getJsonToList(entity.getDescription(), Date.class) : new ArrayList<>();
            boolean isuser = entity.getHandleId().equals(userId);
            entity.setFullName(!isuser ? entity.getFullName() + "(委托)" : entity.getFullName());
            List<FlowDelegateEntity> flowList = flowDelegateList.stream().filter(t -> (StringUtil.isNotEmpty(t.getFlowId()) && t.getFlowId().contains(entity.getTemplateId()) || StringUtil.isEmpty(t.getFlowId()))).collect(Collectors.toList());
            //判断是否有自己审核
            boolean delegate = !isuser ? flowList.stream().filter(t -> t.getUserId().equals(entity.getHandleId())).count() > 0 : true;
            if (delegate) {
                result.add(entity);
                Date date = new Date();
                boolean del = list.stream().filter(t -> t.getTime() > date.getTime()).count() > 0;
                if (del) {
                    result.remove(entity);
                }
            }
        }
        flowTaskUtil.setSystemNameAndLastOperatorUser(result);
        return result;
    }

    @Override
    public List<FlowTaskListModel> getTrialList(PaginationFlowTask paginationFlowTask) {
        Map<String, Object> map = new HashMap<>(16);
        String userId = userProvider.get().getUserId();
        map.put("handleId", userId);
        //关键字（流程名称、流程编码）
        String keyWord = paginationFlowTask.getKeyword() != null ? paginationFlowTask.getKeyword() : null;
        if (ObjectUtil.isNotEmpty(keyWord)) {
            map.put("keyWord", "%" + keyWord + "%");
        }
        //日期范围（近7天、近1月、近3月、自定义）
        String startTime = paginationFlowTask.getStartTime() != null ? paginationFlowTask.getStartTime() : null;
        String endTime = paginationFlowTask.getEndTime() != null ? paginationFlowTask.getEndTime() : null;
        if (ObjectUtil.isNotEmpty(startTime) && ObjectUtil.isNotEmpty(endTime)) {
            String startTimes = DateUtil.daFormatYmd(Long.parseLong(startTime)) + " 00:00:00";
            String endTimes = DateUtil.daFormatYmd(Long.parseLong(endTime)) + " 23:59:59";
            map.put("startTime", startTimes);
            map.put("endTime", endTimes);
            if (DbTypeUtil.checkOracle(dataSourceUtil)) {
                map.put("oracle", '1');
            }
        }
        //所属流程
        String flowId = paginationFlowTask.getFlowId() != null ? paginationFlowTask.getFlowId() : null;
        map.put("flowId", flowId);
        //所属分类
        String flowCategory = paginationFlowTask.getFlowCategory() != null ? paginationFlowTask.getFlowCategory() : null;
        map.put("flowCategory", flowCategory);
        //发起人员
        String creatorUserId = paginationFlowTask.getCreatorUserId() != null ? paginationFlowTask.getCreatorUserId() : null;
        map.put("creatorUserId", creatorUserId);
        //紧急程度
        Integer flowUrgent = paginationFlowTask.getFlowUrgent() != null ? paginationFlowTask.getFlowUrgent() : null;
        map.put("flowUrgent", flowUrgent);
        //系统id
        map.put("systemId", paginationFlowTask.getSystemId());
        List<FlowTaskListModel> data = this.baseMapper.getTrialList(map);
        Map<String, List<FlowTaskListModel>> dataAll = data.stream().collect(Collectors.groupingBy(FlowTaskListModel::getThisStepId));
        List<FlowTaskListModel> result = new ArrayList<>();
        for (String key : dataAll.keySet()) {
            List<FlowTaskListModel> flowTaskListModels = dataAll.get(key).stream().sorted(Comparator.comparing(FlowTaskListModel::getCreatorTime).reversed()).collect(Collectors.toList());
            if (flowTaskListModels.size() > 0) {
                result.add(flowTaskListModels.get(0));
            }
        }
        result = result.stream().sorted(Comparator.comparing(FlowTaskListModel::getCreatorTime).reversed()).collect(Collectors.toList());
        flowTaskUtil.setSystemNameAndLastOperatorUser(result);
        return paginationFlowTask.setData(PageUtil.getListPage((int) paginationFlowTask.getCurrentPage(), (int) paginationFlowTask.getPageSize(), result), result.size());
    }

    @Override
    public List<FlowTaskListModel> getTrialList() {
        String userId = userProvider.get().getUserId();
        Map<String, Object> map = new HashMap<>(16);
        map.put("handleId", userId);
        List<FlowTaskListModel> data = this.baseMapper.getTrialList(map);
        return data;
    }

    @Override
    public List<FlowTaskListModel> getWaitListByFlowTask(FlowTaskEntity flowTaskEntity) {
        String userId = userProvider.get().getUserId();
        Map<String, Object> map = new HashMap<>();
        List<String> handleId = new ArrayList<>();
        List<FlowDelegateEntity> flowDelegateList = flowDelegateService.getUser(userId);
        for (FlowDelegateEntity entity : flowDelegateList) {
            handleId.add(entity.getCreatorUserId());
        }
        handleId.add(userId);
        map.put("flowCode", flowTaskEntity.getFlowCode());
        //待办人
        map.put("handleId", handleId);
        List<FlowTaskListModel> data = this.baseMapper.getHandleList(map);
        return data;
    }

    @Override
    public List<FlowTaskEntity> getWaitList() {
        String userId = userProvider.get().getUserId();
        Map<String, Object> map = new HashMap<>();
        List<String> handleId = new ArrayList<>();
        List<FlowDelegateEntity> flowDelegateList = flowDelegateService.getUser(userId);
        for (FlowDelegateEntity entity : flowDelegateList) {
            handleId.add(entity.getCreatorUserId());
        }
        handleId.add(userId);
        //代办人
        map.put("handleId", handleId);
        List<FlowTaskListModel> data = this.baseMapper.getWaitList(map);
        //返回数据
        List<FlowTaskEntity> result = JsonUtil.getJsonToList(data, FlowTaskEntity.class);
        return result;
    }

    @Override
    public List<FlowTaskEntity> getDashboardWaitList() {
        String userId = userProvider.get().getUserId();
        Map<String, Object> map = new HashMap<>();
        List<String> handleId = new ArrayList<>();
        List<FlowDelegateEntity> flowDelegateList = flowDelegateService.getUser(userId);
        for (FlowDelegateEntity entity : flowDelegateList) {
            handleId.add(entity.getCreatorUserId());
        }
        handleId.add(userId);
        //代办人
        map.put("handleId", handleId);
        List<FlowTaskListModel> data = this.baseMapper.getWaitList(map);
        //返回数据
        List<FlowTaskEntity> result = JsonUtil.getJsonToList(data, FlowTaskEntity.class);
        return result;
    }

    @Override
    public List<FlowTaskEntity> getAllWaitList() {
        String userId = userProvider.get().getUserId();
        Map<String, Object> map = new HashMap<>();
        List<String> handleId = new ArrayList<>();
        handleId.add(userId);
        //代办人
        map.put("handleId", handleId);
        List<FlowTaskListModel> data = this.baseMapper.getWaitList(map);
        List<FlowTaskEntity> result = JsonUtil.getJsonToList(data, FlowTaskEntity.class);
        return result;
    }

    @Override
    public List<FlowTaskListModel> getDashboardAllWaitList() {
        String userId = userProvider.get().getUserId();
        Map<String, Object> map = new HashMap<>();
        List<String> handleId = new ArrayList<>();
        handleId.add(userId);
        //代办人
        map.put("handleId", handleId);
        List<FlowTaskListModel> data = this.baseMapper.getWaitList(map);
        if (data.size() > 20) {
            data = data.subList(0, 20);
        }
        flowTaskUtil.setSystemNameAndLastOperatorUser(data);
        return data;
    }

    @Override
    public List<FlowTaskListModel> getCirculateList(PaginationFlowTask paginationFlowTask) {
        String userId = userProvider.get().getUserId();
        Map<String, Object> map = new HashMap<>();
        List<String> objectId = new ArrayList<>();
        objectId.add(userId);
        List<UserRelationEntity> list = serviceUtil.getListByUserIdAll(objectId);
        objectId.addAll(list.stream().map(UserRelationEntity::getObjectId).collect(Collectors.toList()));
        //传阅人员
        map.put("objectId", objectId);
        //关键字（流程名称、流程编码）
        String keyWord = paginationFlowTask.getKeyword() != null ? paginationFlowTask.getKeyword() : null;
        if (ObjectUtil.isNotEmpty(keyWord)) {
            map.put("keyWord", "%" + keyWord + "%");
        }
        //日期范围（近7天、近1月、近3月、自定义）
        String startTime = paginationFlowTask.getStartTime() != null ? paginationFlowTask.getStartTime() : null;
        String endTime = paginationFlowTask.getEndTime() != null ? paginationFlowTask.getEndTime() : null;
        if (ObjectUtil.isNotEmpty(startTime) && ObjectUtil.isNotEmpty(endTime)) {
            String startTimes = DateUtil.daFormatYmd(Long.parseLong(startTime)) + " 00:00:00";
            String endTimes = DateUtil.daFormatYmd(Long.parseLong(endTime)) + " 23:59:59";
            map.put("startTime", startTimes);
            map.put("endTime", endTimes);
            if (DbTypeUtil.checkOracle(dataSourceUtil)) {
                map.put("oracle", '1');
            }
        }
        //所属流程
        String flowId = paginationFlowTask.getFlowId() != null ? paginationFlowTask.getFlowId() : null;
        map.put("flowId", flowId);
        //所属分类
        String flowCategory = paginationFlowTask.getFlowCategory() != null ? paginationFlowTask.getFlowCategory() : null;
        map.put("flowCategory", flowCategory);
        //发起人员
        String creatorUserId = paginationFlowTask.getCreatorUserId() != null ? paginationFlowTask.getCreatorUserId() : null;
        map.put("creatorUserId", creatorUserId);
        //紧急程度
        Integer flowUrgent = paginationFlowTask.getFlowUrgent() != null ? paginationFlowTask.getFlowUrgent() : null;
        map.put("flowUrgent", flowUrgent);
        //系统id
        map.put("systemId", paginationFlowTask.getSystemId());
        List<FlowTaskListModel> data = this.baseMapper.getCirculateList(map);
        flowTaskUtil.setSystemNameAndLastOperatorUser(data);
        return paginationFlowTask.setData(PageUtil.getListPage((int) paginationFlowTask.getCurrentPage(), (int) paginationFlowTask.getPageSize(), data), data.size());
    }

    @Override
    public FlowTaskEntity getInfo(String id) throws WorkFlowException {
        QueryWrapper<FlowTaskEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowTaskEntity::getId, id);
        FlowTaskEntity entity = this.getOne(queryWrapper);
        if (entity == null) {
            throw new WorkFlowException(MsgCode.WF115.get());
        }
        return entity;
    }

    @Override
    public void update(FlowTaskEntity entity) {
        this.updateById(entity);
    }

    @Override
    public void create(FlowTaskEntity entity) {
        this.save(entity);
    }

    @Override
    public void createOrUpdate(FlowTaskEntity entity) {
        this.saveOrUpdate(entity);
    }

    @Override
    public FlowTaskEntity getInfoSubmit(String id, SFunction<FlowTaskEntity, ?>... columns) {
        List<FlowTaskEntity> list = getInfosSubmit(new String[]{id}, columns);
        if (list.isEmpty()) {
            return null;
        }
        return list.get(0);
    }

    @Override
    public List<FlowTaskEntity> getInfosSubmit(String[] ids, SFunction<FlowTaskEntity, ?>... columns) {
        List<FlowTaskEntity> resultList = Collections.emptyList();
        if (ids == null || ids.length == 0) {
            return resultList;
        }
        LambdaQueryWrapper<FlowTaskEntity> queryWrapper = new LambdaQueryWrapper<>();
        if (ids.length == 1) {
            queryWrapper.select(columns).and(
                    t -> t.eq(FlowTaskEntity::getId, ids[0])
            );
            resultList = this.list(queryWrapper);
            if (resultList.isEmpty()) {
                queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.select(columns).and(
                        t -> t.eq(FlowTaskEntity::getProcessId, ids[0])
                );
                resultList = this.list(queryWrapper);
            }
        } else {
            queryWrapper.select(FlowTaskEntity::getId).and(t -> {
                t.in(FlowTaskEntity::getId, ids).or().in(FlowTaskEntity::getProcessId, ids);
            });
            List<String> resultIds = this.listObjs(queryWrapper, t -> t.toString());
            if (!resultIds.isEmpty()) {
                queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.select(columns).in(FlowTaskEntity::getId, resultIds);
                resultList = this.list(queryWrapper);
            }
        }
        return resultList;
    }

    @Override
    public void delete(FlowTaskEntity entity) throws WorkFlowException {
        if (!checkStatus(entity.getStatus())) {
            throw new WorkFlowException(MsgCode.WF116.get());
        } else {
            List<String> idList = new ArrayList() {{
                add(entity.getId());
            }};
            this.deleteAll(idList, true, true);
        }
    }

    @Override
    public void deleteChild(FlowTaskEntity entity) {
        List<FlowTaskEntity> flowTaskList = getChildList(entity.getId(), FlowTaskEntity::getId);
        List<String> idList = flowTaskList.stream().map(FlowTaskEntity::getId).collect(Collectors.toList());
        this.deleteAll(idList, true, true);
    }

    @Override
    public void deleteChildAll(List<String> idAll) {
        this.deleteAll(idAll, true, true);
    }

    @Override
    public void delete(String[] ids) throws WorkFlowException {
        if (ids.length > 0) {
            List<FlowTaskEntity> flowTaskList = getOrderStaList(Arrays.asList(ids));
            List<FlowTaskEntity> del = flowTaskList.stream().filter(t -> t.getFlowType() == 1).collect(Collectors.toList());
            if (del.size() > 0) {
                throw new WorkFlowException(del.get(0).getFullName() + MsgCode.WF117.get());
            }
            List<FlowTaskEntity> child = flowTaskList.stream().filter(t -> !FlowNature.ParentId.equals(t.getParentId()) && StringUtil.isNotEmpty(t.getParentId())).collect(Collectors.toList());
            if (child.size() > 0) {
                throw new WorkFlowException(child.get(0).getFullName() + MsgCode.WF118.get());
            }
            List<String> idList = Arrays.asList(ids);
            this.deleteAll(idList, true, true);
        }
    }

    @Override
    public List<FlowTaskEntity> getTaskList(String id, SFunction<FlowTaskEntity, ?>... columns) {
        QueryWrapper<FlowTaskEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowTaskEntity::getFlowId, id);
        queryWrapper.lambda().select(columns);
        return this.list(queryWrapper);
    }

    @Override
    public List<FlowTaskEntity> getOrderStaList(List<String> id) {
        List<FlowTaskEntity> list = new ArrayList<>();
        if (id.size() > 0) {
            QueryWrapper<FlowTaskEntity> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().in(FlowTaskEntity::getId, id);
            list = this.list(queryWrapper);
        }
        return list;
    }

    @Override
    public List<FlowTaskEntity> getChildList(String id, SFunction<FlowTaskEntity, ?>... columns) {
        QueryWrapper<FlowTaskEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().select(columns).in(FlowTaskEntity::getParentId, id);
        return this.list(queryWrapper);
    }

    @Override
    public List<FlowTaskEntity> getTemplateIdList(String tempId) {
        QueryWrapper<FlowTaskEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowTaskEntity::getTemplateId, tempId);
        queryWrapper.lambda().select(FlowTaskEntity::getId);
        return this.list(queryWrapper);
    }

    @Override
    public List<FlowTaskEntity> getFlowList(String flowId) {
        QueryWrapper<FlowTaskEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowTaskEntity::getFlowId, flowId);
        queryWrapper.lambda().select(FlowTaskEntity::getId);
        return list(queryWrapper);
    }

    @Override
    public List<FlowBatchModel> batchFlowSelector() {
        List<FlowTaskOperatorEntity> operatorList = flowTaskOperatorService.getBatchList();
        List<String> taskIdList = operatorList.stream().map(FlowTaskOperatorEntity::getTaskId).collect(Collectors.toList());
        List<FlowTaskEntity> taskList = getOrderStaList(taskIdList);
        Map<String, List<FlowTaskEntity>> flowIdList = taskList.stream().filter(t -> ObjectUtil.isNotEmpty(t.getIsBatch()) && t.getIsBatch() == 1).collect(Collectors.groupingBy(FlowTaskEntity::getTemplateId));
        List<FlowBatchModel> batchFlowList = new ArrayList<>();
        for (String key : flowIdList.keySet()) {
            List<FlowTaskEntity> flowTaskList = flowIdList.get(key);
            List<String> flowTask = flowTaskList.stream().map(FlowTaskEntity::getId).collect(Collectors.toList());
            List<FlowTemplateJsonEntity> templateJsonList = flowTemplateJsonService.getTemplateJsonList(flowTaskList.stream().map(FlowTaskEntity::getFlowId).collect(Collectors.toList()));
            if (flowTaskList.size() > 0) {
                String flowName = flowTaskList.stream().map(FlowTaskEntity::getFlowName).distinct().collect(Collectors.joining(","));
                String flowId = templateJsonList.stream().map(FlowTemplateJsonEntity::getTemplateId).distinct().collect(Collectors.joining(","));
                Long count = operatorList.stream().filter(t -> flowTask.contains(t.getTaskId())).count();
                FlowBatchModel batchModel = new FlowBatchModel();
                batchModel.setNum(count);
                batchModel.setId(flowId);
                batchModel.setFullName(flowName + "(" + count + ")");
                batchFlowList.add(batchModel);
            }
        }
        batchFlowList = batchFlowList.stream().sorted(Comparator.comparing(FlowBatchModel::getNum).reversed()).collect(Collectors.toList());
        return batchFlowList;
    }

    @Override
    public List<String> getChildAllList(String id) {
        List<String> idAll = new ArrayList<>();
        List<String> idList = new ArrayList() {{
            add(id);
        }};
        this.deleTaskAll(idList, idAll);
        return idAll;
    }

    @Override
    public void deleTaskAll(List<String> idList, List<String> idAll) {
        idAll.addAll(idList);
        for (String id : idList) {
            List<FlowTaskEntity> taskAll = this.getChildList(id, FlowTaskEntity::getId);
            List<String> list = taskAll.stream().map(FlowTaskEntity::getId).collect(Collectors.toList());
            this.deleTaskAll(list, idAll);
        }
    }

    /**
     * 验证有效状态
     *
     * @param status 状态编码
     * @return
     */
    private boolean checkStatus(int status) {
        if (status == FlowTaskStatusEnum.Draft.getCode() || status == FlowTaskStatusEnum.Reject.getCode() || status == FlowTaskStatusEnum.Revoke.getCode()) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * 递归删除所有子节点
     *
     * @param idList
     * @param isRecord
     * @param isCirculate
     */
    private void deleteAll(List<String> idList, boolean isRecord, boolean isCirculate) {
        List<String> idAll = new ArrayList<>();
        this.deleTaskAll(idList, idAll);
        if (idAll.size() > 0) {
            QueryWrapper<FlowTaskEntity> task = new QueryWrapper<>();
            task.lambda().in(FlowTaskEntity::getId, idAll);
            this.remove(task);
            QueryWrapper<FlowTaskNodeEntity> node = new QueryWrapper<>();
            node.lambda().in(FlowTaskNodeEntity::getTaskId, idAll);
            flowTaskNodeService.remove(node);
            QueryWrapper<FlowTaskOperatorEntity> operator = new QueryWrapper<>();
            operator.lambda().in(FlowTaskOperatorEntity::getTaskId, idAll);
            flowTaskOperatorService.remove(operator);
            QueryWrapper<FlowOperatorUserEntity> operatoruser = new QueryWrapper<>();
            operatoruser.lambda().in(FlowOperatorUserEntity::getTaskId, idAll);
            flowOperatorUserService.remove(operatoruser);
            QueryWrapper<FlowRejectDataEntity> rejectData = new QueryWrapper<>();
            rejectData.lambda().in(FlowRejectDataEntity::getId, idAll);
            flowRejectDataService.remove(rejectData);
            if (isRecord) {
                QueryWrapper<FlowTaskOperatorRecordEntity> record = new QueryWrapper<>();
                record.lambda().in(FlowTaskOperatorRecordEntity::getTaskId, idAll);
                flowTaskOperatorRecordService.remove(record);
            }
            if (isCirculate) {
                QueryWrapper<FlowTaskCirculateEntity> circulate = new QueryWrapper<>();
                circulate.lambda().in(FlowTaskCirculateEntity::getTaskId, idAll);
                flowTaskCirculateService.remove(circulate);
            }
        }
    }

    /**
     * 流程中止
     */
    @Override
    public void stopFlowTask(String flowTaskId) {
        QueryWrapper<FlowTaskEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(FlowTaskEntity::getId, flowTaskId);
        FlowTaskEntity entity = this.getOne(queryWrapper);
        if (entity == null) {
            return;
        }
        //终止记录
        if(entity != null) {
            FlowTaskOperatorEntity flowTaskoperator = new FlowTaskOperatorEntity();
            flowTaskoperator.setTaskId(flowTaskId);
            flowTaskoperator.setNodeCode(entity.getThisStepId());
            flowTaskoperator.setNodeName(entity.getThisStep());

            FlowOperatordModel flowOperatordModel = FlowOperatordModel.builder()
                    .status(4)
                    .userId(userProvider.get().getUserId())
                    .operator(flowTaskoperator).build(); // 流程经办记录4中止
            FlowTaskOperatorRecordEntity flowTaskoperatorrecord = this.operatorRecord(flowOperatordModel);
            flowTaskoperatorrecordMapper.insert(flowTaskoperatorrecord);
            entity.setStatus(5); // flowTask状态5中止
            entity.setEndTime(new Date());
            this.updateById(entity);
        } else {
            log.error("该流程中止失败: " + flowTaskId);
        }
    }

    private FlowTaskOperatorRecordEntity operatorRecord(FlowOperatordModel operatordModel) {
        int status = operatordModel.getStatus();
        String userId = operatordModel.getUserId();
        FlowTaskOperatorEntity operator = operatordModel.getOperator();
        FlowTaskOperatorRecordEntity record = new FlowTaskOperatorRecordEntity();
        record.setId(RandomUtil.uuId());
        record.setNodeCode(operator.getNodeCode());
        record.setNodeName(operator.getNodeName());
        record.setHandleStatus(status);
        record.setHandleId(userId);
        record.setHandleTime(new Date());
        record.setTaskId(operator.getTaskId());
        record.setStatus(1);
        record.setApproverType(2);
        return record;
    }

    /**
     * 返回操作列表
     */
    @Override
    public List<FlowTaskOperatorEntity> getFlowTaskOperatorListByTaskId (String taskId) {
        List<FlowTaskOperatorEntity> operators = flowTaskOperatorService.getListByFTaskId(taskId);
        return operators;
    }

    @Override
    public List<FlowTaskCurrentNode> getFlowTaskNodeList(String userId, List<String> taskIds) {
        return this.baseMapper.getFlowTaskNodeList(userId, taskIds);
    }

    @Override
    public List<FlowTaskCurrentNode> getFlowTaskCurrentNodeList(String userId, List<String> taskIds) {
        return this.baseMapper.getFlowTaskCurrentNodeList(userId, taskIds);
    }

    @Override
    public List<FlowTaskOperatorVO> getListByUserIdAndFlowCodes(String userId, String keyword, Collection<String> flowCodes) {
        return this.baseMapper.getListByUserIdAndFlowCodes(userId, keyword, flowCodes);
    }

    @Override
    public List<FlowTaskOperatorVO> getToDoPageByUserIdAndFlowCodes(String userId, long offset, long pageSize, String startTime, String endTime, String operatorUserId,
                                                                    String keyword, Collection<String> flowCodes) {
        return this.baseMapper.getToDoPageByUserIdAndFlowCodes(userId, offset, pageSize, startTime, endTime, operatorUserId, keyword, flowCodes);
    }

    @Override
    public List<String> getToDoIdsByUserIdAndFlowCodes(String userId, Collection<String> flowCodes) {
        return this.baseMapper.getToDoIdsByUserIdAndFlowCodes(userId, flowCodes);
    }

    @Override
    public List<FlowTaskCurrentNode>  getCurrentNodeName(List<String> taskIds) {
        return this.baseMapper.getFlowTaskCurrentNodeName(taskIds);
    }

}
