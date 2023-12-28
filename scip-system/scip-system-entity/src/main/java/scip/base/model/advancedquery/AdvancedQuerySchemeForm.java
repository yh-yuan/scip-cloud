package scip.base.model.advancedquery;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 *
 * 高级查询表单
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class AdvancedQuerySchemeForm implements Serializable {
	@NotBlank(message = "必填")
	private String fullName;
	@NotBlank(message = "必填")
	private String conditionJson;
	@NotBlank(message = "必填")
	private String matchLogic;
	@NotBlank(message = "当前菜单不能为空")
	private String moduleId;
}
