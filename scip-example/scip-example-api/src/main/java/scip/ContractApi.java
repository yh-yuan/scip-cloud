package scip;

import org.springframework.web.bind.annotation.PostMapping;
import scip.fallback.ContractApiFallback;
import scip.model.ContractForm;
import scip.utils.FeignName;
import scip.base.ActionResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

@FeignClient(name = FeignName.EXAMPLE_SERVER_NAME , fallback = ContractApiFallback.class, path = "/Contract")
public interface ContractApi {
    @PostMapping("/Update/{id}")
    ActionResult update(@PathVariable("id") String id, @RequestBody @Valid ContractForm contractForm);
}
