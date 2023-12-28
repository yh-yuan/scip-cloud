package scip.permission.model.organize;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 组织树模型
 *
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class OrganizeSelectorByAuthVO extends OrganizeSelectorVO implements Serializable {

    @ApiModelProperty("是否可选")
    private Boolean disabled = false;

}
