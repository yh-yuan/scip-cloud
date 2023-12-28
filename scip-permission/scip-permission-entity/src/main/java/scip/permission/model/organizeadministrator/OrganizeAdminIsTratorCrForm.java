package scip.permission.model.organizeadministrator;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;

/**
 * 机构分级管理员
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class OrganizeAdminIsTratorCrForm implements Serializable {

    /**
     * 用户主键
     **/
    @ApiModelProperty("用户主键")
    @NotBlank(message = "管理员不能为空")
    private String userId;

    private List<OrganizeAdministratorCrModel> orgAdminModel;

}
