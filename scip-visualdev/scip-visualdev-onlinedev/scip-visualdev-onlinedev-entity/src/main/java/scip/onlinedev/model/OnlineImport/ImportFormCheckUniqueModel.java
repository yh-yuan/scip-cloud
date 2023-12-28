package scip.onlinedev.model.OnlineImport;

import lombok.Data;

import java.sql.Connection;

/**
 * 导入验证 表单验证
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class ImportFormCheckUniqueModel {
	private boolean isUpdate;
	private boolean isMain;
	private String id;
	/**
	 * 主键
	 */
	private Connection connection;
	private Integer primaryKeyPolicy;
}
