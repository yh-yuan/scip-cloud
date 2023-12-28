package scip.onlinedev.model.OnlineImport;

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
public class ExcelImFieldModel {
	private String id;
	private String fullName;
	private List<ExcelImFieldModel> children;

	public ExcelImFieldModel(String id, String fullName, List<ExcelImFieldModel> children) {
		this.id = id;
		this.fullName = fullName;
		this.children = children;
	}
	public ExcelImFieldModel(String id, String fullName) {
		this.id = id;
		this.fullName = fullName;
	}
}
