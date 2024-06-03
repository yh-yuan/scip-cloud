package scip.base.model.baseApi.vo;


import lombok.Data;
import scip.base.Pagination;
@Data
public class PaginationModuleApiVO extends Pagination {
    private  String modelId;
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
