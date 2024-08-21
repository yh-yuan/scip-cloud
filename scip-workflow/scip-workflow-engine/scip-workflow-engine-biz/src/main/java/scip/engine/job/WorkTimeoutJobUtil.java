package scip.engine.job;

import cn.dev33.satoken.stp.StpUtil;
import com.alibaba.fastjson.JSON;
import scip.base.UserInfo;
import scip.config.ConfigValueUtil;
import scip.engine.entity.FlowTaskEntity;
import scip.engine.entity.FlowTaskNodeEntity;
import scip.engine.entity.FlowTaskOperatorEntity;
import scip.engine.entity.FlowTaskOperatorRecordEntity;
import scip.engine.model.flowbefore.FlowTemplateAllModel;
import scip.engine.model.flowengine.FlowModel;
import scip.engine.model.flowengine.shuntjson.childnode.LimitModel;
import scip.engine.model.flowengine.shuntjson.childnode.Properties;
import scip.engine.model.flowengine.shuntjson.childnode.TimeModel;
import scip.engine.model.flowmessage.FlowMsgModel;
import scip.engine.model.flowtask.FlowApproveModel;
import scip.engine.model.flowtask.WorkTimeoutJobModel;
import scip.engine.model.flowtime.FlowTimeModel;
import scip.engine.service.FlowTaskNewService;
import scip.engine.service.FlowTaskNodeService;
import scip.engine.service.FlowTaskOperatorService;
import scip.engine.service.FlowTaskService;
import scip.engine.util.FlowMsgUtil;
import scip.engine.util.FlowTaskUtil;
import scip.engine.util.FlowTimerUtil;
import scip.exception.WorkFlowException;
import scip.intercept.IgnoreTenant;
import scip.util.*;
import scip.util.data.DataSourceContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.DependsOn;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 流程设计
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Component
@Slf4j
@DependsOn("threadPoolTaskExecutor")
public class WorkTimeoutJobUtil {
    /**
     * 缓存key
     */
    public static final String WORKTIMEOUT_REDIS_KEY = "idgenerator_WorkTimeout";
    //测试
    boolean testFlag = false;

    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    public FlowMsgUtil flowMsgUtil;
    @Autowired
    public FlowTaskNodeService flowTaskNodeService;
    @Autowired
    public FlowTaskNewService flowTaskNewService;
    @Autowired
    private ConfigValueUtil configValueUtil;
    @Autowired
    private FlowTaskService flowTaskService;
    @Autowired
    private FlowTaskOperatorService flowTaskOperatorService;
    @Autowired
    private FlowTimerUtil flowTimerUtil;
    @Autowired
    private FlowTaskUtil flowTaskUtil;
    @Autowired
    private UserProvider userProvider;

    private ScheduledThreadPoolExecutor scheduledThreadPoolExecutor;

    WorkTimeoutJobUtil(ThreadPoolTaskExecutor threadPoolTaskExecutor) {
        scheduledThreadPoolExecutor = new ScheduledThreadPoolExecutor(2, threadPoolTaskExecutor.getThreadPoolExecutor().getThreadFactory());
    }

    /**
     * 将数据放入缓存
     *
     * @param
     * @return
     * @copyright 上海建科
     *
     */
    public void insertRedis(WorkTimeoutJobModel workTimeoutJobModel, RedisUtil redisUtil) {
        workTimeoutJobModel.setCounter(0);
        workTimeoutJobModel.setOvertimeNum(0);
        String objectToString = JsonUtil.getObjectToString(workTimeoutJobModel);
        redisUtil.insertHash(WORKTIMEOUT_REDIS_KEY, workTimeoutJobModel.getTaskNodeOperatorId(), objectToString);
        //todo isTimeTask参数不知所谓 ，false -> true 就会发送实现报警
        this.runTimeOutMethod(workTimeoutJobModel, true);
    }

    /**
     * 定时器取用数据调用创建方法
     *
     * @param
     * @return
     * @copyright 上海建科
     *
     */
    public List<WorkTimeoutJobModel> getListRedis(RedisUtil redisUtil) {
        List<WorkTimeoutJobModel> list = new ArrayList<>();
        if (redisUtil.exists(WORKTIMEOUT_REDIS_KEY)) {
            Map<String, Object> map = redisUtil.getMap(WORKTIMEOUT_REDIS_KEY);
            for (Object object : map.keySet()) {
                if (map.get(object) instanceof String) {
                    WorkTimeoutJobModel workTimeoutJobModel = JsonUtil.getJsonToBean(String.valueOf(map.get(object)), WorkTimeoutJobModel.class);
                    list.add(workTimeoutJobModel);
                }
            }
        }
        return list;
    }

