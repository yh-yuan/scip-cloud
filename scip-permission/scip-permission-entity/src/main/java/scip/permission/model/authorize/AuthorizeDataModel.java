package scip.permission.model.authorize;

import scip.util.treeutil.SumTree;
import lombok.Data;

@Data
public class AuthorizeDataModel extends SumTree {
    private  String id;
    private String fullName;
    private String icon;
    private Boolean showcheck;
    private Integer checkstate;
    private String title;
    private String moduleId;
    private String type;
    private String category;
    private Long sortCode=9999L;
    private Integer deleteMark;
    private String tenantId;
    private String templateId;
    private String newFullName;
//    private Integer isChecked;
}
