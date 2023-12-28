package scip.engine.model.flowdelegate;

import scip.base.Pagination;
import lombok.Data;

/**
 * 委托发起流程列表
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class FlowDelegateStartPagination  extends Pagination {
    private String category;
    private String flowType;
}
