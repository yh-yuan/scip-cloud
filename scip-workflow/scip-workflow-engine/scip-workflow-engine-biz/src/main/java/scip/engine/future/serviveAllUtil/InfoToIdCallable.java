package scip.engine.future.serviveAllUtil;

import scip.base.UserInfo;
import scip.engine.model.flowmessage.FlowParameterModel;
import scip.engine.util.ServiceAllUtil;
import scip.util.UserProvider;

import java.util.List;
import java.util.concurrent.Callable;

public class InfoToIdCallable implements Callable<Boolean> {

    private UserInfo userInfo;

    private List<FlowParameterModel> parameterModels;

    private ServiceAllUtil serviceUtil;

    public InfoToIdCallable(UserInfo userInfo, List<FlowParameterModel> parameterModels, ServiceAllUtil serviceUtil) {
        this.userInfo = userInfo;
        this.parameterModels = parameterModels;
        this.serviceUtil = serviceUtil;
    }

    @Override
    public Boolean call() throws Exception {
        UserProvider.setLocalLoginUser(userInfo);
        for (FlowParameterModel model : parameterModels) {
            serviceUtil.infoToId(model.getInterId(), model.getParameterMap());
        }
        UserProvider.clearLocalUser();
        return true;
    }
}
