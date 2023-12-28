package scip.permission.model.organize;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import scip.util.treeutil.SumTree;
import lombok.Data;

import java.util.List;


@Data
public class OrganizeModel extends SumTree {
    private String fullName;
    private String enCode;
    private Long creatorTime;
    private String manager;
    private String description;
    private int enabledMark;
    private String icon;
    @JSONField(name="category")
    private String  type;
    private long sortCode;
    private String organizeIdTree;
    private String organize;

    @ApiModelProperty(value = "组织id树")
    private List<String> organizeIds;

    private String lastFullName;
}
