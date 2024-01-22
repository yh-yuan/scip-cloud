package scip.fallback;


import scip.ContractApi;
import scip.base.ActionResult;
import scip.model.ContractForm;
import org.springframework.stereotype.Component;

import javax.validation.Valid;

@Component
public class ContractApiFallback implements ContractApi {
    @Override
    public ActionResult update(String id, @Valid ContractForm contractForm) {
        return null;
    }
}
