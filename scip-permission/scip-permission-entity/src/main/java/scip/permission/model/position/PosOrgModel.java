package scip.permission.model.position;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import scip.util.treeutil.SumTree;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class PosOrgModel extends SumTree {

   @ApiModelProperty(value = "名称")
   private String fullName;
   @ApiModelProperty(value = "状态")
   private Integer enabledMark;
   @JSONField(name = "category")
   private String type;
   @ApiModelProperty(value = "图标")
   private String icon;
   @ApiModelProperty(value = "排序")
   private String sortCode;
   @ApiModelProperty(value = "创建时间")
   private Date creatorTime;


   private String organize;
   @ApiModelProperty(value = "组织id树")
   private List<String> organizeIds;
}
