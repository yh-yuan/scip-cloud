package scip.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.TenantAccountEntity;
import scip.base.ActionResult;
import scip.base.vo.PageListVO;
import scip.base.vo.PaginationVO;
import scip.model.TenantPage;
import scip.model.user.*;
import scip.service.TenantAccountService;
import scip.util.JsonUtil;
import scip.util.Md5Util;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * base_account
 *
 * @版本： V3.2.0
 * @版权： scip
 * @作者： scip
 * @日期： 2021-09-18
 */
@Slf4j
@RestController
@Api(tags = "base_account", value = "example")
@RequestMapping("/account")
public class TenantAccountController {

    @Autowired
    private TenantAccountService tenantAccountService;

    /**
     * 列表
     *
     * @param tenantPage
     * @return
     */
    @ApiOperation("列表")
    @GetMapping("/getList")
    public ActionResult list(@RequestBody TenantPage tenantPage)  {
        List<TenantAccountEntity> list = tenantAccountService.getList(tenantPage);
        List<TenantAccountListVO> listVO = JsonUtil.getJsonToList(list, TenantAccountListVO.class);
        PageListVO vo = new PageListVO();
        vo.setList(listVO);
        PaginationVO page = JsonUtil.getJsonToBean(tenantPage, PaginationVO.class);
        vo.setPagination(page);
        return ActionResult.success(vo);
    }


    /**
     * 创建
     *
     * @param accountForm
     * @return
     */
    @ApiOperation("创建")
    @PostMapping
    public ActionResult create(@RequestBody TenantAccountCrForm accountForm)  {
        TenantAccountEntity entity = JsonUtil.getJsonToBean(accountForm, TenantAccountEntity.class);
        TenantAccountEntity tenantAccountEntity= tenantAccountService.getInfoByAccount(entity.getAccount());
        if(tenantAccountEntity!=null){
            return ActionResult.fail("账户名称不能重复");
        }
        tenantAccountService.create(entity);
        return ActionResult.success("保存成功");
    }


    /**
     * 信息
     *
     * @param id
     * @return
     */
    @ApiOperation("信息")
    @GetMapping("/{id}")
    public ActionResult info(@PathVariable("id") String id) {
        TenantAccountEntity entity = tenantAccountService.getInfo(id);
        TenantAccountInfoVO vo = JsonUtil.getJsonToBean(entity, TenantAccountInfoVO.class);
        return ActionResult.success(vo);
    }

    /**
     * 更新
     *
     * @param id
     * @return
     */
    @ApiOperation("更新")
    @PutMapping("/{id}")
    public ActionResult update(@PathVariable("id") String id, @RequestBody TenantAccountUpForm tenantAccountUpForm){
        TenantAccountEntity entity = tenantAccountService.getInfo(id);
        if (entity != null) {
            TenantAccountEntity subentity = JsonUtil.getJsonToBean(tenantAccountUpForm, TenantAccountEntity.class);
            if(!subentity.getAccount().equals(entity.getAccount())){
                return ActionResult.fail("更新失败，账号名称不允许修改");
            }
            tenantAccountService.update(id, subentity);
            return ActionResult.success("更新成功");
        } else {
            return ActionResult.fail("更新失败，数据不存在");
        }
    }

    /**
     * 修改密码
     *
     * @param id
     * @return
     */
    @ApiOperation("修改密码")
    @PutMapping  ("/ModifyPassword/{id}")
    public ActionResult modifyPassword(@PathVariable("id") String id, @RequestBody TenantAccountPasswordForm tenantAccountPasswordForm){
        TenantAccountEntity entity = tenantAccountService.getInfo(id);
        if (entity != null) {
            if (!tenantAccountPasswordForm.getAccount().equals("admin")) {
                return ActionResult.fail("权限不足，请联系管理员");
            }
            entity.setPassword(Md5Util.getStringMd5(tenantAccountPasswordForm.getUserPassword()));
            tenantAccountService.update(id, entity);
            return ActionResult.success("更新成功");
        } else {
            return ActionResult.fail("更新失败，数据不存在");
        }
    }

    /**
     * 删除
     *
     * @param id
     * @return
     */
    @ApiOperation("删除")
    @DeleteMapping("/{id}")
    public ActionResult delete(@PathVariable("id") String id) {
        TenantAccountEntity entity = tenantAccountService.getInfo(id);
        if ("1".equals(String.valueOf(entity.getIsadministrator()))) {
            return ActionResult.fail("无法删除管理员账户");
        }
        if (entity != null) {
            tenantAccountService.delete(entity);
        }
        return ActionResult.success("删除成功");
    }


}
