package scip.base.model.moduledataauthorize;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 数据权限 连接表单
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class DataAuthorizeLinkForm {
	private String id;
	@NotBlank(message = "必填")
	private String moduleId;
	private String linkId;
	private String linkTables;
	private String dataType;
}
