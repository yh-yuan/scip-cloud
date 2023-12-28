package scip.message.model.websocket;

import scip.message.entity.IMContentEntity;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 消息分页返回模型
 *
 * @author scip开发平台组
 * @version V1.0.0
 * @copyright scip
 *
 */
@Data
@Builder
public class PaginationMessageVo implements Serializable {

    /**
     * 消息列表
     */
    private List<IMContentEntity> list;

    /**
     * 分页参数
     */
    private PaginationMessageModel pagination;

    /**
     * 方法名
     */
    private String method;
}
