package scip.engine.model.flowtemplate;

import scip.engine.entity.FlowTaskEntity;
import scip.engine.entity.FlowTaskOperatorEntity;
import scip.engine.model.flowengine.FlowModel;
import scip.engine.model.flowengine.shuntjson.childnode.ChildNode;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlowCandidateModel {
    private FlowModel flowModel;
    private FlowTaskOperatorEntity operator;
    private ChildNode childNodeAll;
    private FlowTaskEntity flowTaskEntity;
}
