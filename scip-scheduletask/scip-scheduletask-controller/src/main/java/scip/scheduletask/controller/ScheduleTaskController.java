package scip.scheduletask.controller;

import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import scip.base.ActionResult;
import scip.base.Pagination;
import scip.base.UserInfo;
import scip.constant.MsgCode;
import scip.exception.DataException;
import scip.scheduletask.config.AppNameConfig;
import scip.scheduletask.entity.HandlerNameEntity;
import scip.scheduletask.entity.TimeTaskEntity;
import scip.scheduletask.model.TaskCrForm;
import scip.scheduletask.model.TaskInfoVO;
import scip.scheduletask.model.TaskMethodsVO;
import scip.scheduletask.model.TaskPage;
import scip.scheduletask.model.TaskUpForm;
import scip.scheduletask.model.UpdateTaskModel;
import scip.scheduletask.rest.RestScheduleTaskUtil;
import scip.util.JsonUtil;
import scip.util.JsonUtilEx;
import scip.util.UserProvider;

import javax.validation.Valid;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 任务调度控制器
 *
 * @author ：scip开发平台组
 * @version V1.0.0
 * @copyright 上海建科
 */
@Api(tags = "任务调度", value = "TimeTask")
@RestController
@RequestMapping
public class ScheduleTaskController {

    @Autowired
    private UserProvider userProvider;

    @Autowired
    private AppNameConfig appNameConfig;

    /**
     * 获取任务调度列表
     *
     * @param pagination
     * @return
     */
    @ApiOperation("获取任务调度列表")
    @GetMapping
    public JSONObject list(Pagination pagination) throws UnsupportedEncodingException {
        UserInfo userInfo = userProvider.get();
//        List<TimeTaskEntity> data = RestScheduleTaskUtil.getList(pagination, userInfo);
//        List<TaskVO> list = JsonUtil.getJsonToList(data, TaskVO.class);
//        PaginationVO paginationVO = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
        pagination.setKeyword(URLEncoder.encode(pagination.getKeyword(), StandardCharsets.UTF_8.displayName()));// 加中文url编码
        return RestScheduleTaskUtil.getList(pagination, userInfo);
    }

    /**
     * 获取本地任务列表
     *
     * @return
     */
    @ApiOperation("获取任务调度列表")
    @GetMapping("/TaskMethods")
    public ActionResult<List<TaskMethodsVO>> taskMethods() {
        List<TaskMethodsVO> list = new ArrayList<>(16);
        // 获取所有handlerName
        List<HandlerNameEntity> handlerNameEntities = RestScheduleTaskUtil.getHandlerList();
        for (HandlerNameEntity entity : handlerNameEntities) {
            TaskMethodsVO taskMethodsVO = new TaskMethodsVO();
            taskMethodsVO.setId(entity.getId());
            taskMethodsVO.setFullName(entity.getHandlerName());
            list.add(taskMethodsVO);
        }
        return ActionResult.success(list);
    }

    /**
     * 获取任务调度日志列表
     *
     * @param pagination
     * @param taskId     任务Id
     * @return
     */
    @ApiOperation("获取任务调度日志列表")
    @GetMapping("/{id}/TaskLog")
    public ActionResult list(@PathVariable("id") String taskId, TaskPage pagination) {
//        // 得到任务后通过任务id去获取日志
//        XxlJobInfo xxlJobInfo = RestScheduleTaskUtil.getInfoByTaskId(taskId);
//        if (xxlJobInfo == null) {
//            JSONObject jsonObject = new JSONObject();
//            jsonObject.put("list", new ArrayList<>());
//            jsonObject.put("pagination", JsonUtil.getJsonToBean(pagination, PaginationVO.class));
//            return jsonObject;
//        }
//        List<XxlJobLog> list = RestScheduleTaskUtil.getLogList(xxlJobInfo.getId(), pagination);
//        List<TaskLogVO> voList = new ArrayList<>(16);
//        for (XxlJobLog xxlJobLog : list) {
//            TaskLogVO taskLogVO = new TaskLogVO();
//            taskLogVO.setId(String.valueOf(xxlJobLog.getId()));
//            taskLogVO.setRunTime(xxlJobLog.getTriggerTime().getTime());
//            taskLogVO.setDescription(xxlJobLog.getTriggerMsg());
//            taskLogVO.setRunResult(xxlJobLog.getHandleCode() == 200 ? 0 : 1);
//            voList.add(taskLogVO);
//        }
//        PaginationVO pageModel = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
        JSONObject logList = RestScheduleTaskUtil.getLogList(taskId, userProvider.get(), pagination);
        return JsonUtil.getJsonToBean(logList, ActionResult.class);
    }

