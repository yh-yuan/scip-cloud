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
public class SignForm {

    @ApiModelProperty(value = "签名图片")
    private String signImg;
    @ApiModelProperty(value = "状态")
    private Integer isDefault;

}
