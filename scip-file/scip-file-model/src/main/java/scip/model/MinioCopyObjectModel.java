package scip.model;

import lombok.Data;

import java.io.Serializable;

/**
 * Minio拷贝对象
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class MinioCopyObjectModel implements Serializable {
    private String folderName;
    private String objectName;
    private String copyTofolderName;
    private String copyToObjectName;

    public MinioCopyObjectModel(String folderName, String objectName, String copyTofolderName, String copyToObjectName) {
        this.folderName = folderName;
        this.objectName = objectName;
        this.copyTofolderName = copyTofolderName;
        this.copyToObjectName = copyToObjectName;
    }

    public MinioCopyObjectModel() {
    }
}
