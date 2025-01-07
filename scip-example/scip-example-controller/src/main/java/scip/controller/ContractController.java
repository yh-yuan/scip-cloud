package scip.controller;


import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.ActionResult;
import scip.base.Pagination;
import scip.base.vo.PaginationVO;
import scip.entity.ContractEntity;
import scip.model.ContractForm;
import scip.model.ContractInfoVO;
import scip.model.ContractListVO;
import scip.service.ContractService;
import scip.util.JsonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 *
 * Contract
 * 版本： V3.0.0
 * 版权： 上海建科(https://www.scipsoft.com)
 * 作者： scip
 * 日期： 2020-12-31
 */
@RestController
@Api(value = "Contract", tags = "Contract")
@RequestMapping("/Contract")
public class ContractController {

    @Autowired
    private ContractService contractService;

    @ApiOperation("获取列表")
    @GetMapping("/List")
    public ActionResult list(Pagination pagination) {
        List<ContractEntity> entity = contractService.getlist(pagination);
        List<ContractListVO> listVo = JsonUtil.getJsonToList(JsonUtil.getObjectToStringDateFormat(entity, "yyyy-MM-dd HH:mm:ss"),ContractListVO.class );
        PaginationVO vo = JsonUtil.getJsonToBean(pagination,PaginationVO.class);
        return ActionResult.page(listVo,vo);
    }

    @ApiOperation("获取详情")
    @GetMapping("/{id}")
    public ActionResult info(@PathVariable("id") String id) {
        ContractEntity entity = contractService.getInfo(id);
        ContractInfoVO vo = JsonUtil.getJsonToBean(entity, ContractInfoVO.class);
        return ActionResult.success(vo);
    }

    @ApiOperation("新建")
    @PostMapping
    public ActionResult create(@RequestBody @Valid ContractForm contractForm) {
        ContractEntity entity = JsonUtil.getJsonToBean(contractForm, ContractEntity.class);
        contractService.create(entity);
        return ActionResult.success("保存成功");
    }

    @ApiOperation("修改")
    @PostMapping("/Update/{id}")
    public ActionResult update(@PathVariable("id") String id,@RequestBody @Valid ContractForm contractForm) {
        ContractEntity entity = JsonUtil.getJsonToBean(contractForm, ContractEntity.class);
        contractService.update(id,entity);
        return ActionResult.success("修改成功");
    }

    @ApiOperation("删除")
    @GetMapping("/Delete/{id}")
    public ActionResult delete(@PathVariable("id") String id) {
        ContractEntity entity = contractService.getInfo(id);
        contractService.delete(entity);
        return ActionResult.success("删除成功");
    }

}
