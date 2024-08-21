package scip.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class FileParams {
	@ApiModelProperty(value = "路径")
	private String folderName;
	@ApiModelProperty(value = "文件名")
	private String fileName;
}
