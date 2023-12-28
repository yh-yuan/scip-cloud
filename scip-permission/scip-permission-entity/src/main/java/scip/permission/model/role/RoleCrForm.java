package scip.permission.model.role;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.NotBlank;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class RoleCrForm {
    @NotBlank(message = "必填")
    @ApiModelProperty(value = "角色名称")
    private String fullName;
    @NotBlank(message = "必填")
    @ApiModelProperty(value = "角色编号")
    private String enCode;
    @NotNull(message = "必填")
    @ApiModelProperty(value = "组织id集合")
    private List<List<String>> organizeIdsTree;
    @ApiModelProperty(value = "是否全局(1:是，0:否)")
    private Integer globalMark;
    @NotNull(message = "必填")
    @ApiModelProperty(value = "状态")
    private int enabledMark;
    private String description;
    @ApiModelProperty(value = "排序")
    private long sortCode;
}
