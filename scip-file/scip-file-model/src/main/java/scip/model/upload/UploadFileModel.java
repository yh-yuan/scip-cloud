package scip.model.upload;

import lombok.Data;

import java.io.InputStream;
import java.io.Serializable;

/**
 * 文件上传模型
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class UploadFileModel implements Serializable {
    protected String folderName;
    protected String objectName;
    private String filePath;
    private InputStream is;
    private byte[] barray;

    public UploadFileModel(String filePath, String folderName, String objectName) {
        this.filePath = filePath;
        this.folderName = folderName;
        this.objectName = objectName;
    }

    public UploadFileModel(String folderName, String objectName, String filePath, byte[] barray) {
        this.folderName = folderName;
        this.objectName = objectName;
        this.filePath = filePath;
        this.barray = barray;
    }

    public UploadFileModel(String folderName, String objectName, byte[] barray) {
        this.folderName = folderName;
        this.objectName = objectName;
        this.barray = barray;
    }

    public UploadFileModel(String folderName, String objectName, String filePath, InputStream is) {
        this.folderName = folderName;
        this.objectName = objectName;
        this.filePath = filePath;
        this.is = is;
    }

    public UploadFileModel() {
    }
}
