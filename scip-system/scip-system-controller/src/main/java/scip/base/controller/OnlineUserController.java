package scip.base.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import scip.base.ActionResult;
import scip.base.Pagination;
import scip.base.UserOnlineApi;
import scip.base.model.UserOnlineModel;
import scip.base.model.UserOnlineVO;
import scip.base.model.online.BatchOnlineModel;
import scip.base.service.UserOnlineService;
import scip.base.vo.PaginationVO;
import scip.util.JsonUtil;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 在线用户
 *
 * @author scip
 * @version V1.0.0
 * @copyright scip
 *
 */
@Api(tags = "在线用户", value = "Online")
@RestController
@RequestMapping("/OnlineUser")
public class OnlineUserController implements UserOnlineApi {

    @Autowired
    private UserOnlineService userOnlineService;

    /**
     * 列表
     *
     * @param page
     * @return
     */
    @ApiOperation("获取在线用户列表")
    @GetMapping
    public ActionResult list(Pagination page) {
        List<UserOnlineModel> data = userOnlineService.getList(page);
        //分页
        long startPage = 0;
        if (page.getCurrentPage() > 0) {
            startPage = (page.getCurrentPage() - 1) * page.getPageSize();
        }
        List<UserOnlineModel> collect = data.stream().skip(startPage).limit(page.getPageSize())
                .collect(Collectors.toList());
        PaginationVO paginationVO = JsonUtil.getJsonToBean(page, PaginationVO.class);
        paginationVO.setTotal(collect.size());
        List<UserOnlineVO> voList= collect.stream().map(online->{
            UserOnlineVO vo = JsonUtil.getJsonToBean(online, UserOnlineVO.class);
            vo.setUserId(online.getToken());
            int index = vo.getUserName().indexOf('/');
            String result;
            if(index != -1){
                result = vo.getUserName().substring(0, index);
            } else {
                result = vo.getUserName();  // 如果没有 "/"，则返回原字符串
            }
            vo.setUserName(result);
            //vo.setUserName(vo.getUserName() + "/" + online.getDevice());
            return vo;
        }).collect(Collectors.toList());
        return ActionResult.page(voList, paginationVO);
    }

    /**
     * 注销
     *
     * @param token 主键值
     * @return
     */
    @ApiOperation("强制下线")
    @GetMapping("/{token}")
    public ActionResult delete(@PathVariable("token") String token) {
        userOnlineService.delete(token);
        return ActionResult.success("操作成功");
    }

    /**
     * 批量下线用户
     *
     * @param model 主键值
     * @return ignore
     */
    @ApiOperation("批量下线用户")
    @PostMapping("/Delete")
    public ActionResult clear(@RequestBody BatchOnlineModel model) {
        userOnlineService.delete(model.getIds());
        return ActionResult.success("操作成功");
    }

}
