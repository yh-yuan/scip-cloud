package scip.model.document;

import scip.base.Page;
import lombok.Data;

@Data
public class PageDocument extends Page {
    private String parentId;
}
