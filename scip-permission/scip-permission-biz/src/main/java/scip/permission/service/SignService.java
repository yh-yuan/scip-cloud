package scip.permission.service;

import com.baomidou.mybatisplus.extension.service.IService;
import scip.permission.entity.SignEntity;


import java.util.List;

/**
 * 个人签名
 *
 * @author scip
 * @copyright 上海建科
 *
 */
public interface SignService extends IService<SignEntity> {


    /**
     * 列表
     *
     * @return 个人签名集合
     */
    List<SignEntity> getList();





    /**
     * 创建
     *
     * @param entity 实体对象
     */
    boolean create(SignEntity entity);



    /**
     * 删除
     *
     * @param entity 实体对象
     */
    boolean delete(String id);


    boolean  updateDefault(String id);


    //获取默认
    SignEntity  getDefaultByUserId(String id);
}
