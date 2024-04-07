package scip.base.ZY.dto;

import lombok.Data;

/**
 * 数据源对像
 */
@Data
public class DatasourceDTO {
    //    (value = "数据源名称 ")
    private String sourceName;

    //   (value = "数据源类型")
    private String sourceType;

    //    (value = "连接驱动")
    private String driverClassName;

    //    value = "连接url")
    private String url;
    private String username;

    private String remark;
    private String password;
    private Integer status;
}
