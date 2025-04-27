package scip.base.model.logmodel;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ParseLogVO {
    @ApiModelProperty(value = "id")
    private String id;
    @ApiModelProperty(value = "请求时间",example = "1")
    private Long creatorTime;
    @ApiModelProperty(value = "请求用户名")
    private String userName;
    @ApiModelProperty(value = "请求IP")
    private String ipaddress;
    @ApiModelProperty(value = "请求设备")
    private String platForm;

}
