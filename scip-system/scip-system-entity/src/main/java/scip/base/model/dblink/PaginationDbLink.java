package scip.base.model.dblink;

import scip.base.Pagination;
import lombok.Data;

@Data
public class PaginationDbLink extends Pagination {

    private String dbType;

}
