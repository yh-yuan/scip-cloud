package scip.base.model.read;

import lombok.Data;

/**
 *
 * @version V1.0.0
 * @copyright scip
 * @author scip
 *
 */
@Data
public class ReadModel {
    private String folderName;
    private String fileName;
    private String fileContent;
    private String fileType;
    private String id;
}
