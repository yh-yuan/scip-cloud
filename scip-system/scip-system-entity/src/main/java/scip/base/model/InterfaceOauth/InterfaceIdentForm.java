package scip.base.model.InterfaceOauth;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.Date;

/**
 * 接口认证表单
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class InterfaceIdentForm {

    @ApiModelProperty(value = "应用id")
    @NotBlank(message = "appId不能为空")
    private String appId;

    @ApiModelProperty(value = "应用名称")
    @NotBlank(message = "应用名称不能为空")
    private String appName;

    @ApiModelProperty(value = "应用秘钥")
    @NotBlank(message = "appSecret不能为空")
    private String appSecret;

    @ApiModelProperty(value = "验证签名")
    private Integer verifySignature;

    @ApiModelProperty(value = "使用期限")
    private Date usefulLife;

    @ApiModelProperty(value = "白名单")
    private String whiteList;

    @ApiModelProperty(value = "黑名单")
    private String blackList;

    @ApiModelProperty(value = "排序")
    private Long sortCode;

    @ApiModelProperty(value = "状态")
    private Integer enabledMark;

    @ApiModelProperty(value = "说明")
    private String description;

}
