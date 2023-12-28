package scip.base.model.datainterface;

import scip.base.Pagination;
import lombok.Data;

import java.util.List;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class DataInterfacePage extends Pagination {

    //远端接口id
    private String interfaceId;
    //保存字段
    private String propsValue;
    //查询字段
    private String relationField;
    //查询字段（多个）
    private String columnOptions;
    //数据id
    private String id;

    private Object ids;

    private List<DataInterfaceModel> paramList;

}
