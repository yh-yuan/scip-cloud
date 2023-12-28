package scip.onlinedev.model.OnlineImport;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 导入失败的数据
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class VisualImportModel {
	private List<Map<String, Object>> list;
}
