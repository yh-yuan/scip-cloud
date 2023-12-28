package scip.engine.model.flowengine.shuntjson.childnode;

import lombok.Data;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class LimitModel {
    /**
     * 限时设置 0.关闭  1.自定义  2.同步发起配置
     */
    private Integer on = 0;
    /**
     * 开始时间 0-接收时间，1-发起时间，2-表单变量
     */
    private Integer nodeLimit = 0;
    /**
     * 表单字段key
     */
    private String formField = "";
    /**
     * 处理限定时长默认24 （小时）
     */
    private Integer duringDeal = 24;
}

