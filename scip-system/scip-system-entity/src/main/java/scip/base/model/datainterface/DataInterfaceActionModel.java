package scip.base.model.datainterface;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

/**
 * 访问接口参数
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@ApiModel("访问接口参数")
public class DataInterfaceActionModel {
    @ApiModelProperty("租户id")
    private String tenantId;
    @ApiModelProperty("认证字符串")
    private String authString;
    @ApiModelProperty("接口参数")
    private Map<String, String> map;
    @ApiModelProperty("接口类型")
    private String invokType;
}
