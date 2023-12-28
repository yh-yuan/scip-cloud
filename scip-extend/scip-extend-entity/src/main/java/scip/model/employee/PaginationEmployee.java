package scip.model.employee;

import scip.base.PaginationTime;
import lombok.Data;

@Data
public class PaginationEmployee extends PaginationTime {
    private String condition;
}
