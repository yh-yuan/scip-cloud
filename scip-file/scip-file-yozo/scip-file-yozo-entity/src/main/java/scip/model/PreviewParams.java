package scip.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 *
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class PreviewParams {
	@ApiModelProperty(value = "文件名")
	private String fileName;
	@ApiModelProperty(value = "预览文件id")
	private String fileVersionId;
	@ApiModelProperty(value = "文件下载路径")
	private String fileDownloadUrl;
}
