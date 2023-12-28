package scip.engine.model.flowtask;

import scip.engine.entity.FlowTaskEntity;
import scip.engine.model.FlowHandleModel;
import lombok.Data;

@Data
public class FlowRevokeModel {
    private FlowTaskEntity flowTaskEntity;
    private FlowHandleModel flowHandleModel;
}
