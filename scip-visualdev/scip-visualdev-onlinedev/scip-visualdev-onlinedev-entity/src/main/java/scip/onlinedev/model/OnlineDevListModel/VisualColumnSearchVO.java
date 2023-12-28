package scip.onlinedev.model.OnlineDevListModel;


import scip.model.visualJson.config.ConfigModel;
import lombok.Data;

/**
 *
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class VisualColumnSearchVO {
	/**
	 * 查询条件类型 1.等于 2.模糊 3.范围
	 */
	private String searchType;
	private String vModel;
	/**
	 * 查询值
	 */
	private Object value;
	/**
	 * 是否多选
	 */
	private Boolean multiple;
	private ConfigModel config;
	/**
	 * 省市区
	 */
	private Integer level;
	/**
	 * 时间类型格式
	 */
	private String format;
	private String type;

	/**
	 * 数据库字段
	 */
	private String field;
	private String table;

	private String selectType;
	private String ableDepIds;
	private String ablePosIds;
	private String ableUserIds;
	private String ableRoleIds;
	private String ableGroupIds;
}
