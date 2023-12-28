package scip.permission.model.organize;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class OrganizeByAuthModel extends OrganizeModel {

    @ApiModelProperty("是否可选")
    private Boolean disabled = false;

}
