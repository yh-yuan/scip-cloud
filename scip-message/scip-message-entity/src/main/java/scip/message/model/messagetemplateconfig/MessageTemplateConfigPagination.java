package scip.message.model.messagetemplateconfig;


import lombok.Data;
import scip.base.Pagination;

/**
 * @版本： V3.2.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2022-08-18
 */
@Data
public class MessageTemplateConfigPagination extends Pagination {

    private String selectKey;

    private String json;

    private String dataType;

    private String superQueryJson;



    /**
     * 模板类型
     */
    private String templateType;

    /**
     * 消息类型
     */
    private String messageType;

    /**
     * 关键词
     */
    private String keyword;

    /**
     * 状态
     */
    private String enabledMark;

    /**
     * 消息来源
     */
    private String messageSource;

    /**
     * 菜单id
     */
    private String menuId;
}