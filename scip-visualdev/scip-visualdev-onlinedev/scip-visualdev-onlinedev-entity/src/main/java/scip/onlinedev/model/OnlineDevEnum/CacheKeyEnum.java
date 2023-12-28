package scip.onlinedev.model.OnlineDevEnum;

/**
 *
 * 在线开发缓存的key
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public enum CacheKeyEnum {
	/**
	 * 修改用户，创建用户，用户组件
	 */
	USER("_user","用户"),

	POS("_position","岗位"),

	ORG("_organization","组织"),

	AllORG("_organizationAll","组织多级"),

	PRO("_province","省份"),

	ROLE("_role","角色"),

	GROUP("_group","分组");
	private final String name;
	private final String message;

	CacheKeyEnum(String name, String message) {
		this.name = name;
		this.message = message;
	}

	public String getName() {
		return name;
	}

	public String getMessage() {
		return message;
	}


}
