package scip.base.model.datainterface;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 工作流调用弹框时使用
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class DataInterfaceGetListVO implements Serializable {
    @ApiModelProperty(value = "主键Id")
    private String id;
    @ApiModelProperty(value = "接口名称")
    private String fullName;
    @ApiModelProperty(value = "接口类型")
    private String dataType;
    @ApiModelProperty(value = "类别")
    private String requestMethod;
    @ApiModelProperty(value = "编码")
    private String enCode;
    @ApiModelProperty(value = "请求参数")
    private String requestParameters;
}
