package scip.engine.model.flowtemplate;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FlowPageListVO {
    @ApiModelProperty(value = "流程编码")
    private String enCode;
    @ApiModelProperty(value = "流程名称")
    private String fullName;
    @ApiModelProperty(value = "主键")
    private String id;
    @ApiModelProperty(value = "流程分类")
    private String category;
    @ApiModelProperty(value = "表单类型")
    private Integer formType;
    @ApiModelProperty(value = "流程类型")
    private Integer type;
    @ApiModelProperty(value = "可见类型")
    private Integer visibleType;
    @ApiModelProperty(value = "版本号")
    private String version;
    @ApiModelProperty(value = "排序码")
    private Long sortCode;
    @ApiModelProperty(value = "图标")
    private String icon;
    @ApiModelProperty(value = "图标背景色")
    private String iconBackground;
    @ApiModelProperty(value = "创建人")
    private String creatorUser;
    @ApiModelProperty(value = "创建时间")
    private Long creatorTime;
    @ApiModelProperty(value = "有效标志")
    private Integer enabledMark;
    private Integer hasAssistBtn = 0;
}
