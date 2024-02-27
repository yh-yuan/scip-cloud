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
public class TenantVO {
    private String id;
    private String dbName;
    private String enCode;

    /**
     * 配置连接
     */
    private List<TenantLinkModel> linkList;
}
