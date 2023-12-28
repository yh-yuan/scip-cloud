package scip.onlinedev.model.OnlineImport;

import lombok.Data;

import java.util.List;

/**
 *
 * @version V1.0.0
 * @copyright scip
 * @author scip
 *
 */
@Data
public class ImportExcelFieldModel {
    private String tableField;
    private String field;
    private String fullName;
    private List<ImportExcelFieldModel> children;
}
