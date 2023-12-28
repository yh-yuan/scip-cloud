package scip.engine.model.flowcomment;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 版本: V1.0.0
 * 版权: 上海建科
 * 作者： scip
 */
@Data
public class FlowCommentInfoVO {

    @ApiModelProperty(value = "附件")
    private String file;

    @ApiModelProperty(value = "图片")
    private String image;

    @ApiModelProperty(value = "流程id")
    private String taskId;

    @ApiModelProperty(value = "文本")
    private String text;

    @ApiModelProperty(value = "主键")
    private String id;
}
