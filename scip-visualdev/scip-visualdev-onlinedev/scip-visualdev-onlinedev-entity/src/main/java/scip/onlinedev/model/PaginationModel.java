package scip.onlinedev.model;


import scip.base.Pagination;
import lombok.Data;

@Data
public class PaginationModel extends Pagination {
    private String queryJson;
    private String menuId;
    private String relationField;
    private String columnOptions;
    private String dataType;
    /**
     * 高级查询
     */
    private String superQueryJson;
}
