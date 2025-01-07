package scip.white;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 放行的url
 * 由下方的URL列表加上配置里的URL组合
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Component
@ConfigurationProperties("gateway")
public class GatewayWhite {


    /**
     * 放行不记录
     */
    public List<String> excludeUrl = new ArrayList<>();

    /**
     * 不验证Token, 记录访问
     */
    public List<String> whiteUrl = new ArrayList<>();

    /**
     * 禁止访问
     */
    public List<String> blockUrl = new ArrayList<>();

    public GatewayWhite(){
        interceptPath();
        whitePath();
        excludePath();
    }


    public List<String> getWhiteUrl() {
        return new ArrayList<>(whiteUrl);
    }

    public List<String> getBlockUrl() {
        return new ArrayList<>(blockUrl);
    }

    public List<String> getExcludeUrl() {
        return new ArrayList<>(excludeUrl);
    }

    public void setWhiteUrl(List<String> whiteUrl) {
        whitePath();
        this.whiteUrl.addAll(whiteUrl);
    }

    public void setBlockUrl(List<String> blockUrl) {
        interceptPath();
        this.blockUrl.addAll(blockUrl);
    }

    public void setExcludeUrl(List<String> excludeUrl) {
        excludePath();
        this.excludeUrl.addAll(excludeUrl);
    }

    private void interceptPath() {
        blockUrl.clear();
        blockUrl.add("/actuator/**");
        blockUrl.add("/api/*/actuator/**");
    }

    private void whitePath() {
        whiteUrl.clear();
        //oauth
        whiteUrl.add("/api/oauth/paraLogin");
        whiteUrl.add("/api/oauth/autoLogin");
        whiteUrl.add("/api/para/LoginCallback");
        whiteUrl.add("/api/oauth/Login/**");
        whiteUrl.add("/api/oauth/Logout/**");
        whiteUrl.add("/api/oauth/deleteWxUser/**");
        whiteUrl.add("/api/oauth/wxSub/**");
        whiteUrl.add("/api/oauth/sendMsg/**");
        // APP
        whiteUrl.add("/api/app/Version");

        //websocket
        whiteUrl.add("/api/message/websocket/*");
        whiteUrl.add("/websocket/*");
        //大屏图片
        whiteUrl.add("/api/file/VisusalImg/**");
        whiteUrl.add("/api/blade-visual/map/data");
        whiteUrl.add("/api/blade-visual/category/list");
        whiteUrl.add("/api/blade-visual/visual/put-file/**");
        //数据地图
        whiteUrl.add("/api/system/DataMap/**");
        //代码下载接口
        whiteUrl.add("/api/visualdev/Generater/DownloadVisCode");
        //多租户
        whiteUrl.add("/api/tenant");
        whiteUrl.add("/api/tenant/**");
        //extend KK
        whiteUrl.add("/api/extend/DocumentPreview/**");
        //file模块不拦截
        whiteUrl.add("/api/file/**");
        whiteUrl.add("/api/system/DictionaryData/*/Data/Selector");
        whiteUrl.add("/api/datareport/pdf/show");
        whiteUrl.add("/api/datareport/preview/loadPagePaper");
        whiteUrl.add("/api/datareport/pdf");
        whiteUrl.add("/api/datareport/word");
        whiteUrl.add("/api/datareport/excel");
        whiteUrl.add("/api/datareport/Data/*/Actions/Export");
        //报表模板导入
        whiteUrl.add("/api/datareport/import");
        whiteUrl.add("/api/system/DataInterface/*/Actions/Response");
        whiteUrl.add("/api/system/DataInterface/Actions/GetAuth");
        //swagger3
        whiteUrl.add("/api/*/v?/api-docs");
        whiteUrl.add("/swagger-ui/**");
        whiteUrl.add("/swagger-resources/**");

        whiteUrl.add("/csrf");
        whiteUrl.add("/api/oauth/ImageCode/**");
        whiteUrl.add("/api/oauth/getConfig/*");
        whiteUrl.add("/api/oauth/getLoginConfig");
        whiteUrl.add("/api/oauth/getTicketStatus/*");
        whiteUrl.add("/api/oauth/getTicket");

        whiteUrl.add("/api/message/ShortLink/**");
        whiteUrl.add("/api/message/WxGZHFunction/token");

    }

    private void excludePath(){
        excludeUrl.clear();
        excludeUrl.add("/favicon.ico");
        excludeUrl.add("/api/message/websocket/*");
        excludeUrl.add("/websocket/*");
        excludeUrl.add("/swagger-resources/**");
        excludeUrl.add("/swagger-ui/**");
    }

}
