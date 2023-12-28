package scip.base.model.InterfaceOauth;

import io.swagger.annotations.ApiModelProperty;
import scip.base.model.datainterface.DataInterfaceVo;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 接口认证vo
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class InterfaceIdentVo {

    @ApiModelProperty(value = "id")
    private String id;

    @ApiModelProperty(value = "应用id")
    private String appId;

    @ApiModelProperty(value = "应用名称")
    private String appName;

    @ApiModelProperty(value = "应用秘钥")
    private String appSecret;

    @ApiModelProperty(value = "验证签名")
    private Integer verifySignature;

    @ApiModelProperty(value = "使用期限")
    private Long usefulLife;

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

    @ApiModelProperty(value = "创建人id")
    private String creatorUserId;

    @ApiModelProperty(value = "创建人")
    private String creatorUser;

    @ApiModelProperty(value = "创建时间")
    private Long creatorTime;

    @ApiModelProperty(value = "修改人id")
    private String lastModifyUserId;

    @ApiModelProperty(value = "修改人")
    private String lastModifyUser;

    @ApiModelProperty(value = "修改时间")
    private Long lastModifyTime;

    @ApiModelProperty(value = "租户id")
    private String tenantId;



    /**
     * 接口列表
     */
    @ApiModelProperty(value = "接口列表字符串")
    private String dataInterfaceIds;
    /**
     * 接口列表
     */
    @ApiModelProperty(value = "接口列表")
    private List<DataInterfaceVo> list;
}
