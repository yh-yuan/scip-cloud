package scip.engine.model.flowtask;

import scip.engine.entity.FlowTaskOperatorEntity;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class FlowCountersignModel {
    private String taskNodeId;
    private List<FlowTaskOperatorEntity> operatorList = new ArrayList<>();
    private Boolean fixed = false;
    private double pass = 100;
    private List<FlowTaskOperatorEntity> passNumList = new ArrayList<>();
}
