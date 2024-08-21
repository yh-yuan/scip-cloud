package scip.engine.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import scip.engine.entity.FlowTaskOperatorRecordEntity;
import scip.engine.model.flowbefore.FlowTaskOperatorRecordModel;

import java.util.List;
import java.util.Map;

/**
 * 流程经办记录
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public interface FlowTaskOperatorRecordMapper extends BaseMapper<FlowTaskOperatorRecordEntity> {

    /**
     * 根据任务主键 查询操作记录表 查找上一步操作人员
     * @param taskIds 任务主键
     * @return taskId，userName
     */
    List<Map<String, String>> getLastOperatorsByTaskIds(@Param("taskIds") List<String> taskIds);

}
