package scip.base.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import scip.base.ActionResult;
import scip.base.SystemApi;
import scip.base.entity.SystemEntity;
import scip.base.model.base.SystemCrModel;
import scip.base.model.base.SystemListVO;
import scip.base.model.base.SystemVO;
import scip.base.model.systemconfig.PaginationSystem;
import scip.base.service.SystemService;
import scip.base.vo.PageListVO;
import scip.base.vo.PaginationVO;
import scip.constant.MsgCode;
import scip.util.JsonUtil;

import java.util.List;

/**
 * 系统控制器
 *
 * @author ：scip
 * @version V1.0.0
 * @copyright 上海建科
 *
 */
@Api(tags = "系统", value = "system")
@RestController
@RequestMapping("/System")
public class SystemController implements SystemApi {

    @Autowired
    private SystemService systemService;

    /**
     * 获取系统列表(分页)
     *
     * @param pagination 关键字
     * @return ignore
     */
    @ApiOperation("获取系统列表(分页)")
    @GetMapping
    public ActionResult<PageListVO<SystemListVO>> list(PaginationSystem pagination) {
        List<SystemEntity> list = systemService.getListByPage(pagination, false);
        List<SystemListVO> jsonToList = JsonUtil.getJsonToList(list, SystemListVO.class);
        PaginationVO paginationVO = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
        return ActionResult.page(jsonToList, paginationVO);
    }

    /**
     * 获取系统详情
     *
     * @param id
     * @return ignore
     */
    @ApiOperation("获取系统详情")
    @GetMapping("/{id}")
    public ActionResult<SystemVO> info(@PathVariable("id") String id) {
        SystemEntity entity = systemService.getInfo(id);
        if (entity == null) {
            return ActionResult.fail(MsgCode.FA001.get());
        }
        SystemVO jsonToBean = JsonUtil.getJsonToBean(entity, SystemVO.class);
        return ActionResult.success(jsonToBean);
    }

    /**
     * 新建系统
     *
     * @param systemCrModel 新建模型
     * @return ignore
     */
    @ApiOperation("新建系统")
    @PostMapping
    public ActionResult create(@RequestBody SystemCrModel systemCrModel) {
        SystemEntity entity = JsonUtil.getJsonToBean(systemCrModel, SystemEntity.class);
        if (systemService.isExistFullName(entity.getId(), entity.getFullName())) {
            return ActionResult.fail(MsgCode.EXIST001.get());
        }
        if (systemService.isExistEnCode(entity.getId(), entity.getEnCode())) {
            return ActionResult.fail(MsgCode.EXIST002.get());
        }
        systemService.create(entity);
        return ActionResult.success(MsgCode.SU001.get());
    }

    /**
     * 修改系统
     *
     * @param id 主键
     * @param systemCrModel 修改模型
     * @return ignore
     */
    @ApiOperation("修改系统")
    @PostMapping("/Update/{id}")
    public ActionResult update(@PathVariable("id") String id, @RequestBody SystemCrModel systemCrModel) {
        SystemEntity systemEntity = systemService.getInfo(id);
        if (systemEntity == null) {
            return ActionResult.fail(MsgCode.FA002.get());
        }
        SystemEntity entity = JsonUtil.getJsonToBean(systemCrModel, SystemEntity.class);
        entity.setIsMain(systemEntity.getIsMain() != null ? systemEntity.getIsMain() : 0);
        if (systemService.isExistFullName(id, entity.getFullName())) {
            return ActionResult.fail(MsgCode.EXIST001.get());
        }
        if (systemService.isExistEnCode(id, entity.getEnCode())) {
            return ActionResult.fail(MsgCode.EXIST002.get());
        }
        systemService.update(id, entity);
        return ActionResult.success(MsgCode.SU004.get());
    }

    /**
     * 删除系统
     *
     * @param id
     * @return ignore
     */
    @ApiOperation("删除系统")
    @GetMapping("/Delete/{id}")
    public ActionResult delete(@PathVariable("id") String id) {
        SystemEntity entity = systemService.getInfo(id);
        if (entity == null) {
            return ActionResult.fail(MsgCode.FA003.get());
        }
        if (entity.getIsMain() == 1) {
            return ActionResult.fail("主系统不允许删除");
        }
        systemService.delete(id);
        return ActionResult.success(MsgCode.SU003.get());
    }

    @Override
    @GetMapping("/getMainSystem")
    public SystemEntity getMainSystem() {
        return systemService.getMainSystem();
    }

    @Override
    @GetMapping("/getList")
    public List<SystemEntity> getList(@RequestParam(value = "keyword", required = false) String keyword, @RequestParam(value = "filterEnableMark", required = false) Boolean filterEnableMark) {
        return systemService.getList(keyword, filterEnableMark);
    }

    @Override
    @PostMapping("/getListByIds")
    public List<SystemEntity> getListByIds(@RequestBody List<String> collect) {
        return systemService.getListByIds(collect);
    }

    @Override
    @GetMapping("/getInfoById")
    public SystemEntity getInfoById(@RequestParam("systemId") String systemId) {
        return systemService.getInfo(systemId);
    }

    @Override
    @GetMapping("/getInfoByInterfaceId")
    public SystemEntity getInfoByInterfaceId(@RequestParam("interfaceoauthId") String interfaceoauthId) {
        return systemService.getInfoByInterfaceId(interfaceoauthId);
    }

    @Override
    @PostMapping("/getMainSys")
    public List<SystemEntity> getMainSys(@RequestBody List<String> systemIds) {
        return systemService.getMainSys(systemIds);
    }


}
