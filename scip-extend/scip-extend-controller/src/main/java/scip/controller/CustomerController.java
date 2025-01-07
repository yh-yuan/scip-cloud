package scip.controller;

import io.seata.spring.annotation.GlobalTransactional;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.ActionResult;
import scip.base.Pagination;
import scip.base.vo.PageListVO;
import scip.model.entity.CustomerEntity;
import scip.model.customer.CustomerCrForm;
import scip.model.customer.CustomerInfoVO;
import scip.model.customer.CustomerListVO;
import scip.model.customer.CustomerUpForm;
import scip.service.CustomerService;
import scip.util.JsonUtil;
import scip.util.RandomUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 客户信息
 *
 * @版本： V1.0.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2021-07-10 14:09:05
 */
@Slf4j
@RestController
@Api(tags = "客户信息", value = "Customer")
@RequestMapping("/saleOrder/Customer")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    /**
     * 列表
     *
     * @param pagination
     * @return
     */
    @GetMapping
    @ApiOperation("列表")
    public ActionResult list(Pagination pagination) {
        pagination.setPageSize(50);
        pagination.setCurrentPage(1);
        List<CustomerEntity> list = customerService.getList(pagination);
        List<CustomerListVO> listVO = JsonUtil.getJsonToList(list, CustomerListVO.class);
        PageListVO vo = new PageListVO();
        vo.setList(listVO);
        return ActionResult.success(vo);
    }

    /**
     * 创建
     *
     * @param customerCrForm
     * @return
     */
    @PostMapping
    @ApiOperation("创建")
    public ActionResult create(@RequestBody @Valid CustomerCrForm customerCrForm) {
        CustomerEntity entity = JsonUtil.getJsonToBean(customerCrForm, CustomerEntity.class);
        customerService.create(entity);
        return ActionResult.success("新建成功");
    }

    /**
     * 信息
     *
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    @ApiOperation("信息")
    public ActionResult<CustomerInfoVO> info(@PathVariable("id") String id) {
        CustomerEntity entity = customerService.getInfo(id);
        CustomerInfoVO vo = JsonUtil.getJsonToBean(entity, CustomerInfoVO.class);
        return ActionResult.success(vo);
    }

    /**
     * 更新
     *
     * @param id
     * @return
     */
    @PostMapping("/Update/{id}")
    @ApiOperation("更新")
    public ActionResult update(@PathVariable("id") String id, @RequestBody @Valid CustomerUpForm customerUpForm) {
        CustomerEntity entity = JsonUtil.getJsonToBean(customerUpForm, CustomerEntity.class);
        boolean ok = customerService.update(id, entity);
        if (ok) {
            return ActionResult.success("更新成功");
        }
        return ActionResult.fail("更新失败，数据不存在");
    }

    /**
     * 删除
     *
     * @param id
     * @return
     */
    @GetMapping("/Delete/{id}")
    @ApiOperation("删除")
    public ActionResult delete(@PathVariable("id") String id) {
        CustomerEntity entity = customerService.getInfo(id);
        if (entity != null) {
            customerService.delete(entity);
        }
        return ActionResult.success("删除成功");
    }


    /**
     * 创建
     *
     * @return
     */
    @GlobalTransactional
    @ApiOperation("创建客户：SEATA调用示例成功接口")
    @PostMapping("/createSuccess")
    public ActionResult createSuccess() {
        CustomerCrForm customerCrForm1 = new CustomerCrForm();
        customerCrForm1.setCustomerName(RandomUtil.uuId());
        customerCrForm1.setCode(RandomUtil.uuId());
        customerCrForm1.setName(RandomUtil.uuId());
        customerCrForm1.setAddress(RandomUtil.uuId());
        return create(customerCrForm1);
    }


    /**
     * 创建
     *
     * @return
     */
    @GlobalTransactional
    @ApiOperation("创建客户：SEATA调用示例失败接口")
    @PostMapping("/createFail")
    public ActionResult createFail() {
        CustomerCrForm customerCrForm1 = new CustomerCrForm();
        customerCrForm1.setCustomerName(RandomUtil.uuId());
        customerCrForm1.setCode(RandomUtil.uuId());
        customerCrForm1.setName(RandomUtil.uuId());
        customerCrForm1.setAddress(RandomUtil.uuId());
        ActionResult r = create(customerCrForm1);
        Assert.isNull(r, "主动报错");
        return r;
    }


}
