package scip.message.model.sendmessageconfig;


import lombok.Data;
import scip.base.Pagination;

import java.util.List;

/**
 * @版本： V3.2.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2022-08-19
 */
@Data
public class SendMessageConfigPagination extends Pagination {

    private String selectKey;

    private String json;

    private String dataType;

    private String superQueryJson;


    /**
     * 状态
     */
    private String enabledMark;
    /**
     * 模板类型
     */
    private String templateType;

    /**
     * 消息来源
     */
    private String messageSource;

    /**
     * 关键词
     */
    private String keyword;
    /**
     * 菜单id
     */
    private String menuId;
}