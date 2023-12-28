package scip.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import scip.model.entity.DocumentEntity;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 知识文档
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface DocumentMapper extends BaseMapper<DocumentEntity> {

    /**
     * 列表（共享给我）
     * @param userId
     * @return
     */
   List<DocumentEntity> getShareTomeList(@Param("userId") String userId);

    /**
     * 列表（全部下级数据）
     * @param folderId
     * @return
     */
    List<DocumentEntity> getChildList(@Param("folderId") String folderId);

    int trashRecovery(@Param("id") String id);
}
