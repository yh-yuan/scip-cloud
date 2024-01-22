package scip.permission.model.authorize;


import lombok.Data;

@Data
public class DataValuesQuery {

    private String type;
    private String moduleIds;
    private String category;
    private String tenantId;

}
