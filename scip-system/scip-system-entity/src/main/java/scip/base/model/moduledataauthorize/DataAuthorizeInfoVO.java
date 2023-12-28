package scip.base.model.moduledataauthorize;

import lombok.Data;

@Data
public class DataAuthorizeInfoVO {


    private String id;

    private String fullName;

    private String enCode;

    private String type;

    private String conditionSymbol;

    private String conditionText;
    private String moduleId;

    private String description;
    private Integer fieldRule;
    private String bindTable;
    private String childTableKey;
}
