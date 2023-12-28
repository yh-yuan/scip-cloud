package scip.message.model.messagemonitor;


import lombok.Data;
import scip.base.Pagination;

import java.util.List;

/**
 * @版本： V3.2.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2022-08-22
 */
@Data
public class MessageMonitorPagination extends Pagination {

    private String selectKey;

    private String json;

    private String dataType;

    private String superQueryJson;


    /**
     * 消息来源
     */
    private String messageSource;

    /**
     * 消息类型
     */
    private String messageType;

    /**
     * 关键词
     */
    private String keyword;

    /**
     * 发送时间（开始时间）
     */
    private String startTime;

    /**
     * 发送时间（接收时间）
     */
    private String endTime;
    /**
     * 菜单id
     */
    private String menuId;
}