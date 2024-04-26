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
public class SystemBaeModel extends SystemCrModel implements Serializable {

    private String id;
    private Integer deleteMark;
    private String tenantId;
    private String templateId;
    private String newFullName;
    private String interfaceoauthId;


}
