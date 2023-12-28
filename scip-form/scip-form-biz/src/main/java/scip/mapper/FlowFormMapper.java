package scip.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import scip.entity.FlowFormEntity;
import scip.model.flow.FlowTempInfoModel;
import org.apache.ibatis.annotations.Param;

/**
 * 流程设计
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public interface FlowFormMapper extends BaseMapper<FlowFormEntity> {

    FlowTempInfoModel findFLowInfo(@Param("tempId") String tempId);

}
