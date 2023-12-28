package scip.model.email;

import scip.base.PaginationTime;
import lombok.Data;

@Data
public class PaginationEmail extends PaginationTime {
    private String type;
}
