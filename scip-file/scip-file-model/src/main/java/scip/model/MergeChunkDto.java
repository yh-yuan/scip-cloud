package scip.model;

import lombok.Data;

import java.io.Serializable;

/**
 * @Description:
 *
 */
@Data
public class MergeChunkDto implements Serializable {

    private String fileName;

    private String identifier;

    private Long filesize;

    private String extension;

    private String fileType;

    private String type;

    private String parentId;
}
