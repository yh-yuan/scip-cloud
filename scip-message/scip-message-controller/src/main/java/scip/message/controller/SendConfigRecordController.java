


package scip.message.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.ActionResult;
import scip.base.vo.PageListVO;
import scip.base.vo.PaginationVO;
import scip.base.UserInfo;
import scip.base.vo.DownloadVO;
import scip.config.ConfigValueUtil;
import scip.exception.DataException;
import scip.message.entity.SendConfigRecordEntity;
import scip.message.model.sendconfigrecord.*;
import scip.message.service.SendConfigRecordService;
import scip.permission.entity.UserEntity;
import org.springframework.transaction.annotation.Transactional;
import scip.base.entity.ProvinceEntity;

import scip.util.*;

import scip.base.vo.ListVO;
import scip.util.context.SpringContext;
import cn.hutool.core.util.ObjectUtil;
import lombok.extern.slf4j.Slf4j;
import lombok.Cleanup;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.stream.Collectors;
import java.util.*;


/**
 * 发送配置使用记录
 *
 * @版本： V3.2.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2022-09-21
 */
@Slf4j
@RestController
@Api(tags = "发送配置使用记录", value = "SendConfigRecord")
@RequestMapping("/SendConfigRecord")
public class SendConfigRecordController {


    @Autowired
    private UserProvider userProvider;


    @Autowired
    private SendConfigRecordService sendConfigRecordService;


    /**
     * 列表
     *
     * @param sendConfigRecordPagination
     * @return
     */
    @PostMapping("/getList")
    public ActionResult list(@RequestBody SendConfigRecordPagination sendConfigRecordPagination) throws IOException {
        List<SendConfigRecordEntity> list = sendConfigRecordService.getList(sendConfigRecordPagination);
        //处理id字段转名称，若无需转或者为空可删除

        List<SendConfigRecordListVO> listVO = JsonUtil.getJsonToList(list, SendConfigRecordListVO.class);
        for (SendConfigRecordListVO sendConfigRecordVO : listVO) {

        }

        PageListVO vo = new PageListVO();
        vo.setList(listVO);
        PaginationVO page = JsonUtil.getJsonToBean(sendConfigRecordPagination, PaginationVO.class);
        vo.setPagination(page);
        return ActionResult.success(vo);

    }

    /**
     * 创建
     *
     * @param sendConfigRecordForm
     * @return
     */
    @PostMapping
    @Transactional
    public ActionResult create(@RequestBody @Valid SendConfigRecordForm sendConfigRecordForm) throws DataException {
        boolean b = sendConfigRecordService.checkForm(sendConfigRecordForm, 0);
        if (b) {
            return ActionResult.fail("单行输入不能重复");
        }
        String mainId = RandomUtil.uuId();
        UserInfo userInfo = userProvider.get();
        SendConfigRecordEntity entity = JsonUtil.getJsonToBean(sendConfigRecordForm, SendConfigRecordEntity.class);
        entity.setId(mainId);
        sendConfigRecordService.save(entity);


        return ActionResult.success("创建成功");
    }


    /**
     * 信息
     *
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    public ActionResult<SendConfigRecordInfoVO> info(@PathVariable("id") String id) {
        SendConfigRecordEntity entity = sendConfigRecordService.getInfo(id);
        SendConfigRecordInfoVO vo = JsonUtil.getJsonToBean(entity, SendConfigRecordInfoVO.class);

        //子表
        //副表
        return ActionResult.success(vo);
    }

    /**
     * 表单信息(详情页)
     *
     * @param id
     * @return
     */
    @GetMapping("/detail/{id}")
    public ActionResult<SendConfigRecordInfoVO> detailInfo(@PathVariable("id") String id) {
        SendConfigRecordEntity entity = sendConfigRecordService.getInfo(id);
        SendConfigRecordInfoVO vo = JsonUtil.getJsonToBean(entity, SendConfigRecordInfoVO.class);


        return ActionResult.success(vo);
    }


    /**
     * 更新
     *
     * @param id
     * @param sendConfigRecordForm
     * @return
     */
    @PostMapping("/Update/{id}")
    @Transactional
    public ActionResult update(@PathVariable("id") String id, @RequestBody @Valid SendConfigRecordForm sendConfigRecordForm) throws DataException {

        boolean b = sendConfigRecordService.checkForm(sendConfigRecordForm, 1);
        if (b) {
            return ActionResult.fail("单行输入不能重复");
        }
        UserInfo userInfo = userProvider.get();
        SendConfigRecordEntity entity = sendConfigRecordService.getInfo(id);
        if (entity != null) {
            SendConfigRecordEntity subentity = JsonUtil.getJsonToBean(sendConfigRecordForm, SendConfigRecordEntity.class);
            boolean b1 = sendConfigRecordService.updateById(subentity);
            if (!b1) {
                return ActionResult.fail("当前表单原数据已被调整，请重新进入该页面编辑并提交数据");
            }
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
    @GetMapping("/Delete/{id}")
    @Transactional
    public ActionResult delete(@PathVariable("id") String id) {
        SendConfigRecordEntity entity = sendConfigRecordService.getInfo(id);
        if (entity != null) {
            sendConfigRecordService.delete(entity);

        }
        return ActionResult.success("删除成功");
    }


}
