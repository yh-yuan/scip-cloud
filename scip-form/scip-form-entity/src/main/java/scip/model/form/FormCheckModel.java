package scip.model.form;

import lombok.Data;
import org.mybatis.dynamic.sql.select.render.SelectStatementProvider;

/**
 *
 * 表单验证
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class FormCheckModel {
	private String label;
	private SelectStatementProvider statementProvider;
}
