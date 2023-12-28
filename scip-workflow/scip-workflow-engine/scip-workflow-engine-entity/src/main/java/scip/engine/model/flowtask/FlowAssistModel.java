package scip.engine.model.flowtask;

import lombok.Data;

import java.util.List;

/**
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class FlowAssistModel {
    private String ids;
    private List<String> list;
    private String templateId ;
}
