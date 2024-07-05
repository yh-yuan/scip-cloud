package scip.filter;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.context.SaHolder;
import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.reactor.filter.SaReactorFilter;
import cn.dev33.satoken.router.SaRouter;
import cn.dev33.satoken.stp.StpUtil;
import cn.dev33.satoken.util.SaFoxUtil;
import cn.dev33.satoken.util.SaResult;
import scip.base.ActionResultCode;
import scip.config.ConfigValueUtil;
import scip.consts.AuthConsts;
import scip.util.CollectionUtils;
import scip.util.UserProvider;
import scip.white.GatewayWhite;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.Collections;


/**
 * 网关验证token
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Slf4j
@Configuration
@Component
public class AuthFilter implements GlobalFilter {

    @Autowired
    private ConfigValueUtil configValueUtil;


    // 注册 Sa-Token全局过滤器
    @Bean
    public SaReactorFilter getSaReactorFilter(GatewayWhite gatewayWhite) {
        return new SaReactorFilter()
            // 拦截地址
            .addInclude("/**")
            .setExcludeList(gatewayWhite.excludeUrl)
            // 鉴权方法：每次访问进入
            .setAuth(obj -> {
                if(log.isInfoEnabled()){
                    log.info("请求路径: {}", SaHolder.getRequest().getRequestPath());
                }
                //拦截路径
                SaRouter.match(gatewayWhite.blockUrl).back("接口无法访问");
                //测试不验证 鉴权服务重启测试模式不清除Token就够了
                //SaRouter.match((r)->"true".equals(configValueUtil.getTestVersion())).stop();
                //白名单不拦截
               SaRouter.match(gatewayWhite.whiteUrl).stop();

//                if(StpUtil.isLogin() == false) {
//                    String back = SaFoxUtil.joinParam(SaHolder.getRequest().getUrl(), Spring.getRequest().getQueryString());
//                    SaHolder.getResponse().redirect("/sso/login?back=" + SaFoxUtil.encodeUrl(back));
//                    SaRouter.back();
//                }

               //  登录校验 -- 拦截所有路由
                SaRouter.match("/**", r -> {

                    StpUtil.checkLogin();
                });
                SaRouter.match(Arrays.asList("/**"), gatewayWhite.whiteUrl, ()-> StpUtil.checkLogin());

            }).setError(e -> {
                SaHolder.getResponse().addHeader("Content-Type","application/json; charset=utf-8");
                if(e instanceof NotLoginException){
                    return SaResult.error(ActionResultCode.SessionOverdue.getMessage()).setCode(ActionResultCode.SessionOverdue.getCode());
                }
                log.error(e.getMessage(), e);
                return SaResult.error("系统异常.").setCode(ActionResultCode.Exception.getCode());
            });
    }

    /**
     * 全局过滤器，为请求添加 Id-Token
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerWebExchange newExchange = exchange;
        if(configValueUtil.isEnableInnerAuth()){
            ServerHttpRequest newRequest = exchange
                    .getRequest()
                    .mutate()
                    // 为请求追加 Id-Token 参数
                    .header(AuthConsts.INNER_TOKEN_KEY, UserProvider.getInnerAuthToken())
                    .build();
            newExchange = exchange.mutate().request(newRequest).build();
        }
        return chain.filter(newExchange);
    }

}
