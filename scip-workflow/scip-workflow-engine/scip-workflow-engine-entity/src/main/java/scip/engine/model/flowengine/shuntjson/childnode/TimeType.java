package scip.engine.model.flowengine.shuntjson.childnode;

/**
 * 解析引擎
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 */
public enum TimeType {

    /**
     * 天
     */
    Day("day"),
    /**
     * 小时
     */
    Hour("hour"),
    /**
     * 秒
     */
    Minute("minute");

    private String message;

    TimeType(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
