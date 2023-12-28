package scip.base.model.InterfaceOauth;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 接口认证列表对象
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class InterfaceIdentListVo {
    @ApiModelProperty(value = "id")
    private String id;

    @ApiModelProperty(value = "应用id")
    private String appId;

    @ApiModelProperty(value = "应用名称")
    private String appName;

    @ApiModelProperty(value = "使用期限")
    private Long usefulLife;

    @ApiModelProperty(value = "创建人id")
    private String creatorUserId;

    @ApiModelProperty(value = "创建人")
    private String creatorUser;

    @ApiModelProperty(value = "创建时间")
    private Long creatorTime;

    @ApiModelProperty(value = "修改时间")
    private Long lastModifyTime;

    @ApiModelProperty(value = "排序")
    private Long sortCode;

    @ApiModelProperty(value = "状态")
    private Integer enabledMark;

    @ApiModelProperty(value = "租户id")
    private String tenantId;

    @ApiModelProperty(value = "绑定接口")
    private String dataInterfaceIds;
}
