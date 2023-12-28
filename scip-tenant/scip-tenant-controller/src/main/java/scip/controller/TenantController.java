package scip.controller;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.TenantEntity;
import scip.TenantLinkEntity;
import scip.base.ActionResult;
import scip.base.vo.PageListVO;
import scip.base.vo.PaginationVO;
import scip.config.ConfigValueUtil;
import scip.database.util.DataSourceUtil;
import scip.model.*;
import scip.model.Socials.SocialsForm;
import scip.model.Socials.TenantSocialsVo;
import scip.model.TenantDeForm;
import scip.model.TenantInfoVO;
import scip.service.TenantLinkService;
import scip.service.TenantLogService;
import scip.service.TenantService;
import scip.service.TenantSocialsService;
import scip.util.CreateDataUtil;
import scip.util.GetDbStrategies;
import scip.util.JsonUtil;
import scip.util.RandomUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 *
 * @author scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Slf4j
@RestController
@Api(tags = "租户", value = "tenant")
@RequestMapping
public class TenantController {

    @Autowired
    private TenantService tenantService;
    @Autowired
    private TenantLogService tenantLogService;
    @Autowired
    private TenantLinkService tenantLinkService;
    @Autowired
    private DataSourceUtil dataSourceUtil;
    @Autowired
    private ConfigValueUtil configValueUtil;
    @Autowired
    TenantSocialsService socialsService;

    /**
     * 创建租户数据库
     *
     * @param dbName 多租户数据库
     * @return ignore
     */
    @ApiOperation("创建租户数据库")
    @PostMapping("/DbName/{dbName}")
    public ActionResult<TenantInfoVO> createTable(@PathVariable("dbName") String dbName) {
        if ("PostgreSQL".equals(dataSourceUtil.getDbType())) {
            dbName = dbName.toLowerCase();
        }
        boolean db = tenantService.createDb(dbName);
        if (db) {
            return ActionResult.success("数据库创建完成");
        }
        return ActionResult.fail("数据库创建失败");
    }

    /**
     * 获取租户
     *
     * @return ignore
     */
    @ApiOperation("获取租户")
    @GetMapping
    public ActionResult<PageListVO<TenantListVO>> list(TenantPage tenantPage) {
        List<TenantEntity> tenantList = tenantService.getList(tenantPage);
        List<TenantListVO> list = JsonUtil.getJsonToList(tenantList, TenantListVO.class);
        PageListVO<TenantListVO> vo = new PageListVO<>();
        PaginationVO pageModel = JsonUtil.getJsonToBean(tenantPage, PaginationVO.class);
        vo.setList(list);
        vo.setPagination(pageModel);
        return ActionResult.success(vo);
    }

    /**
     * 获取租户数据库
     *
     * @param encode 编码
     * @return ignore
     */
    @ApiOperation("获取租户数据库")
    @GetMapping("/DbName/{encode}")
    public ActionResult<TenantVO> dbContent(@PathVariable("encode") String encode) {
        TenantEntity entity = tenantService.getInfoByEnCode(encode);
        if (entity == null) {
            return ActionResult.fail("租户不存在");
        }
        Date nowData = new Date();
        Date expires = entity.getExpiresTime();
        if (nowData.getTime() > expires.getTime()) {
            return ActionResult.fail("租户已到期");
        }
        tenantLogService.logAsync(entity.getId(), entity.getEnCode());
        TenantVO vo = new TenantVO();
        vo.setDbName(entity.getDbName());
        // 得到数据源连接
        List<TenantLinkEntity> list = tenantLinkService.queryList(entity.getId());
        List<TenantLinkModel> jsonToList = JsonUtil.getJsonToList(list, TenantLinkModel.class);
        vo.setLinkList(jsonToList);
        return ActionResult.success(vo);
    }

