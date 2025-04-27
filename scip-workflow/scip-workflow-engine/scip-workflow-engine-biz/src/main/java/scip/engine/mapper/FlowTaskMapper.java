package scip.engine.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import scip.engine.entity.FlowTaskCurrentNode;
import scip.engine.entity.FlowTaskEntity;
import scip.engine.model.flowengine.FlowTaskOperatorVO;
import scip.engine.model.flowtask.FlowTaskListModel;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 流程任务
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public interface FlowTaskMapper extends BaseMapper<FlowTaskEntity> {
    /**
     * 已办事宜
     * @return
     */
    List<FlowTaskListModel> getTrialList(@Param("map") Map<String, Object> map);

    /**
     * 抄送事宜
     * @return
     */
    List<FlowTaskListModel> getCirculateList(@Param("map") Map<String, Object> map);

    /**
     * 待办事宜
     * @return
     */
    List<FlowTaskListModel> getWaitList(@Param("map") Map<String, Object> map);

    /**
     * 待办和已办事宜
     * @return
     */
    List<FlowTaskListModel> getHandleList(@Param("map") Map<String, Object> map);

    List<FlowTaskCurrentNode> getFlowTaskCurrentNodeName(@Param("taskIds") List<String> taskIds);

    List<FlowTaskCurrentNode> getFlowTaskNodeList(
            @Param("userId") String userId,
            @Param("taskIds") List<String> taskIds);

    List<FlowTaskCurrentNode> getFlowTaskCurrentNodeList(
            @Param("userId") String userId,
            @Param("taskIds") List<String> taskIds);


    List<FlowTaskOperatorVO> getListByUserIdAndFlowCodes(
            @Param("userId") String userId,
            @Param("keyword") String keyword,
            @Param("flowCodes") Collection<String> flowCodes);

    List<FlowTaskOperatorVO> getToDoPageByUserIdAndFlowCodes(
            @Param("userId") String userId,
            @Param("offset") long offset,
            @Param("pageSize") long pageSize,
            @Param("startTime") String startTime, @Param("endTime") String endTime,
            @Param("operatorUserId") String operatorUserId, @Param("keyword") String keyword,
            @Param("flowCodes") Collection<String> flowCodes);

    List<String> getToDoIdsByUserIdAndFlowCodes(
            @Param("userId") String userId,
            @Param("flowCodes") Collection<String> flowCodes);

}
