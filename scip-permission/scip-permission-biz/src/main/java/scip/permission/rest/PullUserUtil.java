package scip.permission.rest;

import scip.permission.connector.HttpRequestUserInfoService;
import scip.permission.entity.UserEntity;
import scip.util.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 推送工具类
 *
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Slf4j
@Component
public class PullUserUtil {


    private static HttpRequestUserInfoService httpRequestUserInfoService;

    public PullUserUtil(@Autowired(required = false) HttpRequestUserInfoService httpRequestUserInfoService){
        PullUserUtil.httpRequestUserInfoService = httpRequestUserInfoService;
    }

    /**
     * 推送到
     *
     * @param userEntity
     * @param method
     * @param tenantId
     */
    public static void syncUser(UserEntity userEntity, String method, String tenantId) {
        if (httpRequestUserInfoService != null) {
            Map<String, Object> map = JsonUtil.entityToMap(userEntity);
            httpRequestUserInfoService.syncUserInfo(map, method, tenantId);
        }
    }

}
