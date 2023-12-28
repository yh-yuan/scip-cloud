package scip.engine.model.flowcomment;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 版本: V1.0.0
 * 版权: 上海建科
 * 作者： scip
 */
@Data
public class FlowCommentListVO {

    @ApiModelProperty(value = "附件")
    private String file;

    @ApiModelProperty(value = "图片")
    private String image;

    @ApiModelProperty(value = "流程id")
    private String taskId;

    @ApiModelProperty(value = "文本")
    private String text;

    @ApiModelProperty(value = "创建人")
    private String creatorUserId;

    @ApiModelProperty(value = "创建人")
    private String creatorUser;

    @ApiModelProperty(value = "头像")
    private String creatorUserHeadIcon;

    @ApiModelProperty(value = "创建时间")
    private Long  creatorTime;

    @ApiModelProperty(value = "是否本人")
    private Boolean isDel;

    @ApiModelProperty(value = "主键")
    private String id;

}
