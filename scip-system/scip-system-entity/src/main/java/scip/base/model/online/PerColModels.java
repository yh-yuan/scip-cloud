package scip.base.model.online;

import lombok.Data;

import java.util.List;

/**
 *
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class PerColModels {
	/**
	 * 数据权限
	 */
	private List<AuthFlieds> dataPermission;

	/**
	 * 表单权限
	 */
	private List<AuthFlieds> formPermission;

	/**
	 * 列表权限
	 */
	private List<AuthFlieds> listPermission;

	/**
	 * 按钮权限
	 */
	private List<AuthFlieds> buttonPermission;

	/**
	 * 数据权限方案
	 */
	private List<AuthFlieds> dataPermissionScheme;

}
