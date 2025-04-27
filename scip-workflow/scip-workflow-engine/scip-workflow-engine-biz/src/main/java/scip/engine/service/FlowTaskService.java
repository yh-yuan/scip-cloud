package scip.engine.service;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import scip.engine.entity.FlowTaskCurrentNode;
import scip.engine.entity.FlowTaskEntity;
import scip.engine.entity.FlowTaskOperatorEntity;
import scip.engine.model.flowbefore.FlowBatchModel;
import scip.engine.model.flowengine.FlowTaskOperatorVO;
import scip.engine.model.flowmonitor.FlowMonitorListVO;
import scip.engine.model.flowtask.FlowTaskListModel;
import scip.engine.model.flowtask.PaginationFlowTask;
import scip.exception.WorkFlowException;

import java.util.Collection;
import java.util.List;

/**
 * 流程任务
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public interface FlowTaskService extends IService<FlowTaskEntity> {

    /**
     * 列表（流程监控）
     *
     * @param paginationFlowTask
     * @return
     */
    List<FlowMonitorListVO> getMonitorList(PaginationFlowTask paginationFlowTask);

    /**
     * 列表（我发起的）
     *
     * @param paginationFlowTask
     * @return
     */
    List<FlowTaskEntity> getLaunchList(PaginationFlowTask paginationFlowTask);

    /**
     * 列表（待我审批）
     *
     * @param paginationFlowTask
     * @return
     */
    List<FlowTaskListModel> getWaitList(PaginationFlowTask paginationFlowTask);

    /**
     * 批量列表（待我审批）
     *
     * @param paginationFlowTask
     * @return
     */
    List<FlowTaskListModel> getBatchWaitList(PaginationFlowTask paginationFlowTask);

    /**
     * 列表（待我审批）
     *
     * @param paginationFlowTask
     * @param paginationFlowTask
     * @return
     */
    List<FlowTaskListModel> getWaitListAll(PaginationFlowTask paginationFlowTask);

    /**
     * 列表（我已审批）
     *
     * @return
     */
    List<FlowTaskListModel> getTrialList();


    List<FlowTaskListModel> getWaitListByFlowTask(FlowTaskEntity flowTaskEntity);

    /**
     * 列表（待我审批）
     *
     * @return
     */
    List<FlowTaskEntity> getWaitList();

    /**
     * 列表（待我审批）
     * 门户专用
     *
     * @return
     */
    List<FlowTaskEntity> getDashboardWaitList();


    /**
     * 列表（待我审批）
     *
     * @return
     */
    List<FlowTaskEntity> getAllWaitList();


    /**
     * 列表（待我审批）
     * 门户专用
     *
     * @return
     */
    List<FlowTaskListModel> getDashboardAllWaitList();

    /**
     * 列表（我已审批）
     *
     * @param paginationFlowTask
     * @return
     */
    List<FlowTaskListModel> getTrialList(PaginationFlowTask paginationFlowTask);


    /**
     * 列表（抄送我的）
     *
     * @param paginationFlowTask
     * @return
     */
    List<FlowTaskListModel> getCirculateList(PaginationFlowTask paginationFlowTask);

    /**
     * 信息
     *
     * @param id 主键值
     * @return
     * @throws WorkFlowException 异常
     */
    FlowTaskEntity getInfo(String id) throws WorkFlowException;

    /**
     * 更新
     *
     * @param entity 主键值
     * @return
     */
    void update(FlowTaskEntity entity);

    /**
     * 创建
     *
     * @param entity 主键值
     * @return
     */
    void create(FlowTaskEntity entity);

    /**
     * 创建或者修改
     *
     * @param entity 主键值
     * @return
     */
    void createOrUpdate(FlowTaskEntity entity);

    /**
     * 信息
     *
     * @param id      主键值
     * @param columns 指定获取的列数据 , 任务中存了三个JSON数据 ， 排除后可以提高查询速度
     * @return
     */
    FlowTaskEntity getInfoSubmit(String id, SFunction<FlowTaskEntity, ?>... columns);

    /**
     * 信息
     *
     * @param ids     主键值
     * @param columns 指定获取的列数据 , 任务中存了三个JSON数据 ， 排除后可以提高查询速度
     * @return
     */
    List<FlowTaskEntity> getInfosSubmit(String[] ids, SFunction<FlowTaskEntity, ?>... columns);

    /**
     * 删除
     *
     * @param entity 实体对象
     * @throws WorkFlowException 异常
     */
    void delete(FlowTaskEntity entity) throws WorkFlowException;

    /**
     * 删除
     *
     * @param entity 实体对象
     * @throws WorkFlowException 异常
     */
    void deleteChild(FlowTaskEntity entity);

    /**
     * 递归删除所有字节点
     *
     * @param id
     */
    void deleteChildAll(List<String> id);

    /**
     * 批量删除流程
     *
     * @param ids
     */
    void delete(String[] ids) throws WorkFlowException;

    /**
     * 通过流程引擎id获取流程列表
     *
     * @param id
     * @return
     */
    List<FlowTaskEntity> getTaskList(String id, SFunction<FlowTaskEntity, ?>... columns);

    /**
     * 查询订单状态
     *
     * @param id
     * @return
     */
    List<FlowTaskEntity> getOrderStaList(List<String> id);

    /**
     * 查询子流程
     *
     * @param id
     * @return
     */
    List<FlowTaskEntity> getChildList(String id, SFunction<FlowTaskEntity, ?>... columns);

    /**
     * 查询流程列表
     *
     * @param tempId
     * @return
     */
    List<FlowTaskEntity> getTemplateIdList(String tempId);

    /**
     * 查询流程列表
     *
     * @param flowId
     * @return
     */
    List<FlowTaskEntity> getFlowList(String flowId);

    /**
     * 批量审批引擎
     *
     * @return
     */
    List<FlowBatchModel> batchFlowSelector();

    /**
     * 获取子节点下所有数据
     *
     * @param idList
     * @param idAll
     */
    void deleTaskAll(List<String> idList, List<String> idAll);

    /**
     * 获取所有子流程
     *
     * @param id
     * @return
     */
    List<String> getChildAllList(String id);

    void stopFlowTask(String flowTaskId);

    List<FlowTaskOperatorEntity> getFlowTaskOperatorListByTaskId (String taskId);

    List<FlowTaskCurrentNode> getFlowTaskNodeList(String userId, List<String> taskIds);

    List<FlowTaskCurrentNode> getFlowTaskCurrentNodeList(String userId, List<String> taskIds);

    List<FlowTaskOperatorVO> getListByUserIdAndFlowCodes(String userId, String keyword, Collection<String> flowCodes);

    List<FlowTaskOperatorVO> getToDoPageByUserIdAndFlowCodes(String userId, long offset, long pageSize, String startTime, String endTime, String operatorUserId,
                                                             String keyword, Collection<String> flowCodes);

    List<String> getToDoIdsByUserIdAndFlowCodes(String userId, Collection<String> flowCodes);

    List<FlowTaskCurrentNode>  getCurrentNodeName(List<String> taskIds);

}
