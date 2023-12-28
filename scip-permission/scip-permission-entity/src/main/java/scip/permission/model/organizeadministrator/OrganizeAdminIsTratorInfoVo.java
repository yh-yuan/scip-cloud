package scip.permission.model.organizeadministrator;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *
 * 机构分级管理员
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class OrganizeAdminIsTratorInfoVo {

    /** 自然主键 **/
    @ApiModelProperty("自然主键")
    private String id;
    /** 用户主键 **/
    @ApiModelProperty("用户主键")
    private String userId;
    /** 机构主键 **/
    @ApiModelProperty("机构主键")
    private String organizeId;
    /** 机构类型 **/
    @ApiModelProperty("机构类型")
    private String organizeType;
    /** 本层添加 **/
    @ApiModelProperty("本层添加")
    private Integer thisLayerAdd;
    /** 本层编辑 **/
    @ApiModelProperty("本层编辑")
    private Integer thisLayerEdit;
    /** 本层删除 **/
    @ApiModelProperty("本层删除")
    private Integer thisLayerDelete;
    /** 子层添加 **/
    @ApiModelProperty("子层添加")
    private Integer subLayerAdd;
    /** 子层编辑 **/
    @ApiModelProperty("子层编辑")
    private Integer subLayerEdit;
    /** 子层删除 **/
    @ApiModelProperty("子层删除")
    private Integer subLayerDelete;
    /** 描述 **/
    @ApiModelProperty("描述")
    private String description;


}
