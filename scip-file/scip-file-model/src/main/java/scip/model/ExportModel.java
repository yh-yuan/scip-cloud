package scip.model;

import lombok.Data;

/**
 * 导出模型
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class ExportModel {
    private Object clazz;
    private String filePath;
    private String id;
    private String fileName;
    private String tableName;

    public ExportModel() {
    }

    public ExportModel(Object clazz, String filePath, String id, String fileName, String tableName) {
        this.clazz = clazz;
        this.filePath = filePath;
        this.id = id;
        this.fileName = fileName;
        this.tableName = tableName;
    }
}
