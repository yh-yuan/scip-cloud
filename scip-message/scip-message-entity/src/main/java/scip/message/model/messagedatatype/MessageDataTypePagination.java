package scip.message.model.messagedatatype;


import lombok.Data;
import scip.base.Pagination;

import java.util.List;

/**
 * @版本： V3.2.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2022-08-18
 */
@Data
public class MessageDataTypePagination extends Pagination {

    private String selectKey;

    private String json;

    private String dataType;

    private String superQueryJson;


    /**
     * 数据名称
     */
    private String name;

    /**
     * 数据编码
     */
    private String code;
    /**
     * 菜单id
     */
    private String menuId;
}