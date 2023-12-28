package scip.base.model;

import lombok.Data;

/**
 * 同步菜单类型
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class VisualDevPubModel {
	private Integer pc;
	private Integer app;
	private String pcModuleParentId;
	private String appModuleParentId;
	private String pcSystemId;
	private String appSystemId;
}
