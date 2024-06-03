package scip.base.ZY.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 资源
 */
@Data
public class PermissionRedisModel implements Serializable {
    String moduleId;
    String roleId;
    String apiName;
    String enCode;
    String conditionJson;
}
