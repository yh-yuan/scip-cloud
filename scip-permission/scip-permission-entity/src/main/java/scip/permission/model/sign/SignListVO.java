package scip.permission.model.sign;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 个人签名
 *
 * @author scip
 * @copyright 上海建科
 *
 */
@Data
public class SignListVO {
    @ApiModelProperty(value = "id")
    private String id;
    @ApiModelProperty(value = "签名图片")
    private String signImg;
    @ApiModelProperty(value = "是否默认")
    private Integer isDefault;
}
