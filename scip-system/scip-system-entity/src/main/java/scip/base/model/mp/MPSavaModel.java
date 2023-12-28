package scip.base.model.mp;

import scip.base.entity.SysConfigEntity;
import lombok.Data;

import java.util.List;

@Data
public class MPSavaModel {
    private List<SysConfigEntity> entitys;

    public MPSavaModel(List<SysConfigEntity> entitys) {
        this.entitys = entitys;
    }
}
