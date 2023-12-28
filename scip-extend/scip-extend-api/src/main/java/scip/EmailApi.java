package scip;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import scip.fallback.EmailApiFallback;
import scip.model.entity.EmailReceiveEntity;
import scip.utils.FeignName;

import java.util.List;

@FeignClient(name = FeignName.EXTEND_SERVER_NAME, fallback = EmailApiFallback.class, path = "/Email")
public interface EmailApi {
    /**
     * 列表（收件箱）
     *
     * @return
     */
    @GetMapping("/GetReceiveList")
    List<EmailReceiveEntity> getReceiveList();

}
