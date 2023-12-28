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
public class ImageVO implements Serializable {
    private String domain;
    private String link;
    private String name;
    private String originalName;
}
