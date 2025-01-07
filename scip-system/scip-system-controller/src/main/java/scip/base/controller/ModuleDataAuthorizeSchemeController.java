package scip.base.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.ModuleDataAuthorizeSchemeApi;
import scip.base.entity.ModuleDataAuthorizeEntity;
import scip.constant.MsgCode;
import scip.exception.DataException;
import scip.util.JsonUtil;
import scip.base.ActionResult;
import scip.base.vo.ListVO;
import scip.base.model.moduledataauthorizescheme.DataAuthorizeSchemeCrForm;
import scip.base.model.moduledataauthorizescheme.DataAuthorizeSchemeInfoVO;
import scip.base.model.moduledataauthorizescheme.DataAuthorizeSchemeListVO;
import scip.base.model.moduledataauthorizescheme.DataAuthorizeSchemeUpForm;
import scip.base.entity.ModuleDataAuthorizeSchemeEntity;
import scip.base.service.ModuleDataAuthorizeSchemeService;
import scip.util.JsonUtilEx;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 数据权限方案
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Api(tags = "数据权限方案", value = "ModuleDataAuthorizeScheme")
@RestController
@RequestMapping("/ModuleDataAuthorizeScheme")
public class ModuleDataAuthorizeSchemeController implements ModuleDataAuthorizeSchemeApi {

    @Autowired
    private ModuleDataAuthorizeSchemeService schemeService;

    /**
     * 列表
     *
     * @param moduleId 功能主键
     * @return ignore
     */
    @ApiOperation("方案列表")
    @GetMapping("/{moduleId}/List")
    public ActionResult<ListVO<DataAuthorizeSchemeListVO>> list(@PathVariable("moduleId") String moduleId) {
        List<ModuleDataAuthorizeSchemeEntity> data = schemeService.getList(moduleId);
        List<DataAuthorizeSchemeListVO> list = JsonUtil.getJsonToList(data, DataAuthorizeSchemeListVO.class);
        ListVO<DataAuthorizeSchemeListVO> vo = new ListVO<>();
        vo.setList(list);
        return ActionResult.success(vo);
    }

    /**
     * 信息
     *
     * @param id 主键值
     * @return ignore
     * @throws DataException ignore
     */
    @ApiOperation("获取方案信息")
    @GetMapping("/{id}")
    public ActionResult<DataAuthorizeSchemeInfoVO> info(@PathVariable("id") String id) throws DataException {
        ModuleDataAuthorizeSchemeEntity entity = schemeService.getInfo(id);
        DataAuthorizeSchemeInfoVO vo = JsonUtilEx.getJsonToBeanEx(entity, DataAuthorizeSchemeInfoVO.class);
        return ActionResult.success(vo);
    }

    /**
     * 新建
     *
     * @param dataAuthorizeSchemeCrForm 实体对象
     * @return ignore
     */
    @ApiOperation("新建方案")
    @PostMapping
    public ActionResult create(@RequestBody @Valid DataAuthorizeSchemeCrForm dataAuthorizeSchemeCrForm) {
        ModuleDataAuthorizeSchemeEntity entity = JsonUtil.getJsonToBean(dataAuthorizeSchemeCrForm, ModuleDataAuthorizeSchemeEntity.class);
        // 判断fullName是否重复
        if (schemeService.isExistByFullName(entity.getId(), entity.getFullName(), entity.getModuleId())) {
            return ActionResult.fail("已存在相同名称");
        }
        // 判断encode是否重复
        if (schemeService.isExistByEnCode(entity.getId(), entity.getEnCode(), entity.getModuleId())) {
            return ActionResult.fail("已存在相同编码");
        }
        schemeService.create(entity);
        return ActionResult.success(MsgCode.SU001.get());
    }

    /**
     * 更新
     *
     * @param id                        主键值
     * @param dataAuthorizeSchemeUpForm 实体对象
     * @return ignore
     */
    @ApiOperation("更新方案")
    @PostMapping("/Update/{id}")
    public ActionResult update(@PathVariable("id") String id, @RequestBody @Valid DataAuthorizeSchemeUpForm dataAuthorizeSchemeUpForm) {
        ModuleDataAuthorizeSchemeEntity entity = JsonUtil.getJsonToBean(dataAuthorizeSchemeUpForm, ModuleDataAuthorizeSchemeEntity.class);
        // 判断encode是否重复
        if ("scip_alldata".equals(entity.getEnCode())) {
            return ActionResult.fail("修改失败，该方案不允许编辑");
        }
        // 判断fullName是否重复
        if (schemeService.isExistByFullName(id, entity.getFullName(), entity.getModuleId())) {
            return ActionResult.fail("已存在相同名称");
        }
        // 判断encode是否重复
        if (schemeService.isExistByEnCode(id, entity.getEnCode(), entity.getModuleId())) {
            return ActionResult.fail("已存在相同编码");
        }
        boolean flag = schemeService.update(id, entity);
        if (!flag) {
            return ActionResult.success(MsgCode.FA002.get());
        }
        return ActionResult.success(MsgCode.SU004.get());
    }

    /**
     * 删除
     *
     * @param id 主键值
     * @return ignore
     */
    @ApiOperation("删除方案")
    @GetMapping("/Delete/{id}")
    public ActionResult delete(@PathVariable("id") String id) {
        ModuleDataAuthorizeSchemeEntity entity = schemeService.getInfo(id);
        if (entity != null) {
            schemeService.delete(entity);
            return ActionResult.success(MsgCode.SU003.get());
        }
        return ActionResult.fail(MsgCode.FA003.get());
    }

    @Override
    @GetMapping("/getList")
    public List<ModuleDataAuthorizeSchemeEntity> getList() {
        return schemeService.getList();
    }
}
