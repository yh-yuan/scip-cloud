package scip.base.model;

import scip.model.visualJson.FieLdsModel;
import scip.model.visualJson.FormDataModel;
import scip.model.visualJson.TableModel;
import lombok.Data;

import java.util.List;

/**
 * json格式化对象（在线开发对象）
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class VisualDevJsonModel {
	private String id;
	private String fullName;
	private Integer type;
	private List<TableModel> visualTables;
	private FormDataModel formData;
	private ColumnDataModel columnData;
	private ColumnDataModel appColumnData;
	private String dbLinkId;
	private Integer webType;
	private List<FieLdsModel> formListModels;
	private boolean flowEnable;
}
