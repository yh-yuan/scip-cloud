package scip.seatunnel.mapper;

import org.apache.ibatis.annotations.Mapper;
import scip.seatunnel.entity.BaseDblink;

@Mapper
public interface BaseDblinkMapper {
    BaseDblink selectByPrimaryKey(String fId);
}