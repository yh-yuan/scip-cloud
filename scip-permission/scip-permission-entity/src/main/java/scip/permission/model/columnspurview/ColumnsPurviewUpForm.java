package scip.permission.model.columnspurview;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 列表权限修改模型
 *
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class ColumnsPurviewUpForm implements Serializable {
    @ApiModelProperty("列表字段数组")
    private String fieldList;
    @ApiModelProperty("模块ID")
    @NotBlank(message = "操作模块不能为空")
    private String moduleId;
}
