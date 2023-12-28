package scip.base.model.logmodel;

import lombok.Data;

import java.io.Serializable;

/**
 * 操作日志模型
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class HandleLogVO implements Serializable {

    /**
     * id
     */
    public String id;

    /**
     * 请求时间
     */
    public Long creatorTime;

    /**
     * 请求用户名
     */
    public String userName;

    /**
     * 请求IP
     */
    public String ipaddress;

    /**
     * 请求设备
     */
    public String platForm;

    /**
     * 操作模块
     */
    public String moduleName;

    /**
     * 操作类型
     */
    public String requestMethod;

    /**
     * 请求耗时
     */
    public int requestDuration;

    /**
     * 操作记录
     */
    public String json;

}
