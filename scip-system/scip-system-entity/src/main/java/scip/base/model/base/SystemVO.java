package scip.base.model.base;

import lombok.Data;

import java.io.Serializable;

/**
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class SystemVO implements Serializable {

    private String id;

    private String fullName;

    private String enCode;

    private String icon;

    private Long sortCode;

    private Integer enabledMark;

    private String description;

    private String propertyJson;

}
