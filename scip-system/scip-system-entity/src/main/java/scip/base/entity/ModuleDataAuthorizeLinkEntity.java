package scip.base.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


/**
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
@TableName("base_moduledataauthorizelink")
public class ModuleDataAuthorizeLinkEntity {

	/**
	 * 数据连接主键
	 */
	@TableId("F_ID")
	private String id;

	/**
	 * 菜单主键
	 */
	@TableField("F_MODULEID")
	private String moduleId;

	/**
	 * 数据源连接
	 */
	@TableField("F_LINKID")
	private String linkId;

	/**
	 * 连接表名
	 */
	@TableField("F_LINKTABLES")
	private String linkTables;

	/**
	 * 权限类型（表单权限，数据权限，列表权限）
	 */
	@TableField("F_TYPE")
	private String dataType;

	/**
	 * 租户id
	 */
	@TableField("F_TENANTID")
	private String tenantId;

	/**
	 * 模板id
	 */
	@TableField("F_TemplateId")
	private String templateId;
}
