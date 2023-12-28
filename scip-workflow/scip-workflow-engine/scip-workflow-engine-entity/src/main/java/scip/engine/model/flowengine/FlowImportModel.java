package scip.engine.model.flowengine;

import scip.engine.entity.FlowEngineVisibleEntity;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 *
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class FlowImportModel {
    private Map<String, Object> flowEngine;
    private List<FlowEngineVisibleEntity> visibleList;
}
