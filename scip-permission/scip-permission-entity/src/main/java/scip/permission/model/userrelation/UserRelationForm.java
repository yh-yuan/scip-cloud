package scip.permission.model.userrelation;

import lombok.Data;

import java.util.List;

@Data
public class UserRelationForm {
   private String objectType;
   private List<String> userIds;
}
