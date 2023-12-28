package scip.base.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.entity.LogEntity;
import scip.base.model.logmodel.PaginationLogModel;
import scip.permission.model.user.UserLogForm;

import java.util.List;
import java.util.Set;

/**
 * 系统日志
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface LogService extends IService<LogEntity> {

    /**
     * 列表
     *
     * @param userLogForm
     * @return
     */
    List<LogEntity> getList(UserLogForm userLogForm);

    /**
     * 列表
     *
     * @param category  日志分类
     * @param paginationTime 分页条件
     * @return
     */
    List<LogEntity> getList(int category, PaginationLogModel paginationTime);

    /**
     * 信息
     *
     * @param id 主键值
     * @return
     */
    LogEntity getInfo(String id);

    /**
     * 创建
     *
     * @param entity 实体对象
     */
    void create(LogEntity entity);

    /**
     * 删除
     *
     * @param ids id集合
     * @return
     */
    boolean delete(String[] ids);

    /**
     * 写入日志
     *
     * @param userId    用户Id
     * @param userName  用户名称
     * @param abstracts 摘要
     */
    void WriteLogAsync(String userId, String userName, String abstracts);

    /**
     * 请求日志
     *
     * @param logEntity 实体对象
     */
    void WriteLogAsync(LogEntity logEntity);

    /**
     * 请求日志
     */
    void deleteHandleLog(String type);

    /**
     * 获取操作模块名
     *
     * @return
     */
    Set<String> queryList();
}
