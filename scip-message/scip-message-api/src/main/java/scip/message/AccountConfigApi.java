package scip.message;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import scip.base.ActionResult;
import scip.message.entity.SendConfigTemplateEntity;
import scip.message.fallback.AccountConfigApiFallback;
import scip.message.model.accountconfig.AccountConfigInfoVO;
import scip.message.model.sendconfigtemplate.SendConfigTemplateInfoVO;
import scip.utils.FeignName;

import java.util.List;

@FeignClient(name = FeignName.MESSAGE_SERVER_NAME, fallback = AccountConfigApiFallback.class,path = "/AccountConfig")
public interface AccountConfigApi {


    @PostMapping("/infoByCode")
  AccountConfigInfoVO   infoByCode(String enCode);

    @PostMapping("/infoByAccountId")
    List<SendConfigTemplateInfoVO> infoByAccountId(String accountId);

}
