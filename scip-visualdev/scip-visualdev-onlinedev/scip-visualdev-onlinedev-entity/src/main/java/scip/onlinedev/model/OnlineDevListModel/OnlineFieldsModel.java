package scip.onlinedev.model.OnlineDevListModel;


import scip.onlinedev.model.fields.options.ColumnOptionModel;
import lombok.Data;

import java.util.List;


/**
 *在线开发formData
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class OnlineFieldsModel {
	private StringBuilder sql;
	private List<OnlineColumnFieldModel> mastTableList;
}
