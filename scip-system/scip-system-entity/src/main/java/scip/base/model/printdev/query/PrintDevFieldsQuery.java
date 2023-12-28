package scip.base.model.printdev.query;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * 打印模板-数查询对象
 *
 * @author scip YY
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class PrintDevFieldsQuery {

    /**
     * sql语句
     */
    @NotBlank(message = "必填")
    @ApiModelProperty(value = "sql语句")
    private String sqlTemplate;

    /**
     * 连接id
     */
    @NotBlank(message = "必填")
    @ApiModelProperty(value = "连接id")
    private String dbLinkId;

}
