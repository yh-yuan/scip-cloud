package scip.model.projectgantt;

import scip.util.treeutil.SumTree;
import lombok.Data;

@Data
public class ProjectGanttTaskTreeModel extends SumTree {
    private String fullName;
}
