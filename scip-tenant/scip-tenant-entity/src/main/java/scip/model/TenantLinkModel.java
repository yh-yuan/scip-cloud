package scip.model;

import lombok.Data;

import java.io.Serializable;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class TenantLinkModel implements Serializable {
    /**
     * id
     */
    public String id;

    /**
     * 数据库名
     */
    public String serviceName;

    /**
     * 用户名
     */
    public String userName;

//    /**
//     * 状态(1-可用,0-禁用)
//     */
//    public Integer enabledMark;

    /**
     * 端口
     */
    public String port;

    /**
     * 连接名称
     */
    public String fullName;

    /**
     * 主机地址
     */
    public String host;

    /**
     * 密码
     */
    public String password;

//    /**
//     * 排序
//     */
//    public Long sortCode;

    /**
     * 模式
     */
    public String dbSchema;

//    /**
//     * 表空间
//     */
//    public String tableSpace;

    /**
     * 连接配置（0：主，1：从）
     */
    public Integer configType;

    /**
     * 数据库类型
     */
    public String dbType;

//    /**
//     * Oracle参数字段
//     */
//    public String oracleParam;

    /**
     * 自定义连接语句
     */
    public String connectionStr;

//    /**
//     * 租户id
//     */
//    public String tenantId;
}
