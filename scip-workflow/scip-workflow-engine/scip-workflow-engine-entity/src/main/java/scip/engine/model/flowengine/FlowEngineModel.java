package scip.engine.model.flowengine;

import lombok.Data;

/**
 *
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class FlowEngineModel {
    private Boolean required;
    private String filedId;
    private String filedName;
    private String scipKey;
    private boolean multiple;

}
