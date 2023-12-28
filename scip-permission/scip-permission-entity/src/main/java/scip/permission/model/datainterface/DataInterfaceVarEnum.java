package scip.permission.model.datainterface;

/**
 * 接口数据配置系统变量
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public enum DataInterfaceVarEnum {

	/**
	 * 当前用户
	 */
	USER("@user"),
	/**
	 * 当前组织及子组织
	 */
	ORGANDSUB("@currentOrganizationAndSuborganization"),
	/**
	 * 当前用户及下属
	 */
	USERANDSUB("@currentUsersAndSubordinates"),
	/**
	 * 当前分管组织
	 */
	CHARORG("@chargeorganization"),
	/**
	 * 当前组织
	 */
	ORG("@organization"),
	/**
	 * 当前分管组织及子组织
	 */
	CHARORGANDSUB("@currentChargeorganizationAndSuborganization")
	;
	private String condition;

	DataInterfaceVarEnum(String condition) {
		this.condition = condition;
	}

	public String getCondition() {
		return condition;
	}
	public void setCondition(String condition) {
		this.condition = condition;
	}
}
