package scip.engine.model.flowtask;

import scip.engine.entity.FlowTaskOperatorEntity;
import scip.engine.model.flowengine.FlowModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 流程设计
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkTimeoutJobModel {

    private String tenantId;
    private String tenantDbConnectionString;
    private boolean isAssignDataSource;


    private FlowModel flowModel;
    private String taskId;
    private String taskNodeId;
    private String taskNodeOperatorId;
    private FlowTaskOperatorEntity operatorEntity;
    private Integer counter;
    private Integer overtimeNum;


}
