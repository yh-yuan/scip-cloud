package scip.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * @author ly
 * 2024/5/8
 */
@Data
public class HawtioRouteMessageVO implements Serializable {

    /**
     * 总线ID
     */
    private String fBusId;

    /**
     * 运行状态 启动/停止   中文
     */
    private String operationalStatus;

    /**
     * 服务名称
     */
    private String serviceName;

    /**
     * 路由名称
     */
    private String routeName;

    /**
     * 注册时间
     */
    private String registrationTime;

    /**
     * 注册时间-开始    yyyy-MM-dd HH:mm:ss
     */
    private String registrationTimeStart;

    /**
     * 注册时间-结束    yyyy-MM-dd HH:mm:ss
     */
    private String registrationTimeEnd;

    /**
     * 消息成功发送数量
     */
    private String success;

    /**
     * 消息失败发送数量
     */
    private String failed;

    /**
     * 消息数量
     */
    private String num;

    /**
     * 平均耗时
     */
    private String meanProcessingTime;

    /**
     * 当前页
     */
    private Integer pageNum;

    /**
     * 每页数
     */
    private Integer pageSize;

}
