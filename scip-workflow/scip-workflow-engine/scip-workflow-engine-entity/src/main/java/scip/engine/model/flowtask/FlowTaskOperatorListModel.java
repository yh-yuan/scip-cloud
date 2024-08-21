package scip.engine.model.flowtask;

import lombok.Data;
import scip.engine.entity.FlowTaskOperatorEntity;
import scip.engine.entity.FlowTaskOperatorRecordEntity;

import java.util.List;

@Data
public class FlowTaskOperatorListModel {

    private String flowTaskId;

    private List<FlowTaskOperatorEntity> flowTaskOperatorEntities;

    private List<FlowTaskOperatorRecordEntity> flowTaskOperatorRecordEntities;
}
