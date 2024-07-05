package scip.seatunnel.entity;

import java.util.Date;
import lombok.Data;

/**
 * 数据连接
 */
@Data
public class BaseDblink {
    /**
    * 自然主键
    */
    private String fId;

    /**
    * 连接名称
    */
    private String fFullname;

    /**
    * 连接驱动
    */
    private String fDbtype;

    /**
    * 主机地址
    */
    private String fHost;

    /**
    * 端口
    */
    private Integer fPort;

    /**
    * 用户
    */
    private String fUsername;

    /**
    * 密码
    */
    private String fPassword;

    /**
    * 服务名称
    */
    private String fServicename;

    /**
    * 描述
    */
    private String fDescription;

    /**
    * 排序
    */
    private Long fSortcode;

    /**
    * 有效标志
    */
    private Integer fEnabledmark;

    /**
    * 创建时间
    */
    private Date fCreatortime;

    /**
    * 创建用户
    */
    private String fCreatoruserid;

    /**
    * 修改时间
    */
    private Date fLastmodifytime;

    /**
    * 修改用户
    */
    private String fLastmodifyuserid;

    /**
    * 删除标志
    */
    private Integer fDeletemark;

    /**
    * 删除时间
    */
    private Date fDeletetime;

    /**
    * 删除用户
    */
    private String fDeleteuserid;

    /**
    * 模式
    */
    private String fDbschema;

    /**
    * 表空间
    */
    private String fTablespace;

    /**
    * oracle连接参数
    */
    private String fOracleparam;

    /**
    * 租户id
    */
    private String fTenantid;

    /**
    * Oracle扩展开关 1:开启 0:关闭
    */
    private Byte fOracleExtend;

    /**
    * 模板id
    */
    private String fTemplateid;

    /**
    * 权限分配预留（作废）
    */
    private String fEngineformtype;
}