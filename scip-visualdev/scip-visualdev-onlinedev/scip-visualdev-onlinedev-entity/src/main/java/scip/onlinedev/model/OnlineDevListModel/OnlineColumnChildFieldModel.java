package scip.onlinedev.model.OnlineDevListModel;

import lombok.Data;

import java.util.List;

/**
 * 列表子表
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class OnlineColumnChildFieldModel {
	/**
	 * 子表表名
	 */
	private String table;
	/**
	 * 关联外键
	 */
	private String tableField;

	/**
	 * 关联主键
	 */
	private String relationField;

	/**
	 * 子表字段集合
	 */
	private List<String> fieldList;

}
