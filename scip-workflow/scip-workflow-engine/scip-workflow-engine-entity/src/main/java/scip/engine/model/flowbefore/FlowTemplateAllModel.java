package scip.engine.model.flowbefore;

import scip.engine.entity.FlowTemplateEntity;
import scip.engine.entity.FlowTemplateJsonEntity;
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
public class FlowTemplateAllModel {
    private FlowTemplateJsonEntity templateJson;
    private FlowTemplateEntity template;
}
