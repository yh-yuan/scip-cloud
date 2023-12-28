package scip.wx;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import scip.entity.MiniProgram;
import scip.entity.WxToken;
import scip.utils.PooledHttpClientUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
public class WxService {

    //@Value("${wx.appid}")
    private String app_id = "wx938e57ce242255af";

    //@Value("${wx.secret}")
    private String secret = "d52059fd42fec529529da4352be338e9";

    //@Value("${wx.pagepath}")
    private static String page_path = "pages/exceedTime/index";


    //private String app_id = "wx31fd045f7150b896";

    //private String secret = "28a0499738047fcae92ca96f2d29f8e6";

    private static String jscode_session_url = "https://api.weixin.qq.com/sns/jscode2session";

    //private static String send_msg_url = "https://api.weixin.qq.com/cgi-bin/message/subscribe/send?access_token=%s";

    private static String send_msg_url = "https://api.weixin.qq.com/cgi-bin/message/wxopen/template/uniform_send?access_token=%s";


    private static String access_token_url = "https://api.weixin.qq.com/cgi-bin/token";

    private String grant_type = "authorization_code";

    private String accessToken;

    private static String[] subTypes = new String[]{
            "4KNU0nw0PHUbqv4FWQpTlpv6-HFSeLdlYd1kABs-Jvg",
            "QHDcLq4mbBObzfyma0ZjgE77d6J2v0sRCrrRnk99IP0"
    };

    @PostConstruct
    @Scheduled(cron = "0 0/10 * * * ?")
    public void getAccessToken() {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("appid", app_id);
            params.put("secret", secret);
            params.put("grant_type", "client_credential");
            String result = PooledHttpClientUtils.doGet(access_token_url, new HashMap<>(), params);
            this.accessToken = JSON.parseObject(result).getString("access_token");
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }

    public WxToken getWxToken(String js_code) {
        Map<String, Object> params = new HashMap<>();
        params.put("appid",app_id);
        params.put("secret", secret);
        params.put("js_code", js_code);
        params.put("grant_type", grant_type);
        String result = PooledHttpClientUtils.doGet(jscode_session_url, new HashMap<>(), params);
        WxToken wxToken = JSON.parseObject(result, WxToken.class);
        return wxToken;
    }

    public JSONObject sendMsg(String openid, int subType, String data) {
        getAccessToken();
        String url = String.format(send_msg_url, this.accessToken);
        Map<String, Object> params = new HashMap<>();
        MiniProgram miniProgram = new MiniProgram();
        miniProgram.setAppid(app_id);
        miniProgram.setPagepath(page_path);

//        Map<String, Object> weappTemplateMsg = new HashMap<>();
//        weappTemplateMsg.put("template_id", subTypes[subType]);
//        weappTemplateMsg.put("page", page_path);
//        weappTemplateMsg.put("miniprogram_state","trial");
//        weappTemplateMsg.put("data", JSON.parseObject(data));

        params.put("touser", openid);
//        params.put("weapp_template_msg",weappTemplateMsg);
        params.put("template_id", subTypes[subType]);
        params.put("page", miniProgram.getPagepath());
        params.put("miniprogram_state","trial");
        params.put("data", JSON.parseObject(data));
        params.put("lang","zh_CN");
        String result = PooledHttpClientUtils.doPost(url, new HashMap<>(), params, true);
        return JSON.parseObject(result);
    }

    public JSONObject getTemplateList() {
        getAccessToken();
        String url = String.format("https://api.weixin.qq.com/wxaapi/newtmpl/gettemplate?access_token=%s", this.accessToken);
        String result = PooledHttpClientUtils.doGet(url, new HashMap<>());
        return JSON.parseObject(result);
    }

}
