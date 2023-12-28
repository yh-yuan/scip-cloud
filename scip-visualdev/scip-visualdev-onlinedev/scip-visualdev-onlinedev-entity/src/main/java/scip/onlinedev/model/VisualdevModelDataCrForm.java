package scip.onlinedev.model;

import scip.engine.model.flowengine.FlowModel;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 *
 * @version V1.0.0
 * @copyright scip
 * @author scip
 *
 */
@Data
public class VisualdevModelDataCrForm extends FlowModel {
    private String data;
    private String status;

    /**
     * 流程候选人
     */
    private Map<String, List<String>> candidateList;
    private Integer flowUrgent = 1;
}
