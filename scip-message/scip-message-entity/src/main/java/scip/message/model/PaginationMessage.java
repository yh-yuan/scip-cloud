package scip.message.model;

import scip.base.Pagination;
import lombok.Data;

@Data
public class PaginationMessage extends Pagination {

    private String type;

    private String parentType;

    private String bussinessType;

    private String isRead;

    private String userId;
}
