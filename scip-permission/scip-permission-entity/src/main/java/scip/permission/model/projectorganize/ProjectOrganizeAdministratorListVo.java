package scip.permission.model.projectorganize;

import lombok.Data;

import java.io.Serializable;

/**
 * 组织关系表模型
 *
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class ProjectOrganizeAdministratorListVo implements Serializable {
    private String id;
    private String account;
    private String realName;
    private String gender;
    private String mobilePhone;
    private String projectId;
    private String organizeId;
    private Long creatorTime;

}
