package scip.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * app常用数据
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class AppFlowListAllVO {
    @ApiModelProperty(value = "主键")
    private String id;
    @ApiModelProperty(value = "名称")
    private String fullName;
    @ApiModelProperty(value = "图标")
    private String icon;
    @ApiModelProperty(value = "图标背景色")
    private String iconBackground;
    @ApiModelProperty(value = "编码")
    private String enCode;
    @ApiModelProperty(value = "是否常用")
    private Boolean isData;
}
