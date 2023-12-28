package scip.permission.model.usergroup;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户分组管理列表返回
 *
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class GroupPaginationVO implements Serializable {
    @ApiModelProperty("主键")
    private String id;
    @ApiModelProperty("名称")
    private String fullName;
    @ApiModelProperty("编码")
    private String enCode;
    @ApiModelProperty("类型")
    private String type;
    @ApiModelProperty("说明")
    private String description;
    @ApiModelProperty("排序码")
    private Long sortCode;
    @ApiModelProperty("创建时间")
    private Long creatorTime;
    @ApiModelProperty("状态")
    private Integer enabledMark;
}
