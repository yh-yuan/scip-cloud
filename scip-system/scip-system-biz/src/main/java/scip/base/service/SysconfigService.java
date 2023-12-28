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
}
