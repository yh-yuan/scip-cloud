package scip.engine.model.flowdelegate;

import scip.base.Pagination;
import lombok.Data;

/**
 * 流程设计
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class FlowDelegatePagination extends Pagination {
    private String myOrDelagateToMe;
}
