package scip.permission.model.authorize;

import scip.util.treeutil.SumTree;
import lombok.Data;


@Data
public class AuthorizeModel extends SumTree {
    private String id;
    private String fullName;
    private String icon;
    private long sortCode;
    private Integer deleteMark;
    private String tenantId;
    private String templateId;
    private String newFullName;
//    private Integer isChecked;
//    private String itemId;
}
