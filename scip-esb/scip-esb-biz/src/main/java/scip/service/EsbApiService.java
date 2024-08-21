package scip.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.entity.BaseMessagebusCustomerApi;

/**
 * esb-impl
 * 版本： V3.0.0
 * 版权： 上海建科(https://www.scipsoft.com)
 * 作者： scip
 * 日期： 2020-12-31
 *
 * @author ly
 */
public interface EsbApiService extends IService<BaseMessagebusCustomerApi> {

    /**
     * 发布配置
     *
     * @param interfaceId
     * @throws Exception
     */
    void publish(String interfaceId) throws Exception;

    /**
     * 是否发布判断 是走发布还是更新
     *
     * @param interfaceId
     * @throws Exception
     */
    void apiSixUpdate(String interfaceId) throws Exception;

    /**
     * 停止某个路由
     *
     * @param interfaceId
     * @param type
     * @param status
     * @throws Exception
     */
    void put(String interfaceId, String type, Integer status) throws Exception;

    /**
     * 更新配置
     *
     * @param interfaceId
     * @throws Exception
     */
    void update(String interfaceId) throws Exception;
}