    /**
     * 信息
     *
     * @param id 租户ID
     * @return ignore
     */
    @ApiOperation("信息")
    @GetMapping("/{id}")
    public ActionResult<TenantInfoVO> info(@PathVariable("id") String id) {
        TenantEntity entity = tenantService.getInfo(id);
        if(entity == null) return ActionResult.fail("租户不存在");
        TenantInfoVO vo = JsonUtil.getJsonToBean(entity, TenantInfoVO.class);
        // 获取租户数据源连接
        List<TenantLinkEntity> list = tenantLinkService.queryList(id);
        // get dbType method
        String dbType = getDbType(list);
        vo.setDbType(dbType);
        List<TenantLinkModel> jsonToList = JsonUtil.getJsonToList(list, TenantLinkModel.class);
        vo.setLinkList(jsonToList);
        return ActionResult.success(vo);
    }

    /**
     * 获取dbType
     *
     * @param list
     * @return
     */
    private String getDbType(List<TenantLinkEntity> list) {
        if (list.size() > 0) {
            return list.get(0).getDbType();
        }
        return null;
    }

    /**
     * 删除
     *
     * @param id 租户ID
     * @return ignore
     */
    @ApiOperation("删除")
    @DeleteMapping("/{id}")
    public ActionResult<String> delete(@PathVariable("id") String id, @RequestBody TenantDeForm deForm) {
        TenantEntity entity = tenantService.getInfo(id);
        if (entity != null) {
            // 删除租户数据源连接
            tenantLinkService.deleteByTenantId(id);
            if (MultiTenantType.COLUMN.equals(configValueUtil.getMultiTenantType())){
                tenantService.deleteColumnData(entity, deForm);
            } else {
                tenantService.delete(entity, deForm);
            }
        }
        return ActionResult.success("删除成功");
    }

    /**
     * 新增
     *
     * @param tenantCrForm 租户表单
     * @return ignore
     */
    @ApiOperation("新增")
    @PostMapping
    public ActionResult<String> create(@Validated @RequestBody TenantCrForm tenantCrForm) {
        if (tenantService.getInfoByEnCode(tenantCrForm.getEnCode()) != null) {
            return ActionResult.fail("租户已存在");
        }
        TenantEntity entity = JsonUtil.getJsonToBean(tenantCrForm, TenantEntity.class);
        entity.setId(RandomUtil.uuId());
        // 定义变量验证是否成功
        boolean flag = true;
        // 数据配置不为空，绑定数据连接即可
        if (tenantCrForm.getDataSchema() == 1) {
            long count = tenantCrForm.getLinkList().stream().filter(t -> "0".equals(String.valueOf(t.getConfigType()))).count();
            if (count < 1) {
                return ActionResult.fail("当前未配置主库，请检查数据连接配置");
            }
            for (TenantLinkModel model : tenantCrForm.getLinkList()) {
                // 验证是否能连接上
                boolean testConnection = GetDbStrategies.getDbStrategies(model.getDbType()).testConnection(model);
                if (!testConnection) {
                    return ActionResult.fail(model.getFullName() + "无法连接，请检查数据源配置");
                }
            }
        } else {
            // 如果需要创库
            String dbName = "scip_tenant_" + CreateDataUtil.getStringRandom(12);
            log.info("当前正在创建库：" + dbName);
            entity.setDbName(dbName);
            if (MultiTenantType.COLUMN.equals(configValueUtil.getMultiTenantType())){
                flag = tenantService.createColumnDb(dbName, tenantCrForm.getEnCode());
            } else {
                if ("PostgreSQL".equals(dataSourceUtil.getDbType())) {
                    dbName = dbName.toLowerCase();
                }
                flag = tenantService.createDb(dbName,tenantCrForm.getEnCode());
            }
        }
        if (flag) {
            tenantService.create(entity, tenantCrForm.getLinkList());
            return ActionResult.success("新建成功");
        }
        return ActionResult.fail("新建失败");
    }


