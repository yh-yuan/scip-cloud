package scip.base.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.ActionResult;
import scip.base.Pagination;
import scip.base.entity.DataInterfaceLogEntity;
import scip.base.model.datainterface.DataInterfaceLogVO;
import scip.base.service.DataInterfaceLogService;
import scip.base.vo.PaginationVO;
import scip.permission.UserApi;
import scip.permission.entity.UserEntity;
import scip.util.JsonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 数据接口调用日志控制器
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Api(value = "数据接口调用日志", tags = "DataInterfaceLog")
@RestController
@RequestMapping("/DataInterfaceLog")
public class DataInterfaceLogController {
    @Autowired
    private DataInterfaceLogService dataInterfaceLogService;
    @Autowired
    private UserApi userApi;

    /**
     * 获取数据接口调用日志列表
     *
     * @return
     */
    @ApiOperation("获取数据接口调用日志列表")
    @GetMapping("{id}")
    public ActionResult getList(@PathVariable("id") String id, Pagination pagination) {
        List<DataInterfaceLogEntity> list = dataInterfaceLogService.getList(id, pagination);
        List<DataInterfaceLogVO> voList = JsonUtil.getJsonToList(list, DataInterfaceLogVO.class);
        for (DataInterfaceLogVO vo : voList) {
            UserEntity entity = userApi.getInfoById(vo.getUserId());
            if (entity!=null){
                vo.setUserId(entity.getRealName() + "/" + entity.getAccount());
            }
        }
        PaginationVO vo = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
        return ActionResult.page(voList, vo);
    }
}
