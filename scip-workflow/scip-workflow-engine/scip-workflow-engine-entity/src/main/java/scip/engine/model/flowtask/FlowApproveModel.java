package scip.engine.model.flowtask;

import scip.engine.entity.FlowTaskEntity;
import scip.engine.entity.FlowTaskNodeEntity;
import scip.engine.entity.FlowTaskOperatorEntity;
import scip.engine.model.flowengine.FlowModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlowApproveModel {
    private List<FlowTaskOperatorEntity> operatorList = new ArrayList<>();
    private List<FlowTaskNodeEntity> taskNodeList = new ArrayList<>();
    private FlowTaskEntity flowTask = new FlowTaskEntity();
    private FlowModel flowModel = new FlowModel();
    private boolean isSubmit = false;
}
