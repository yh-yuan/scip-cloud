package scip.model;


import lombok.Data;

import java.util.List;

/**
 *
 * BaseTenant模型
 * @版本： V1.0.0
 * @版权： scip
 * @作者： scip
 * @日期： 2020-12-17 16:09:07
 */
@Data
public class TenantInfoVO {
    private String id;

    private String enCode;

    private String fullName;

    private String companyName;

    private Long expiresTime;

    private String description;

    private String dbType;

    /**
     * 数据模式
     */
    private Integer dataSchema;

    /**
     * 配置连接
     */
    private List<TenantLinkModel> linkList;
}