    /**
     * 获取任务调度信息
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("获取任务调度信息")
    @GetMapping("/Info/{id}")
    public ActionResult<TaskInfoVO> info(@PathVariable("id") String id) throws DataException {
        TimeTaskEntity entity = RestScheduleTaskUtil.getInfo(id, userProvider.get());
        TaskInfoVO vo = JsonUtilEx.getJsonToBeanEx(entity, TaskInfoVO.class);
        return ActionResult.success(vo);
    }

    /**
     * 新建任务调度
     *
     * @param taskCrForm
     * @return
     */
    @ApiOperation("新建任务调度")
    @PostMapping
    public ActionResult create(@RequestBody @Valid TaskCrForm taskCrForm) {
        taskCrForm.setUserInfo(userProvider.get());
        String appName = appNameConfig.getAppname();
        if (appName != null) {
            taskCrForm.setAppName(appName);
        }
        JSONObject jsonObject = RestScheduleTaskUtil.create(taskCrForm);
        return JsonUtil.getJsonToBean(jsonObject, ActionResult.class);
    }

    /**
     * 修改任务调度
     *
     * @param id         主键值
     * @param taskUpForm
     * @return
     */
    @ApiOperation("修改任务调度")
    @PostMapping("/Update/{id}")
    public ActionResult update(@PathVariable("id") String id, @RequestBody @Valid TaskUpForm taskUpForm) {
        taskUpForm.setUserInfo(userProvider.get());
        JSONObject jsonObject = RestScheduleTaskUtil.update(id, taskUpForm);
        return JsonUtil.getJsonToBean(jsonObject, ActionResult.class);
    }

    /**
     * 删除任务
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("删除任务")
    @GetMapping("/Delete/{id}")
    public ActionResult delete(@PathVariable("id") String id) {
        JSONObject jsonObject = RestScheduleTaskUtil.delete(id, userProvider.get());
        return JsonUtil.getJsonToBean(jsonObject, ActionResult.class);
    }

    /**
     * 停止任务调度
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("停止任务调度")
    @PostMapping("/{id}/Actions/Stop")
    public ActionResult stop(@PathVariable("id") String id) {
        UpdateTaskModel updateTaskModel = new UpdateTaskModel();
        TimeTaskEntity entity = RestScheduleTaskUtil.getInfo(id, userProvider.get());
        if (entity != null) {
            entity.setEnabledMark(0);
            entity.setRunCount(entity.getRunCount());
            updateTaskModel.setEntity(entity);
            updateTaskModel.setUserInfo(userProvider.get());
            RestScheduleTaskUtil.updateTask(updateTaskModel);
            return ActionResult.success(MsgCode.SU005.get());
        }
        return ActionResult.fail("操作失败，任务不存在");
    }

    /**
     * 启动任务调度
     *
     * @param id 主键值
     * @return
     */
    @ApiOperation("启动任务调度")
    @PostMapping("/{id}/Actions/Enable")
    public ActionResult enable(@PathVariable("id") String id) {
        UpdateTaskModel updateTaskModel = new UpdateTaskModel();
        TimeTaskEntity entity = RestScheduleTaskUtil.getInfo(id, userProvider.get());
        if (entity != null) {
            entity.setEnabledMark(1);
            updateTaskModel.setEntity(entity);
            updateTaskModel.setUserInfo(userProvider.get());
            RestScheduleTaskUtil.updateTask(updateTaskModel);
            return ActionResult.success(MsgCode.SU005.get());
        }
        return ActionResult.fail("操作失败，任务不存在");
    }

}
