package scip.permission.model.socails;

import com.alibaba.fastjson.JSONArray;
import scip.base.UserInfo;
import lombok.Data;

/**
 * 流程设计
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Data
public class SocialsUserInfo {
    UserInfo userInfo;
    JSONArray tenantUserInfo;
    String socialUnionid;
    String socialName;
}
