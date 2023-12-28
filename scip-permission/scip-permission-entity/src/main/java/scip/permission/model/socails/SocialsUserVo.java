package scip.permission.model.socails;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 第三方信息
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("第三方信息")
public class SocialsUserVo {
    @ApiModelProperty("类型")
    private String enname;
    @ApiModelProperty("名称")
    private String name;
    @ApiModelProperty("描述")
    private String describetion;
    @ApiModelProperty("版本")
    private String since;
    @ApiModelProperty("logo")
    private String logo;
    @ApiModelProperty("官网api文档")
    private String apiDoc;
    @ApiModelProperty("是否首页展示")
    private boolean isLatest;
    @ApiModelProperty("图标")
    private String icon;
    @ApiModelProperty("绑定对象")
    private SocialsUserModel entity;
    @ApiModelProperty("获取登录地址")
    private String renderUrl;
}
