package scip.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 文件VO
 *
 * @author ly
 * 2024/4/19
 */
@Data
public class FileVO implements Serializable {

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 文件内容
     */
    private String text;
}
