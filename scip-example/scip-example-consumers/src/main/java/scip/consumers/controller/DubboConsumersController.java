package scip.consumers.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.ActionResult;
import scip.entity.ContractEntity;
import scip.model.JwtVO;
import scip.provider.example.ContractProvider;
import scip.provider.oauth.OauthProvider;
import scip.util.ServletUtil;
import org.apache.dubbo.config.annotation.DubboReference;
import org.apache.dubbo.rpc.RpcContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@RestController
@Api(value = "Contract", tags = "Contract")
@RequestMapping("/Consumers")
public class DubboConsumersController {
    /**
     * 使用dubbo示例
     */
    @DubboReference
    private ContractProvider contractProvider;
    @DubboReference
    private OauthProvider oauthProvider;

    @ApiOperation("使用dubbo调用,获取详情")
    @GetMapping("/{id}")
    public ActionResult consumers(@PathVariable("id") String id){
        /** 不建议常规业务使用!!! */
        /** 若有个别业务需要使用dubbo调用且携带token，使用隐式参数 */
        //获取token
        String token = ServletUtil.getRequest().getHeader("Authorization");
        //传递参数 K,V
        RpcContext.getContext().setAttachment("Authorization", token);
        ContractEntity entity = contractProvider.getInfo(id);
        return ActionResult.success(entity);
    }

    @ApiOperation("使用dubbo解析token")
    @GetMapping("")
    public ActionResult tokenConsumers(){
        //获取token
        String token = ServletUtil.getRequest().getHeader("Authorization");
        RpcContext.getContext().setAttachment("Authorization", token);
        JwtVO info= oauthProvider.tokenParse(token);
        return  ActionResult.success(info);
    }
}