    /**
     * 更新
     *
     * @param id 租户ID
     * @return ignore
     */
    @ApiOperation("更新")
    @PutMapping("/{id}")
    public ActionResult<String> update(@PathVariable("id") String id, @Validated @RequestBody TenantUpForm baseTenantUpForm) {
        TenantEntity entity = tenantService.getInfo(id);
        if (entity != null && entity.getDataSchema() != null && entity.getDataSchema() != baseTenantUpForm.getDataSchema()) {
            return ActionResult.fail("数据模式不能更改");
        }
        if (entity != null) {
            String dbName1 = entity.getDbName();
            entity = JsonUtil.getJsonToBean(baseTenantUpForm, TenantEntity.class);
            entity.setDbName(dbName1);
            // 判断是否使用系统默认的多租户
            if (baseTenantUpForm.getDataSchema() == 1) {
                long count = baseTenantUpForm.getLinkList().stream().filter(t -> "0".equals(String.valueOf(t.getConfigType()))).count();
                if (count < 1) {
                    return ActionResult.fail("当前未配置主库，请检查数据连接配置");
                }
                // 判断是否需要创建数据源连接
                List<TenantLinkModel> linkList = baseTenantUpForm.getLinkList();
                if (linkList != null && linkList.size() > 0) {
                    for (TenantLinkModel model : linkList) {
                        // 验证是否能连接上
                        boolean testConnection = GetDbStrategies.getDbStrategies(model.getDbType()).testConnection(model);
                        if (!testConnection) {
                            return ActionResult.fail(model.getFullName() + "无法连接，请检查数据源配置");
                        }
                    }
                }
            } else {
                // 判断是否有创建过租户库
                if (StringUtils.isEmpty(entity.getDbName())) {
                    String dbName = "scip_tenant_" + CreateDataUtil.getStringRandom(12);
                    if ("PostgreSQL".equals(dataSourceUtil.getDbType())) {
                        dbName = dbName.toLowerCase();
                    }
                    entity.setDbName(dbName);
                    if (MultiTenantType.COLUMN.equals(configValueUtil.getMultiTenantType())) {
                        tenantService.createColumnDb(dbName, baseTenantUpForm.getEnCode());
                    } else {
                        tenantService.createDb(dbName);
                    }
                }
            }
            tenantService.update(id, entity, baseTenantUpForm.getLinkList());
            return ActionResult.success("更新成功");
        } else {
            return ActionResult.fail("更新失败，数据不存在");
        }
    }


    //以下第三方登录相关接口

    /**
     *用户添加租户第三方绑定
     * @param
     * @return ignore
     */
    @ApiOperation("用户添加租户第三方绑定")
    @PostMapping("/DbName/socials")
    public ActionResult<String> socials(@RequestBody SocialsForm socialsForm) {
        TenantSocialsEntity entity=new TenantSocialsEntity();
        BeanUtils.copyProperties(socialsForm,entity);
        entity.setCreatorTime(new Date());
        boolean save = socialsService.save(entity);
        if(save){return ActionResult.success("绑定成功！");}
        return ActionResult.fail("绑定失败！");
    }
    /**
     *解除用户租户第三方绑定
     * @param
     * @return ignore
     */
    @ApiOperation("解除用户租户第三方绑定")
    @DeleteMapping ("/DbName/socials")
    public ActionResult<String> socialsDelete(String userId,String tenantId,String socialsType) {
        List<TenantSocialsEntity> list = socialsService.getByUserIdAndTenantIdAndType(userId, tenantId, socialsType);
        if(CollectionUtils.isNotEmpty(list)){
            list.stream().forEach(item->{
                socialsService.removeById(item.getId());
            });
        }
        return ActionResult.success("解绑成功！");
    }

    /**
     *第三方账号查询绑定租户账号
     * @param
     * @return ignore
     */
    @ApiOperation("第三方账号查询绑定租户账号")
    @GetMapping ("/DbName/socials/list")
    public ActionResult<List<TenantSocialsVo>> socialsGetList(String socialsId) {
        List<TenantSocialsEntity> list = socialsService.getBySocialsId(socialsId);
        List<TenantSocialsVo> jsonToList = JsonUtil.getJsonToList(list, TenantSocialsVo.class);
        jsonToList.stream().forEach(item->{
            TenantEntity info = tenantService.getInfoByEnCode(item.getTenantId());
            //租户信息不存在删除绑定信息
            if(info==null){
                socialsService.removeById(item.getId());
                return;
            }
            //租户存在绑定租户名称
            item.setTenantName(info.getFullName());
        });
        return ActionResult.success(jsonToList);
    }

}
