package scip.model;

import lombok.Data;

import java.io.Serializable;

/**
 * Minio
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class VisualDataImgModel implements Serializable {
    private String folderName;
    private String filePath;
    private String fileName;
    private String fileType;
    private String type;
}
