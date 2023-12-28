package scip.base.model.datainterface;

import lombok.Data;

import java.io.Serializable;

/**
 * 数据接口模型
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
public class DataInterfaceModel implements Serializable {
    /**
     * 参数名称
     */
    private String field;

    /**
     * 列说明
     */
    private String fieldName;

    /**
     * 参数类型
     * 字符串  1
     * 整型    2
     * 日期时间 3
     * 浮点   4
     * 长整型  5
     * 文本   6
     */
    private String dataType;

    /**
     * 是否为空（0允许，1不允许）
     */
    private Integer required;

    /**
     * 默认值
     */
    private String defaultValue;
}
