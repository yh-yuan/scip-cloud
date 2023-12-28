package scip.generater.model.FormDesign;

import scip.model.visualJson.config.ConfigModel;
import lombok.Data;

/**
 * 代码生成器查询条件
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class SearchTypeModel {
	private String vModel;
	private String dataType;
	private Integer searchType;
	private String label;
	private String scipKey;
	private String format;
	private String multiple;
	/**
	 * 搜索框显示
	 */
	private String placeholder;
	private ConfigModel config;

	private String TableName;
	private String afterVModel;

	private String showLevel;
}
