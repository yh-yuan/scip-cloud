package scip.engine.future.serviveAllUtil;

import scip.base.UserInfo;
import scip.engine.util.ServiceAllUtil;
import scip.util.UserProvider;

import java.util.Map;
import java.util.concurrent.Callable;

public class CreateOrUpdateCallable implements Callable<Boolean> {


    private UserInfo userInfo;

    private Map<String, Map<String, Object>> childAllData;

    private ServiceAllUtil serviceUtil;

    public CreateOrUpdateCallable(UserInfo userInfo, Map<String, Map<String, Object>> childAllData, ServiceAllUtil serviceUtil) {
        this.userInfo = userInfo;
        this.childAllData = childAllData;
        this.serviceUtil = serviceUtil;
    }

    @Override
    public Boolean call() throws Exception {
        UserProvider.setLocalLoginUser(userInfo);
        for (String idAll : childAllData.keySet()) {
            String[] idList = idAll.split("_scip_");
            Map<String, Object> formData = childAllData.get(idAll);
            serviceUtil.createOrUpdate(idList[1], idList[0], formData);
        }
        UserProvider.clearLocalUser();
        return true;
    }
}
