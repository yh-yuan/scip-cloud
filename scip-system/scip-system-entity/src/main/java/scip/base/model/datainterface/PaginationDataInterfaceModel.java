package scip.base.model.datainterface;

import lombok.Data;

import java.io.Serializable;

/**
 * 工作流选择时使用
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class PaginationDataInterfaceModel extends PaginationDataInterface implements Serializable {
    /**
     * 请求方式
     */
    private String dataType;
}
