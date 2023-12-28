package scip.engine.model.flowtemplatejson;

import scip.base.Page;
import scip.base.Pagination;
import scip.base.PaginationTime;
import lombok.Data;

import java.util.List;

/**
 *
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
@Data
public class FlowTemplateJsonPage extends PaginationTime {
    private String templateId;
}
