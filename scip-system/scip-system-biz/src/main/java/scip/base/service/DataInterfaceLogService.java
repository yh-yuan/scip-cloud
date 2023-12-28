package scip.base.service;


import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.Pagination;
import scip.base.entity.DataInterfaceLogEntity;
import scip.base.model.InterfaceOauth.PaginationIntrfaceLog;

import java.util.List;

/**
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public interface DataInterfaceLogService extends IService<DataInterfaceLogEntity> {

    /**
     * 添加日志
     *
     * @param dateInterfaceId 接口Id
     * @param invokWasteTime  执行时间
     */
    void create(String dateInterfaceId, Integer invokWasteTime);

    /**
     * 获取调用日志列表
     *
     * @param invokId 接口id
     * @return
     */
    List<DataInterfaceLogEntity> getList(String invokId, Pagination pagination);

    /**
     * 通过权限判断添加日志
     *
     * @param dateInterfaceId 接口Id
     * @param invokWasteTime  执行时间
     */
    void create(String dateInterfaceId, Integer invokWasteTime,String appId,String invokType);

    /**
     * 获取调用日志列表(多id)
     *
     * @param invokIds    接口ids
     * @param pagination 分页参数
     * @return ignore
     */
    List<DataInterfaceLogEntity> getListByIds(String appId,List<String> invokIds, PaginationIntrfaceLog pagination);

}