    /**
     * 运行限时设置的内容。
     *
     * @param
     * @return
     * @copyright 上海建科
     *
     */
    public void runTimeOutMethod(WorkTimeoutJobModel entity, boolean isTimeTask) {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH");
        if (testFlag) {
            formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        }
        //切换数据库
        if (configValueUtil.isMultiTenancy()) {
            if (StringUtil.isNotEmpty(entity.getTenantDbConnectionString())) {
                DataSourceContextHolder.setDatasource(entity.getTenantId(), entity.getTenantDbConnectionString(), entity.isAssignDataSource());
            }
        }
        try {
            FlowTaskOperatorEntity operatorInfo = flowTaskOperatorService.getOperatorInfo(entity.getTaskNodeOperatorId());
            if (operatorInfo == null || operatorInfo.getCompletion() != 0 || operatorInfo.getState() != 0) {
                throw new WorkFlowException("任务不存在,或者已处理");
            }
            Date realThisTime = DateUtil.stringToDate(DateUtil.getNow());
            Date thisTime = formatter.parse(DateUtil.getmmNow());
            FlowTaskEntity flowTask = flowTaskService.getInfo(entity.getTaskId());
            FlowTemplateAllModel templateAllModel = flowTaskUtil.templateJson(flowTask.getFlowId());
            List<FlowTaskNodeEntity> taskNodeList = flowTaskNodeService.getList(flowTask.getId());
            FlowTaskNodeEntity flowTaskNodeEntity = flowTaskNodeService.getInfo(entity.getTaskNodeId());

            //节点属性
            FlowTimeModel flowTimeModel = flowTimerUtil.time(flowTaskNodeEntity, taskNodeList, flowTask, operatorInfo);
            Properties approversThis = flowTimeModel.getChildNodeEvnet().getProperties();
            Properties approversStart = flowTimeModel.getChildNode().getProperties();
            LimitModel timeLimitConfig = approversThis.getTimeLimitConfig();
            if (timeLimitConfig.getOn() == 2) {
                timeLimitConfig = approversStart.getTimeLimitConfig();
            }
            TimeModel overTimeConfig = approversThis.getOverTimeConfig();
            if (overTimeConfig.getOn() == 2) {
                overTimeConfig = approversStart.getOverTimeConfig();
            }
            TimeModel noticeConfig = approversThis.getNoticeConfig();
            if (noticeConfig.getOn() == 2) {
                noticeConfig = approversStart.getNoticeConfig();
            }
            FlowModel flowModel = entity.getFlowModel();
            //限时设置
            if (timeLimitConfig.getOn() == 1) {
                Date limitStartTime = formatter.parse(formatter.format(flowTimeModel.getDate()));
                Date realStartTime = flowTimeModel.getDate();
                Long timeout = realStartTime.getTime() - limitStartTime.getTime();
                Integer limitedDuration = timeLimitConfig.getDuringDeal();
                Date limitEndTime = DateUtil.dateAddHours(limitStartTime, limitedDuration);//加限时时间
                if (testFlag) {
                    //以1分钟为准
                    limitEndTime = DateUtil.dateAddMinutes(limitStartTime, limitedDuration);//加限时时间
                }
                if (isTimeTask) {//砍掉尾数的定时器触发当前时间加上被砍掉的时间尾数，为本应该是触发定时器的时间
                    realThisTime = DateUtil.dateAddSeconds(thisTime, timeout.intValue() / 1000);
                }
                //1.提醒设置 在限定时间范围内有效
                if (noticeConfig.getOn() == 1 && realThisTime.getTime() >= limitStartTime.getTime() + timeout && realThisTime.getTime() <= limitEndTime.getTime() + timeout) {
                    noticeMethod(entity, testFlag, thisTime, flowTask, templateAllModel ,
                            taskNodeList, flowTaskNodeEntity, flowTimeModel, noticeConfig,
                            flowModel, limitStartTime, timeout, limitEndTime, isTimeTask, realThisTime);
                }
                //2.超时,在限时时长之后生效
                if (overTimeConfig.getOn() == 1 && realThisTime.getTime() >= limitEndTime.getTime() + timeout) {
                    timeoutMethod(entity, formatter, testFlag, thisTime, flowTask, templateAllModel , taskNodeList, flowTaskNodeEntity, operatorInfo, flowTimeModel, overTimeConfig, flowModel, timeout, limitEndTime, isTimeTask,realThisTime);
                }
            }
        } catch (WorkFlowException we) {
            we.printStackTrace();
            redisUtil.removeHash(this.WORKTIMEOUT_REDIS_KEY, entity.getTaskNodeOperatorId());
            redisUtil.removeHash(this.WORKTIMEOUT_REDIS_KEY, entity.getTaskNodeId());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 超时相关逻辑
     *
     * @param
     * @return
     * @copyright 上海建科
     *
     */
    private void timeoutMethod(WorkTimeoutJobModel entity, SimpleDateFormat formatter, boolean testFlag, Date thisTime, FlowTaskEntity flowTask, FlowTemplateAllModel templateAllModel ,
                               List<FlowTaskNodeEntity> taskNodeList, FlowTaskNodeEntity flowTaskNodeEntity, FlowTaskOperatorEntity operatorInfo,
                               FlowTimeModel flowTimeModel, TimeModel overTimeConfig, FlowModel flowModel, long timeout, Date limitEndTime, boolean isTimeTask, Date realThisTime) throws ParseException {
        Integer firstTimeout = overTimeConfig.getFirstOver();
        Integer timeoutInterval = overTimeConfig.getOverTimeDuring();
        Date timeoutStartTime = DateUtil.dateAddHours(limitEndTime, firstTimeout);
        Long delayTime = 500l;
        if (isTimeTask) {
            delayTime = timeout;
        }
        if (testFlag) {
            //以1分钟为单位进行测试超时测试，假设起始时间starTime=xxxx以startTimeTest替换给定
            timeoutStartTime = DateUtil.dateAddMinutes(limitEndTime, firstTimeout);
        }
        //当节点创建时间大于超时开始时间时，以节点创建时间为起始
//        if (operatorInfo.getCreatorTime().getTime() >= timeoutStartTime.getTime()) {
//            String format = formatter.format(operatorInfo.getCreatorTime());
//            timeoutStartTime = formatter.parse(format);
//        }
        if (overTimeConfig.getOverTimeDuring() == 0) {//超时间隔=0只提醒一次
            if (thisTime.compareTo(timeoutStartTime) == 0) {
                TimeModel finalOverTimeConfig = overTimeConfig;
                // 新线程需要添加用户信息避免租户拦截器报错
                UserInfo userInfo = userProvider.get();
                Runnable resetExpire = () -> {
                    try {
                        FlowTaskOperatorEntity operatorNow = null;
                        UserProvider.setLocalLoginUser(userInfo);
                        if (isTimeTask) {
                            operatorNow = onTimeCheckOperatorHave(entity, 1);
                        } else {
                            operatorNow = entity.getOperatorEntity();
                        }
                        if (operatorNow == null) return;
                        //超时消息
                        if (finalOverTimeConfig.getOverNotice()) {
                            List<FlowTaskOperatorEntity> list = new ArrayList();
                            list.add(operatorNow);
                            sendMessge(false, flowTask, templateAllModel, taskNodeList, flowTaskNodeEntity, list, flowModel);
                        }
                        //超时事件
                        if (finalOverTimeConfig.getOverEvent() && finalOverTimeConfig.getOverEventTime() >= 1) {
                            sendEvent(entity, 7, flowTimeModel);
                        }
                        //超时自动审批
                        if (finalOverTimeConfig.getOverAutoApprove() && finalOverTimeConfig.getOverAutoApproveTime() >= 1) {
//                        _log("超时任务: {}-自动审批", entity.getTaskNodeOperatorId());
                            //自动审批
                            autoApprove(operatorNow, taskNodeList, flowTask, flowModel);
                        }
                        redisUtil.removeHash(this.WORKTIMEOUT_REDIS_KEY, entity.getTaskNodeOperatorId());//超时提醒只有一次的时候完成就移除
                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                    } finally {
                        //释放租户信息缓存
                        UserProvider.clearLocalUser();
                    }
                };
                this.runScheduleTask(resetExpire, delayTime);
            }
        } else if (overTimeConfig.getOverTimeDuring() > 0) {//超时间隔>0
            //创建即触发超时
            if (!isTimeTask && entity.getOvertimeNum() == 0 && realThisTime.getTime() > timeoutStartTime.getTime()+timeout) {
                Long bett = realThisTime.getTime() - timeoutStartTime.getTime()-timeout;
                int finaConut = 0;
                if (testFlag) {
                    finaConut = bett.intValue() / (60000*timeoutInterval);
                }else{
                    finaConut = bett.intValue() / (3600000*timeoutInterval);
                }
//                _log("创建即超时次数：{}", finaConut);
                if (overTimeConfig.getOverNotice()) {
//                    _log("超时任务: {}-创建即触发超时通知", entity.getTaskNodeOperatorId());
                    List<FlowTaskOperatorEntity> list = new ArrayList<>();
                    list.add(entity.getOperatorEntity());
                    sendMessge(false, flowTask, templateAllModel , taskNodeList, flowTaskNodeEntity, list, flowModel);
                }
                if (overTimeConfig.getOverEvent() && overTimeConfig.getOverEventTime() <= (finaConut+1) && entity.getOvertimeNum() == 0) {
                    //接收到就已经超时多次，直接触发一次事件
//                    _log("超时任务: {}-创建即触发进入超时事件", entity.getTaskNodeOperatorId());
                    sendEvent(entity, 7, flowTimeModel);
                }
                if (overTimeConfig.getOverAutoApprove() && overTimeConfig.getOverAutoApproveTime() <= (finaConut+1) && entity.getOvertimeNum() == 0) {
//                    _log("超时任务: {}-创建即触发超时自动审批", entity.getTaskNodeOperatorId());
                    //自动审批
                    autoApprove(entity.getOperatorEntity(), taskNodeList, flowTask, flowModel);
                }
                addNum(entity.getTaskNodeOperatorId(), 1);//有执行则次数加1
            }
            int n = 0;
            while (isTimeTask) {
                Date whileTime = DateUtil.dateAddHours(timeoutStartTime, timeoutInterval * n);
                if (testFlag) {
                    //以1分钟为单位进行测试超时测试，假设起始时间starTime=xxxx以startTimeTest替换给定
                    whileTime = DateUtil.dateAddMinutes(timeoutStartTime, timeoutInterval * n);
                }
//                _log("超时任务: {}-第:{}次超时时间循环:{}", entity.getTaskNodeOperatorId(),  (n + 1), DateUtil.dateFormat(whileTime));
                if (thisTime.compareTo(whileTime) == 0) {
                    int finalN = n;
                    TimeModel finalOverTimeConfig1 = overTimeConfig;
                    // 新线程需要添加用户信息避免租户拦截器报错
                    UserInfo userInfo = userProvider.get();
                    Runnable resetExpire = () -> {
                        try {
                            FlowTaskOperatorEntity operatorNow = null;
                            UserProvider.setLocalLoginUser(userInfo);
                            if (isTimeTask) {
                                operatorNow = onTimeCheckOperatorHave(entity, 1);
                            } else {
                                operatorNow = entity.getOperatorEntity();
                            }
                            if (operatorNow == null) return;
                            //todo 超时通知
                            if (finalOverTimeConfig1.getOverNotice()) {
//                            _log("超时任务: {}-第{}次的超时通知", entity.getTaskNodeOperatorId(), (finalN + 1));
                                List<FlowTaskOperatorEntity> list = new ArrayList<>();
                                list.add(operatorNow);
                                sendMessge(false, flowTask, templateAllModel, taskNodeList, flowTaskNodeEntity, list, flowModel);
                            }
                            //todo 超时事件
                            if (finalOverTimeConfig1.getOverEvent() && finalOverTimeConfig1.getOverEventTime() == (finalN + 1)) {
//                            _log("超时任务: {}-第{}次进入超时事件", entity.getTaskNodeOperatorId(), (finalN + 1));
                                //节点事件
                                sendEvent(entity, 7, flowTimeModel);
                            }
                            //todo 超时自动审批
                            if (finalOverTimeConfig1.getOverAutoApprove() && finalOverTimeConfig1.getOverAutoApproveTime() == (finalN + 1)) {
//                            _log("超时任务: {}-第{}次进入超时自动审批", entity.getTaskNodeOperatorId(), (finalN + 1));
                                //自动审批
                                autoApprove(operatorNow, taskNodeList, flowTask, flowModel);
                            }
                            addNum(entity.getTaskNodeOperatorId(), 1);
                        } catch (Exception e) {
                            System.out.println(e.getMessage());
                        } finally {
                            //释放租户信息缓存
                            UserProvider.clearLocalUser();
                        }
                    };
                    this.runScheduleTask(resetExpire, delayTime);
                }
                if (whileTime.after(thisTime)) {
                    break;
                }
                n++;
            }
        }
    }

    /**
     * 提醒方法执行内容
     *
     * @param
     * @return
     * @copyright 上海建科
     *
     */
    public void noticeMethod(WorkTimeoutJobModel entity, boolean testFlag, Date thisTime,
                             FlowTaskEntity flowTask, FlowTemplateAllModel templateAllModel ,
                             List<FlowTaskNodeEntity> taskNodeList, FlowTaskNodeEntity flowTaskNodeEntity,
                             FlowTimeModel flowTimeModel, TimeModel noticeConfig,
                             FlowModel flowModel, Date limitStartTime, long timeout, Date limitEndTime,
                             boolean isTimeTask, Date realThisTime) {
        Integer firstWarnTime = noticeConfig.getFirstOver();
        Integer warnInterval = noticeConfig.getOverTimeDuring();
        Date warnStartTime = DateUtil.dateAddHours(limitStartTime, firstWarnTime);
        Long delayTime = 0l;
        if (isTimeTask) {
            delayTime = timeout;
        }
        if (testFlag) {
            warnStartTime = DateUtil.dateAddMinutes(limitStartTime, firstWarnTime);
        }
        if (noticeConfig.getOverTimeDuring() == 0) {//提醒间隔为0-只提醒一次
            if (thisTime.compareTo(warnStartTime) == 0) {
                TimeModel finalNoticeConfig = noticeConfig;
                // 新线程需要添加用户信息避免租户拦截器报错
                UserInfo userInfo = userProvider.get();
                Runnable resetExpire = () -> {
                    try {
                        //待处理任务列表
                        FlowTaskOperatorEntity operatorNow = null;
                        UserProvider.setLocalLoginUser(userInfo);
                        if (isTimeTask) {
                            operatorNow = onTimeCheckOperatorHave(entity, 0);
                        } else {
                            operatorNow = entity.getOperatorEntity();
                        }
                        if (operatorNow == null) return;
                        if (finalNoticeConfig.getOverNotice()) {
                            List<FlowTaskOperatorEntity> list = new ArrayList();
                            list.add(operatorNow);
                            sendMessge(true, flowTask, templateAllModel, taskNodeList, flowTaskNodeEntity, list, flowModel);
                        }
                        if (finalNoticeConfig.getOverEvent() && finalNoticeConfig.getOverEventTime() >= 1) {
                            sendEvent(entity, 8, flowTimeModel);
                        }
                        addNum(entity.getTaskNodeOperatorId(), 0);
                    } catch (Exception e) {
                        System.out.println(e.getMessage());
                    } finally {
                        //释放租户信息缓存
                        UserProvider.clearLocalUser();
                    }
                };
                this.runScheduleTask(resetExpire, delayTime);
            }
        } else if (noticeConfig.getOverTimeDuring() > 0) {//提醒间隔大于0
            long noticeTimes = (limitEndTime.getTime() - warnStartTime.getTime()) / (warnInterval * 60 * 60 * 1000);
            if (testFlag) {
                noticeTimes = (limitEndTime.getTime() - warnStartTime.getTime()) / (warnInterval * 60 * 1000);
            }
            //限定时间在创建时间之前，有过几次时的提醒的情况（前面不管多少次只提醒一次）
            if (!isTimeTask && entity.getCounter() == 0 && noticeConfig.getOverEventTime() > 0 && realThisTime.getTime() > warnStartTime.getTime()+timeout) {
                if (noticeConfig.getOverNotice()) {
//                    _log("创建即出发提醒信息");
                    List<FlowTaskOperatorEntity> list = new ArrayList();
                    list.add(entity.getOperatorEntity());
                    sendMessge(true, flowTask, templateAllModel, taskNodeList, flowTaskNodeEntity, list, flowModel);
                }
                if (noticeConfig.getOverEvent()) {
//                    _log("创建即出发提醒事件");
                    sendEvent(entity, 8, flowTimeModel);
                }
                addNum(entity.getTaskNodeOperatorId(), 0);//有执行则次数加1
            }
            for (int n = 0; n <= noticeTimes; n++) {
                Date whileTime = DateUtil.dateAddHours(warnStartTime, warnInterval * n);
                if (testFlag) {
                    //假设以1分钟代替一个小时，
                    whileTime = DateUtil.dateAddMinutes(warnStartTime, warnInterval * n);
                }
//                _log("提醒任务: {}-第{}次提醒时间循环: {}", entity.getTaskNodeOperatorId(), (n + 1), DateUtil.dateFormat(whileTime));
//                if (isTimeTask && thisTime.compareTo(whileTime) == 0) {
                if (isTimeTask) {//定时器提醒时间
                    int finalN = n;
                    TimeModel finalNoticeConfig1 = noticeConfig;
                    // 新线程需要添加用户信息避免租户拦截器报错
                    UserInfo userInfo = userProvider.get();
                    Runnable resetExpire = () -> {
                        try {
                            UserProvider.setLocalLoginUser(userInfo);
                            FlowTaskOperatorEntity operatorNow = null;
                            if (isTimeTask) {
                                operatorNow = onTimeCheckOperatorHave(entity, 0);
                            } else {
                                operatorNow = entity.getOperatorEntity();
                            }
                            if (operatorNow == null) return;
                            //todo 提醒事件
                            if (finalNoticeConfig1.getOverEvent() && finalNoticeConfig1.getOverEventTime() == (finalN + 1)) {
//                            _log("提醒任务: {}-第{}次进入提醒事件", entity.getTaskNodeOperatorId(), (finalN + 1));
                                sendEvent(entity, 8, flowTimeModel);
                            }
                            //todo 提醒通知
                            if (finalNoticeConfig1.getOverNotice()) {
//                            _log("提醒任务: {}-第{}次的提醒通知", entity.getTaskNodeOperatorId(), (finalN + 1));
                                List<FlowTaskOperatorEntity> list = new ArrayList();
                                list.add(operatorNow);
                                sendMessge(true, flowTask, templateAllModel, taskNodeList, flowTaskNodeEntity, list, flowModel);
                            }
                            addNum(entity.getTaskNodeOperatorId(), 0);
                        } catch (Exception exception) {
                            System.out.println(exception);
                        } finally {
                            //释放租户信息缓存
                            UserProvider.clearLocalUser();
                        }
                    };
                    this.runScheduleTask(resetExpire, delayTime);
                }
            }
        }
    }

    /**
     * 自动审批
     *
     * @param
     * @return
     * @copyright 上海建科
     *
     */
    private void autoApprove(FlowTaskOperatorEntity operatorNow, List<FlowTaskNodeEntity> taskNodeList, FlowTaskEntity flowTask, FlowModel flowModel) {
        operatorNow.setAutomation("1");
        List<FlowTaskOperatorEntity> list = new ArrayList();
        list.add(operatorNow);
        try {
            FlowApproveModel approveModel = FlowApproveModel.builder().operatorList(list).taskNodeList(taskNodeList).flowTask(flowTask).flowModel(flowModel).build();
            flowTaskUtil.approve(approveModel);
        } catch (WorkFlowException e) {
            e.printStackTrace();
        }
    }

    public FlowTaskOperatorEntity onTimeCheckOperatorHave(WorkTimeoutJobModel entity, Integer type) {
        FlowTaskOperatorEntity operatorNow = flowTaskOperatorService.getOperatorInfo(entity.getTaskNodeOperatorId());
        if (operatorNow == null || operatorNow.getCompletion() != 0 || operatorNow.getState() != 0) {
            removeTaskOperatorEntities(entity);
            return null;
        }
        String hashValues = redisUtil.getHashValues(this.WORKTIMEOUT_REDIS_KEY, entity.getTaskNodeOperatorId());
        WorkTimeoutJobModel workTimeoutJobModel = JsonUtil.getJsonToBean(hashValues, WorkTimeoutJobModel.class);
        if (workTimeoutJobModel == null) {
            return null;
        }
        if (type == 1 && !entity.getOvertimeNum().equals(workTimeoutJobModel.getOvertimeNum())) {//判断redis被取用之后是否被改变,被改变这次不执行
            return null;
        }
        if (type == 0 && !entity.getCounter().equals(workTimeoutJobModel.getCounter())) {//判断redis被取用之后是否被改变,被改变这次不执行
            return null;
        }
        return operatorNow;
    }


    private void removeTaskOperatorEntities(WorkTimeoutJobModel entity) {
        //已处理任务移除缓存
        redisUtil.removeHash(this.WORKTIMEOUT_REDIS_KEY, entity.getTaskNodeOperatorId());
    }

    /**
     * 执行缓存次数加一
     *
     * @param
     * @return
     * @copyright 上海建科
     *
     */
    private void addNum(String operatorId, Integer type) {
        //执行没有问题，缓存替换次数加一 type:0-提醒，1-超时
        String hashValues = redisUtil.getHashValues(WORKTIMEOUT_REDIS_KEY, operatorId);
        WorkTimeoutJobModel entity = JsonUtil.getJsonToBean(hashValues, WorkTimeoutJobModel.class);
        if (type == 0) {
            Integer counter = entity.getCounter() == null ? 1 : entity.getCounter() + 1;
            entity.setCounter(counter);
        } else {
            Integer overtimenum = entity.getOvertimeNum() == null ? 1 : entity.getOvertimeNum() + 1;
            entity.setOvertimeNum(overtimenum);
        }
        String objectToString = JsonUtil.getObjectToString(entity);
        redisUtil.insertHash(WORKTIMEOUT_REDIS_KEY, entity.getTaskNodeOperatorId(), objectToString);
    }

    /**
     * 发送事件
     *
     * @param
     * @return
     * @copyright 上海建科
     *
     */
    private void sendEvent(WorkTimeoutJobModel entity, int status, FlowTimeModel flowTimeModel) {
//        _log("进入事件调用");
        //节点事件
        FlowTaskOperatorRecordEntity operatorRecord = new FlowTaskOperatorRecordEntity();
        operatorRecord.setTaskNodeId(entity.getTaskNodeId());
        operatorRecord.setTaskId(entity.getTaskId());
        flowMsgUtil.event(status, flowTimeModel.getChildNodeEvnet(), operatorRecord, entity.getFlowModel());
    }

    /**
     * 发送消息
     *
     * @param
     * @return
     * @copyright 上海建科
     *
     */
    @Async
    public void sendMessge(boolean isNotice, FlowTaskEntity flowTask, FlowTemplateAllModel templateAllModel , List<FlowTaskNodeEntity> taskNodeList, FlowTaskNodeEntity flowTaskNodeEntity, List<FlowTaskOperatorEntity> list, FlowModel flowModel) {
        //发送流程消息
        FlowMsgModel flowMsgModel = new FlowMsgModel();
        flowMsgModel.setWait(false);
        if (isNotice) {
            flowMsgModel.setNotice(true);
        } else {
            flowMsgModel.setOvertime(true);
        }
        flowMsgModel.setCirculateList(new ArrayList<>());
        flowMsgModel.setNodeList(taskNodeList);
        flowMsgModel.setOperatorList(list);
        flowMsgModel.setTaskEntity(flowTask);
        flowMsgModel.setTaskNodeEntity(flowTaskNodeEntity);
        flowMsgModel.setFlowTemplateAllModel(templateAllModel);
        flowMsgModel.setData(JsonUtil.stringToMap(flowTask.getFlowFormContentJson()));
        flowMsgModel.setFlowModel(flowModel);
        flowMsgUtil.message(flowMsgModel);
    }

    private void runScheduleTask(Runnable runnable, long delayTime) {
        scheduledThreadPoolExecutor.schedule(runnable, delayTime / 1000, TimeUnit.SECONDS);
    }

    private void _log(String msg, Object... args){
        if(log.isDebugEnabled()){
            log.debug(msg, args);
        }
    }
}
