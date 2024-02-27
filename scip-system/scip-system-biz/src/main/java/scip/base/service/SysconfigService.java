package scip.base.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.model.BaseSystemInfo;
import scip.base.entity.SysConfigEntity;

import java.util.List;

/**
 * 系统配置
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
public interface SysconfigService extends IService<SysConfigEntity> {

    /**
     * 列表
     *
     * @param type
     * @return
     */
    List<SysConfigEntity> getList(String type);
    List<SysConfigEntity> selectAllBaseInfo();
    /**
     * 信息
     *
     * @return
     */
    BaseSystemInfo getWeChatInfo();

    /**
     * 获取系统配置
     * @return
     */
    BaseSystemInfo getSysInfo();
    /**
     * 保存系统配置
     *
     * @param entitys 实体对象
     * @return
     */
    void save(List<SysConfigEntity> entitys);
    /**
     * 保存公众号配置
     *
     * @param entitys 实体对象
     * @return
     */
    boolean saveMp(List<SysConfigEntity> entitys);
    /**
     * 保存企业号配置
     *
     * @param entitys 实体对象
     */
    void saveQyh(List<SysConfigEntity> entitys);

    /**
     * 获取租户ID不为null的系统配置数据
     * @return
     */
    BaseSystemInfo getSysInfoForLocal(String tenantId);

    /**
     * 获取租户id不为null的系统配置,存在2种租户信息数据默认取第一个租户数据
     * @param sysConfig
     * @param tenantId
     * @return
     */
    List<SysConfigEntity> getListForTenantId(String sysConfig, String  tenantId);

    /**
     * 获取租户id为null的系统配置
     * @return
     */
    BaseSystemInfo getSysInfoForCloud();

    /**
     * 获取公有租户的配置
     * @param sysConfig
     * @return
     */
    List<SysConfigEntity> getListForCloud(String sysConfig);

}
