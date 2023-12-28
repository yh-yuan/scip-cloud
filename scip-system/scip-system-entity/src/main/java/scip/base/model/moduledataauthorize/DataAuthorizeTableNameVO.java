package scip.base.model.moduledataauthorize;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class DataAuthorizeTableNameVO {
	private String linkId;
	private List<String> linkTables;
}
