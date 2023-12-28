package scip.granter;

import scip.service.impl.UserDetailsByUserAccountServiceImpl;
import scip.service.UserDetailService;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 *
 * @author scip开发平台组
 * @copyright 上海建科
 */
@Component
public class UserDetailsServiceBuilder {


    private final Map<String, UserDetailService> userDetailServices = new ConcurrentHashMap<>();

    public UserDetailsServiceBuilder(Map<String, UserDetailService> userDetailServices) {
        userDetailServices.forEach(this.userDetailServices::put);
    }


    /**
     * 根据类型获取合适的UserDetailService
     * @param detailType
     * @return
     */
    public UserDetailService getUserDetailService(String detailType){
        if(detailType == null){
            detailType = UserDetailsByUserAccountServiceImpl.USER_TYPE;
        }
        return userDetailServices.get(detailType);
    }

}
