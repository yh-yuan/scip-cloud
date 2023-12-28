package scip.generater.model.FormDesign;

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
public class ColumnChildListModel {
	private String label;
	private String tableField;
	private String vModel;
	private List<ColumnListModel> fields;
}
