package scip.base.model;
/**
 * 模板类型
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public enum VisualWebTypeEnum {
	/**
	 * 模板类型
	 */
	FORM(1,"表单"),
	FORM_LIST(2,"列表");

	VisualWebTypeEnum(Integer type, String modelName) {
		this.type = type;
		this.modelName = modelName;
	}

	public Integer getType() {
		return type;
	}

	public String getModelName() {
		return modelName;
	}

	private Integer type;
	private String modelName;

}
