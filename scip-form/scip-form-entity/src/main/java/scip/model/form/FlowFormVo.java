package scip.model.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 流程表单对象
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@ApiModel("流程表单对象")
public class FlowFormVo {
    @ApiModelProperty("主键")
    private String id;

    @ApiModelProperty("表单编码")
    private String enCode;

    @ApiModelProperty("表单名称")
    private String fullName;

    @ApiModelProperty("流程类型")
    private Integer flowType;

    @ApiModelProperty("表单类型")
    private Integer formType;

    @ApiModelProperty("表单分类")
    private String category;

    @ApiModelProperty("Web地址")
    private String urlAddress;

    @ApiModelProperty("APP地址")
    private String appUrlAddress;

    @ApiModelProperty("接口路径")
    private String interfaceUrl;

    @ApiModelProperty("属性字段")
    private String propertyJson;

    @ApiModelProperty("描述")
    private String description;

    @ApiModelProperty("排序码")
    private Long sortCode;

    @ApiModelProperty("有效标志")
    private Integer enabledMark;

    @ApiModelProperty("创建时间")
    private Long creatorTime;

    @ApiModelProperty("创建用户")
    private String creatorUserId;
    @ApiModelProperty("创建用户名")
    private String creatorUser;

    @ApiModelProperty("修改时间")
    private Long lastModifyTime;

    @ApiModelProperty("修改用户")
    private String lastModifyUserId;
    @ApiModelProperty("修改用户名")
    private String lastModifyUser;

    @ApiModelProperty("删除标志")
    private Integer deleteMark;

    @ApiModelProperty("删除时间")
    private Long deleteTime;

    @ApiModelProperty("删除用户")
    private String deleteUserId;
    @ApiModelProperty("删除用户名")
    private String deleteUser;

    @ApiModelProperty("草稿版本json")
    private String draftJson;

    @ApiModelProperty("关联数据连接id")
    private String dbLinkId;

    @ApiModelProperty("关联的表")
    private String tableJson;

}
