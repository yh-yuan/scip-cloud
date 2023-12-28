package scip.onlinedev.model.OnlineImport;

import lombok.Data;

/**
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class OnlineExportExceptionVO {
    private String tableField;
    private String field;
    private String label;
}
