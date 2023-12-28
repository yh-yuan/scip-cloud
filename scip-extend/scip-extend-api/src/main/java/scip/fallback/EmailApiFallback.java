package scip.fallback;

import scip.model.entity.EmailReceiveEntity;
import scip.EmailApi;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EmailApiFallback implements EmailApi {
    @Override
    public List<EmailReceiveEntity> getReceiveList() {
        return null;
    }
}
