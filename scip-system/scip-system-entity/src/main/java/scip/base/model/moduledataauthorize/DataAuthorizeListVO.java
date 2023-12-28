package scip.base.model.moduledataauthorize;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DataAuthorizeListVO {

    private String id;

    private String fullName;

    private String enCode;

    private String type;

    private String conditionSymbol;

    private String conditionSymbolName;

    private String conditionText;

    private String bindTable;

    private String fieldRule;
}
