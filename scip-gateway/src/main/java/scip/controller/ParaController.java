package scip.controller;

import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.context.model.SaCookie;
import cn.dev33.satoken.context.model.SaResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import io.swagger.annotations.Api;
import scip.util.ServletUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import javax.servlet.http.Cookie;
import java.io.IOException;
import java.util.Map;

@Slf4j
@RestController
@Api(tags = "统一登录", value = "ParaLogin")
public class ParaController {
    // 服务名称
    public static final String SERVER_NAME = "http://localhost:30000";

    private static final String errorUrl = "http://www.baidu.com";
    private static final String successUrl = "http://10.0.44.51/home";
    @Resource
    private RestTemplate restTemplate;


    @GetMapping("/api/para/LoginCallback")
    public void ParaLoginCallback(@RequestParam Map<String, String> parameters) throws IOException {
        SaResponse saResponse = SaHolder.getResponse();
        String code = parameters.get("code");
        if(code==null){
            return;
        }

        Object forObject = restTemplate.getForObject(SERVER_NAME + "/api/oauth/Login?grant_type=paralogin&code="+code, Object.class, "");
        if(forObject !=null){
            JSONObject tokenObj = JSON.parseObject(JSON.toJSONString(forObject));
            JSONObject dataObj = tokenObj.getJSONObject("data");
            String token = dataObj.getString("token");
            if(StringUtils.isNotBlank(token)){
                SaCookie cookie = new SaCookie("Authorization",token);
                saResponse.addCookie(cookie);
                saResponse.redirect(successUrl);
                return;
            }
        }
        return;
    }
}
