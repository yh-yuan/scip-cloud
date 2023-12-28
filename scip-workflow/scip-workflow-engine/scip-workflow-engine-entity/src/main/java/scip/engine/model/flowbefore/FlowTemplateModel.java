package scip.engine.model.flowbefore;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class FlowTemplateModel {
    private String id;
    private String templateId;
    private String fullName;
    private Integer visibleType;
    private String flowTemplateJson;
    private String version;
    private Integer type;
}
