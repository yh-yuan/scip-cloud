package scip.base.model;

import lombok.Data;

/**
 * 可视化列表模型
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class VisualFunctionModel {
	private String fullName;
	private String enCode;
	private Integer state;
	private Integer type;
	private String tables;
	private Long creatorTime;
	private String creatorUser;
	private Long lastModifyTime;
	private String lastModifyUser;
	private Long sortCode;
	private String category;
	private String id;
	private Integer webType;
	private Integer pcIsRelease;
	private Integer appIsRelease;
	/**
	 * 是否发布
	 */
	private Integer isRelease;
	/**
	 * 是否启用流程
	 */
	private Integer enableFlow;

	/**
	 * 状态
	 */
	private Integer enabledMark;
}
