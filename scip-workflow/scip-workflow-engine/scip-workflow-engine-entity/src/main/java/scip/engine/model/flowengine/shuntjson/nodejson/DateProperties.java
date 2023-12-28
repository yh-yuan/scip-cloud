package scip.engine.model.flowengine.shuntjson.nodejson;

import lombok.Data;

import java.util.Date;

/**
 * 解析引擎
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class DateProperties {

    /**定时器**/
    private String title;
    private Integer day = 0;
    private Integer hour = 0;
    private Integer minute = 0;
    private Integer second = 0;
    /**判断是否有定时器**/
    private Boolean time = false;
    /**定时器id**/
    private String nodeId;
    /**定时器下一节点**/
    private String nextId;
    /**定时任务结束时间**/
    private Date date;

}
