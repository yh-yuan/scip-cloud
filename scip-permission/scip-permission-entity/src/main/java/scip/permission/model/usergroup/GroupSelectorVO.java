package scip.permission.model.usergroup;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class GroupSelectorVO implements Serializable {

    @ApiModelProperty("主键")
    private String id;
    @ApiModelProperty("名称")
    private String fullName;
    /**
     * 子集个数
     */
    private Long num;
    /**
     * 子集
     */
    private List<GroupSelectorVO> children;
    private String parentId;
    private String type;

    private Integer enabledMark;

    private String icon;
}
