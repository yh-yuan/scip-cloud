package scip.model;

import io.swagger.annotations.ApiModelProperty;
import scip.entity.WxToken;
import lombok.Data;

@Data
//@Builder
public class LoginVO {
    @ApiModelProperty(value = "token")
    private String token;
    @ApiModelProperty(value = "主题")
    private String theme;
    @ApiModelProperty(value = "微信token")
    private WxToken wxToken;
    @ApiModelProperty(value = "应用id")
    private String clientId;
    @ApiModelProperty(value = "应用秘钥")
    private String clientSecret;
    @ApiModelProperty(value = "单点登录目标Uri")
    private String targetUri;
}
