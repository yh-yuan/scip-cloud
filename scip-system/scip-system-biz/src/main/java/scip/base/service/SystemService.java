package scip.base.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.base.entity.SystemEntity;
import scip.base.model.systemconfig.PaginationSystem;

import java.util.List;

/**
 * 系统
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
public interface SystemService extends IService<SystemEntity> {

    /**
     * 获取系统列表
     *
     * @param keyword
     * @return
     */
    List<SystemEntity> getList(String keyword, Boolean filterEnableMark);

    /**
     * 获取系统列表(分页)
     * @param pagination 参数
     * @param filterEnableMark
     * @return
     */
    List<SystemEntity> getListByPage(PaginationSystem pagination, Boolean filterEnableMark);


    /**
     * 获取详情
     *
     * @param id
     * @return
     */
    SystemEntity getInfo(String id);

    /**
     * 获取详情
     *
     * @param interfaceoauthId
     * @return
     */
    SystemEntity getInfoByInterfaceId(String interfaceoauthId);

    /**
     * 判断系统名称是否重复
     *
     * @param id
     * @param fullName
     * @return
     */
    Boolean isExistFullName(String id, String fullName);

    /**
     * 判断系统编码是否重复
     *
     * @param id
     * @param enCode
     * @return
     */
    Boolean isExistEnCode(String id, String enCode);

    /**
     * 新建
     *
     * @param entity
     * @return
     */
    Boolean create(SystemEntity entity);

    /**
     * 新建
     *
     * @param entity
     * @return
     */
    Boolean update(String id, SystemEntity entity);

    /**
     * 删除
     *
     * @param id
     * @return
     */
    Boolean delete(String id);

    /**
     *
     * 通过id获取系统列表
     *
     * @param list
     * @return
     */
    List<SystemEntity> getListByIds(List<String> list);

    /**
     * 获取主系统
     *
     * @return
     */
    SystemEntity getMainSystem();

    /**
     * 获取主系统
     *
     * @param systemIds
     * @return
     */
    List<SystemEntity> getMainSys(List<String> systemIds);
}
