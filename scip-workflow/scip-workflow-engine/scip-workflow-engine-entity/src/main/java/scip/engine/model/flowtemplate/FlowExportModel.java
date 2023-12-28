package scip.engine.model.flowtemplate;

import scip.engine.entity.FlowEngineVisibleEntity;
import scip.engine.entity.FlowTemplateEntity;
import scip.engine.entity.FlowTemplateJsonEntity;
import lombok.Data;

import java.util.List;

/**
 *
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class FlowExportModel {

    private FlowTemplateEntity templateEntity;
    private FlowTemplateJsonEntity templateJsonEntity;
    private List<FlowEngineVisibleEntity> visibleList;

}
