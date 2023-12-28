package scip.engine.model.flowengine;

import scip.base.Pagination;
import lombok.Data;

@Data
public class FlowPagination extends Pagination {
    private String category;
    private Integer flowType;
}
