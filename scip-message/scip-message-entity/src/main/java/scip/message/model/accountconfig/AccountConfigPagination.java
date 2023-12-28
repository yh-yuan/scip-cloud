package scip.message.model.accountconfig;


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
public class AccountConfigPagination extends Pagination {

    private String selectKey;

    private String json;

    private String dataType;

    private String superQueryJson;



    /**
     * WebHook类型
     */
    private String webhookType;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 配置类型(2：邮箱，3：短信，4：钉钉，5：企业，6：飞书，7：webhook)
     */
    private String type;

    /**
     * 状态
     */
    private String enabledMark;

    /**
     *  关键字
     **/
    private String keyword;


    /**
     * 菜单id
     */
    private String menuId;
}