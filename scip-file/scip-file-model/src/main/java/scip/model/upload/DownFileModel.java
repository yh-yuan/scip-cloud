package scip.model.upload;

import lombok.Data;

import java.io.Serializable;

/**
 * 下载文件模型
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class DownFileModel implements Serializable {
    protected String folderName;
    protected String objectName;

    public DownFileModel() {
    }

    public DownFileModel(String folderName, String objectName) {
        this.folderName = folderName;
        this.objectName = objectName;
    }
}
