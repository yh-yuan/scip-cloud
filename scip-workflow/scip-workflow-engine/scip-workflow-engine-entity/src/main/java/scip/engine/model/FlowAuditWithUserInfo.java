package scip.engine.model;

import lombok.Data;
import scip.base.UserInfo;
import scip.engine.model.flowengine.FlowModel;

@Data
public class FlowAuditWithUserInfo extends FlowModel {

    private UserInfo userInfo;
}
