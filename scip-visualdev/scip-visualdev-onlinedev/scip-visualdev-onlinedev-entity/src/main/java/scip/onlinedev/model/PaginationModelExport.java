package scip.onlinedev.model;


import scip.base.Pagination;
import lombok.Data;

@Data
public class PaginationModelExport extends PaginationModel {
    private String[] selectKey;
    private String json;
}
