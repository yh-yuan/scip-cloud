package scip.base.model.datainterface;

import scip.base.Pagination;
import lombok.Data;

@Data
public class PaginationDataInterface extends Pagination {
    private String categoryId;
}
