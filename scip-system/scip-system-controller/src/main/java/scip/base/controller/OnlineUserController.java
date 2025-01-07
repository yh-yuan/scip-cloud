package scip.base.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import oracle.jdbc.proxy.annotation.Post;
import scip.base.ActionResult;
import scip.base.Page;
import scip.base.UserOnlineApi;
import scip.base.model.UserOnlineModel;
import scip.base.model.UserOnlineVO;
import scip.base.model.online.BatchOnlineModel;
import scip.base.service.UserOnlineService;
import scip.util.JsonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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
    public ActionResult list(Page page) {
        List<UserOnlineModel> data = userOnlineService.getList(page);
        List<UserOnlineVO> voList= data.stream().map(online->{
            UserOnlineVO vo = JsonUtil.getJsonToBean(online, UserOnlineVO.class);
            vo.setUserId(online.getToken());
            //vo.setUserName(vo.getUserName() + "/" + online.getDevice());
            return vo;
        }).collect(Collectors.toList());
        return ActionResult.success(voList);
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
