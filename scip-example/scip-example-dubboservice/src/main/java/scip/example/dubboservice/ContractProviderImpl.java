package scip.example.dubboservice;

import scip.base.UserInfo;
import scip.entity.ContractEntity;
import scip.provider.example.ContractProvider;
import scip.service.ContractService;
import scip.util.UserProvider;
import org.apache.dubbo.config.annotation.DubboService;
import org.apache.dubbo.rpc.RpcContext;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@DubboService
public class ContractProviderImpl implements ContractProvider {
    @Autowired
    private ContractService contractService;
    @Autowired
    private UserProvider userProvider;

    @Override
    public ContractEntity getInfo(String id) {
        /** 获取传递过来的值 */
        String token = RpcContext.getContext().getAttachment("Authorization");
        //通过token获取当前登录信息
        UserInfo userInfo = userProvider.get(token);
        /** 使用dubbo传输的类必须序列化 */
        ContractEntity entity = contractService.getInfo(id);
        return entity;
    }
}
