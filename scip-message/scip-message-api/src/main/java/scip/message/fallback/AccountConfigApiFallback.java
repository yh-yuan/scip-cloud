package scip.message.fallback;

import org.springframework.stereotype.Component;
import scip.message.AccountConfigApi;
import scip.message.entity.SendConfigTemplateEntity;
import scip.message.model.accountconfig.AccountConfigInfoVO;
import scip.message.model.sendconfigtemplate.SendConfigTemplateInfoVO;

import java.util.List;

@Component
public
class AccountConfigApiFallback implements AccountConfigApi {
    @Override
    public AccountConfigInfoVO infoByCode(String enCode) {
        return new AccountConfigInfoVO();
    }

    @Override
    public List<SendConfigTemplateInfoVO> infoByAccountId(String accountId) {
        return null;
    }
}
