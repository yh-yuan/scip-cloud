package scip.permission;

import scip.permission.entity.OrganizeAdministratorEntity;
import scip.permission.fallback.OrganizeAdminTratorApiFallback;
import scip.utils.FeignName;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * 获取组织信息Api
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@FeignClient(name = FeignName.PERMISSION_SERVER_NAME ,fallback = OrganizeAdminTratorApiFallback.class,path = "/organizeAdminIsTrator")
public interface OrganizeAdminTratorApi {

    /**
     * 获取 机构分级管理员信息
     * @param userId
     * @param organizeId
     * @return
     */
    @GetMapping("/getUserId/{userId}/{organizeId}")
    OrganizeAdministratorEntity getUserId(@PathVariable("userId") String userId, @PathVariable("organizeId") String organizeId) ;


    /**
     * 根据userId获取列表
     * @param userId
     * @return
     */
    @GetMapping("/getOrganizeAdminIsTratorEntity/{userId}")
    List<OrganizeAdministratorEntity> getOrganizeAdminIsTratorEntity(@PathVariable("userId") String userId);

    /**
     * 获取
     * @param userID
     * @return
     */
    @GetMapping("/getListByUserID/{userId}")
    List<OrganizeAdministratorEntity> getListByUserID(@PathVariable("userId")String userID);
}
