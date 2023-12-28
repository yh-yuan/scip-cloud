package scip.model;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 第三方未绑定模型
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
@AllArgsConstructor
public class SocialUnbindModel {
    String socialType;
    String socialUnionid;
    String socialName;
}
