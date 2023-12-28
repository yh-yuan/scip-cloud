package scip.permission.model.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class UserIdListVo extends UserBaseVO {

    /**
     * 前端协议字段，以后将改回realName
     */
    private String fullName;

    private String headIcon;

    private Integer gender;

    private String mobilePhone;

    private String organize;

    private String icon;

    private String type;


    @ApiModelProperty(value = "组织id树")
    private List<String> organizeIds;
}
