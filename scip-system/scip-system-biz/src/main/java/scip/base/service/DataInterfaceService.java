package scip.base.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.ActionResult;
import scip.base.entity.DataInterfaceEntity;
import scip.base.model.datainterface.DataInterfaceActionModel;
import scip.base.model.datainterface.DataInterfacePage;
import scip.base.model.datainterface.PaginationDataInterface;
import scip.exception.DataException;

import java.util.List;
import java.util.Map;

/**
 * 数据接口业务层
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface DataInterfaceService extends IService<DataInterfaceEntity> {
    /**
     * 获取接口列表(分页)
     *
     * @param pagination 分页参数
     * @return ignore
     */
    List<DataInterfaceEntity> getList(PaginationDataInterface pagination, String dataType);

    /**
     * 获取接口列表下拉框
     *
     * @return ignore
     */
    List<DataInterfaceEntity> getList();

    /**
     * 获取接口数据
     *
     * @param id 主键
     * @return ignore
     */
    DataInterfaceEntity getInfo(String id);

    /**
     * 添加数据接口
     *
     * @param entity 实体
     */
    void create(DataInterfaceEntity entity);

    /**
     * 修改接口
     *
     * @param entity 实体
     * @param id     主键
     * @return 实体
     * @throws DataException ignore
     */
    boolean update(DataInterfaceEntity entity, String id) throws DataException;

    /**
     * 删除接口
     *
     * @param entity 实体
     */
    void delete(DataInterfaceEntity entity);

    /**
     * 判断接口名称是否重复
     *
     * @param fullName 名称
     * @param id       主键
     * @return ignore
     */
    boolean isExistByFullName(String fullName, String id);

    /**
     * 判断编码是否重复
     *
     * @param fullName 名称
     * @param id       主键
     * @return ignore
     */
    boolean isExistByEnCode(String fullName, String id);

    /**
     * 访问接口路径
     *
     * @param id 主键
     * @return ignore
     */
    ActionResult infoToId(String id);

    /**
     * 获取接口分页数据
     *
     * @param id   主键
     * @param page 分页参数
     * @return ignore
     */
    ActionResult infoToIdPageList(String id, DataInterfacePage page);

    /**
     * 获取接口详情数据
     *
     * @param id   主键
     * @param page 分页参数
     * @return ignore
     */
    Map<String, Object> infoToInfo(String id, DataInterfacePage page);

    /**
     * 访问接口路径的应用认证
     *
     * @param id       主键
     * @param tenantId 租户encode
     * @param model      需要替换的参数
     * @return ignore
     */
    ActionResult infoToIdNew(String id, String tenantId, DataInterfaceActionModel model);

    /**
     * 检查参数
     * @param
     * @return
     * @copyright 上海建科
     *
     */
    DataInterfaceActionModel checkParams(Map<String,String> map);

    /**
     * 访问接口路径
     *
     * @param id       主键
     * @param tenantId 租户encode
     * @param map      需要替换的参数
     * @return ignore
     */
    ActionResult infoToId(String id, String tenantId, Map<String, String> map);

    /**
     * 预览语句
     *
     * @param id
     * @return
     */
    Object preview(String id);

}
