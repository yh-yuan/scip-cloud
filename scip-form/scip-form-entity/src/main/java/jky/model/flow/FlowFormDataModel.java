package scip.model.flow;

import scip.permission.entity.UserEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FlowFormDataModel {
    private String formId;
    private String id;
    private Map<String, Object> map;
    private UserEntity delegateUser;
}
