package scip.util;

import cn.hutool.http.HttpRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.Base64Utils;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * 流程设计
 *
 * @author scip
 * @version V3.4.2
 * @copyright scip
 * @date 2022/8/8 19:01:02
 */
@Component
public class SsoUtil {
    @Value("${spring.sso.enabled:false}")
    private boolean enabled;

    @Value("${spring.sso.url:}")
    private String maxkeyUrl;

    @Value("${spring.sso.appId:}")
    private String appId;

    @Value("${spring.sso.secret:}")
    private String secret;

    public static final String BASIC = "Basic ";

    public static final String INST_SYNCHRO_URI = "/api/idm/inst/synchro";

    /**
     * first UpperCase
     */
    public static final String HEADER_Authorization = "Authorization";


    /**
     * first UpperCase
     */
    public static final String RES_CODE = "code";
    /**
     * first UpperCase
     */
    public static final String SUCCESS = "0";

    /**
     * 调用租户初始化接口
     *
     * @param
     * @return
     * @copyright scip
     * @date 2022/8/8
     */
    public boolean createdMaxkey(String tenantId) {
        Map<String, String> headers = new HashMap<>();
        headers.put(HEADER_Authorization, createBasic());
        try {

            String object = this.sendHttpHeaderGet(maxkeyUrl + INST_SYNCHRO_URI + "?tenantId=" + tenantId, headers);
            System.out.println(object);
            if (StringUtil.isNotEmpty(object)) {
                Map<String, Object> result = JsonUtil.stringToMap(object);
                if (result.get(RES_CODE) == null) {
                    return false;
                }
                String code = result.get(RES_CODE).toString();
                if (SUCCESS.equals(code)) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private String createBasic() {
        String authUserPass = appId + ":" + secret;
        String encodedAuthUserPass = new String(Base64Utils.encode(authUserPass.getBytes()));
        return this.BASIC + encodedAuthUserPass;
    }

    private String sendHttpHeaderGet(String httpUrl, Map<String, String> headers) {
        HttpRequest request = HttpRequest.get(httpUrl)
                .timeout(210000);
        Iterator var3 = headers.entrySet().iterator();
        while (var3.hasNext()) {
            Map.Entry<String, String> entry = (Map.Entry) var3.next();
            String key = ((String) entry.getKey()).toString();
            String value = ((String) entry.getValue()).toString();
            request.header(key, value);
        }
        return request.execute().body();
    }

    public boolean isEnabled() {
        return enabled;
    }
}
