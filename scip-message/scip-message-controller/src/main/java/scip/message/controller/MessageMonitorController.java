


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
import scip.constant.MsgCode;
import scip.exception.DataException;
import scip.message.entity.MessageDataTypeEntity;
import scip.message.entity.MessageMonitorEntity;
import scip.message.model.messagemonitor.*;
import scip.message.service.MessageDataTypeService;
import scip.message.service.MessageMonitorService;
import scip.permission.entity.UserEntity;
import org.checkerframework.checker.units.qual.A;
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
 * 消息监控
 *
 * @版本： V3.2.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2022-08-22
 */
@Slf4j
@RestController
@Api(tags = "消息监控", value = "MessageMonitor")
@RequestMapping("/MessageMonitor")
public class MessageMonitorController {


    @Autowired
    private UserProvider userProvider;


    @Autowired
    private MessageMonitorService messageMonitorService;
    @Autowired
    private MessageDataTypeService messageDataTypeService;


    /**
     * 列表
     *
     * @param messageMonitorPagination
     * @return
     */
    @ApiOperation("列表")
    @GetMapping
    public ActionResult list(MessageMonitorPagination messageMonitorPagination) throws IOException {
        List<MessageMonitorEntity> list = messageMonitorService.getList(messageMonitorPagination);
        //处理id字段转名称，若无需转或者为空可删除

        List<MessageMonitorListVO> listVO = JsonUtil.getJsonToList(list, MessageMonitorListVO.class);
        for (MessageMonitorListVO messageMonitorVO : listVO) {

            //消息类型
            if(StringUtil.isNotBlank(messageMonitorVO.getMessageType())){
                MessageDataTypeEntity dataTypeEntity = messageDataTypeService.getInfo("1",messageMonitorVO.getMessageType());
                if(dataTypeEntity != null){
                    messageMonitorVO.setMessageType(dataTypeEntity.getFullName());
                }
            }
            //消息来源
            if(StringUtil.isNotBlank(messageMonitorVO.getMessageSource())) {
                MessageDataTypeEntity dataTypeEntity1 = messageDataTypeService.getInfo("4", messageMonitorVO.getMessageSource());
                if (dataTypeEntity1 != null) {
                    messageMonitorVO.setMessageSource(dataTypeEntity1.getFullName());
                }
            }
            //子表数据转换
        }

        PageListVO vo = new PageListVO();
        vo.setList(listVO);
        PaginationVO page = JsonUtil.getJsonToBean(messageMonitorPagination, PaginationVO.class);
        vo.setPagination(page);
        return ActionResult.success(vo);

    }

    /**
     * 创建
     *
     * @param messageMonitorForm
     * @return
     */
    @PostMapping
    @Transactional
    public ActionResult create(@RequestBody @Valid MessageMonitorForm messageMonitorForm) throws DataException {
        String mainId = RandomUtil.uuId();
        UserInfo userInfo = userProvider.get();
        MessageMonitorEntity entity = JsonUtil.getJsonToBean(messageMonitorForm, MessageMonitorEntity.class);
        entity.setCreatorTime(DateUtil.getNowDate());
        entity.setCreatorUserId(userInfo.getUserId());
        entity.setId(mainId);
        messageMonitorService.save(entity);

        return ActionResult.success("创建成功");
    }


    /**
     * 批量删除
     *
     * @return
     */
    @DeleteMapping("/batchRemove")
    @Transactional
    public ActionResult batchRemove(@RequestBody MsgDelForm msgDelForm) {
        boolean flag = messageMonitorService.delete(msgDelForm.getIds());
        if (flag == false) {
            return ActionResult.fail("删除失败");
        }
        return ActionResult.success("删除成功");
    }


    /**
     * 一键清空消息监控记录
     *
     * @return
     */
    @ApiOperation("一键清空消息监控记录")
    @DeleteMapping("/empty")
    public ActionResult deleteHandelLog() {
        messageMonitorService.emptyMonitor();
        return ActionResult.success(MsgCode.SU005.get());
    }

    /**
     * 信息
     *
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    public ActionResult<MessageMonitorInfoVO> info(@PathVariable("id") String id) {
        MessageMonitorEntity entity = messageMonitorService.getInfo(id);
        MessageMonitorInfoVO vo = JsonUtil.getJsonToBean(entity, MessageMonitorInfoVO.class);

        return ActionResult.success(vo);
    }

    /**
     * 表单信息(详情页)
     *
     * @param id
     * @return
     */
    @ApiOperation("查看详情")
    @GetMapping("/detail/{id}")
    public ActionResult<MessageMonitorInfoVO> detailInfo(@PathVariable("id") String id) {
        MessageMonitorEntity entity = messageMonitorService.getInfo(id);
        MessageMonitorInfoVO vo = JsonUtil.getJsonToBean(entity, MessageMonitorInfoVO.class);
        if(StringUtil.isNotBlank(vo.getMessageType())){
            MessageDataTypeEntity dataTypeEntity = messageDataTypeService.getInfo("1",vo.getMessageType());
            if(dataTypeEntity != null){
                vo.setMessageType(dataTypeEntity.getFullName());
            }
            MessageDataTypeEntity dataTypeEntity1 = messageDataTypeService.getInfo("4",vo.getMessageSource());
            if(dataTypeEntity1 != null){
                vo.setMessageSource(dataTypeEntity1.getFullName());
            }
        }
        if(!"webhook".equals(vo.getMessageType())) {
            vo.setReceiveUser(messageMonitorService.userSelectValues(vo.getReceiveUser()));
        }
        return ActionResult.success(vo);
    }


    /**
     * 删除
     *
     * @param id
     * @return
     */
    @DeleteMapping("/{id}")
    @Transactional
    public ActionResult delete(@PathVariable("id") String id) {
        MessageMonitorEntity entity = messageMonitorService.getInfo(id);
        if (entity != null) {
            messageMonitorService.delete(entity);

        }
        return ActionResult.success("删除成功");
    }


}
