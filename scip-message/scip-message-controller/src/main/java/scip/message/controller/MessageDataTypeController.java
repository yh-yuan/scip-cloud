


package scip.message.controller;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import scip.base.ActionResult;
import scip.base.vo.PageListVO;
import scip.base.vo.PaginationVO;
import scip.base.UserInfo;
import scip.base.vo.DownloadVO;
import scip.config.ConfigValueUtil;
import scip.exception.DataException;
import scip.intercept.IgnoreTenant;
import scip.message.entity.MessageDataTypeEntity;
import scip.message.service.MessageDataTypeService;
import scip.permission.entity.UserEntity;
import org.checkerframework.checker.units.qual.A;
import org.springframework.transaction.annotation.Transactional;
import scip.base.entity.ProvinceEntity;
import scip.message.model.messagedatatype.*;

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
 * 消息中心类型数据
 *
 * @版本： V3.2.0
 * @版权： scip
 * @作者： scip开发平台组
 * @日期： 2022-08-18
 */
@Slf4j
@RestController
@Api(tags = "消息中心类型数据", value = "MessageDataType")
@RequestMapping("/MessageDataType")
public class MessageDataTypeController {


    @Autowired
    private UserProvider userProvider;


    @Autowired
    private MessageDataTypeService messageDataTypeService;


    /**
     * 列表
     *
     * @param messageDataTypePagination
     * @return
     */
    @PostMapping("/getList")
    public ActionResult list(@RequestBody MessageDataTypePagination messageDataTypePagination) throws IOException {
        List<MessageDataTypeEntity> list = messageDataTypeService.getList(messageDataTypePagination);
        //处理id字段转名称，若无需转或者为空可删除

        List<MessageDataTypeListVO> listVO = JsonUtil.getJsonToList(list, MessageDataTypeListVO.class);
        for (MessageDataTypeListVO messageDataTypeVO : listVO) {

            //子表数据转换
        }

        PageListVO vo = new PageListVO();
        vo.setList(listVO);
        PaginationVO page = JsonUtil.getJsonToBean(messageDataTypePagination, PaginationVO.class);
        vo.setPagination(page);
        return ActionResult.success(vo);

    }

    @ApiOperation("获取数据")
    @GetMapping("/getTypeList/{type}")
//    @IgnoreTenant
    public ActionResult getList(@PathVariable("type") List<String> type){
        List<MessageDataTypeEntity> list = messageDataTypeService.getListByType(type);
        if(list != null && list.size()>0) {
            return ActionResult.success(list);
        }else {
            return ActionResult.fail("该类型数据为空");
        }
    }

    /**
     * 创建
     *
     * @param messageDataTypeForm
     * @return
     */
    @ApiOperation("创建")
    @PostMapping
    @Transactional
    public ActionResult create(@RequestBody @Valid MessageDataTypeForm messageDataTypeForm) throws DataException {
        boolean b = messageDataTypeService.checkForm(messageDataTypeForm, 0);
        if (b) {
            return ActionResult.fail("单行输入不能重复");
        }
        String mainId = RandomUtil.uuId();
        UserInfo userInfo = userProvider.get();
        messageDataTypeForm.setCreatorTime(DateUtil.getNow());
        messageDataTypeForm.setCreatorUserId(userInfo.getUserId());
        MessageDataTypeEntity entity = JsonUtil.getJsonToBean(messageDataTypeForm, MessageDataTypeEntity.class);
        entity.setId(mainId);
        messageDataTypeService.save(entity);


        return ActionResult.success("创建成功");
    }


    /**
     * 信息
     *
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    public ActionResult<MessageDataTypeInfoVO> info(@PathVariable("id") String id) {
        MessageDataTypeEntity entity = messageDataTypeService.getInfo(id);
        MessageDataTypeInfoVO vo = JsonUtil.getJsonToBean(entity, MessageDataTypeInfoVO.class);
        if (vo.getCreatortime() != null) {
            vo.setCreatortime(vo.getCreatortime());
        }
        if (vo.getLastmodifytime() != null) {
            vo.setLastmodifytime(vo.getLastmodifytime());
        }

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
    public ActionResult<MessageDataTypeInfoVO> detailInfo(@PathVariable("id") String id) {
        MessageDataTypeEntity entity = messageDataTypeService.getInfo(id);
        MessageDataTypeInfoVO vo = JsonUtil.getJsonToBean(entity, MessageDataTypeInfoVO.class);

        //子表数据转换

        //附表数据转换

        //添加到详情表单对象中
        vo.setType(vo.getType());

        vo.setFullName(vo.getFullName());

        vo.setEnCode(vo.getEnCode());

        vo.setCreatortime(vo.getCreatortime());

        vo.setLastmodifytime(vo.getLastmodifytime());

        return ActionResult.success(vo);
    }


    /**
     * 更新
     *
     * @param id
     * @param messageDataTypeForm
     * @return
     */
    @PostMapping("/Update/{id}")
    @Transactional
    public ActionResult update(@PathVariable("id") String id, @RequestBody @Valid MessageDataTypeForm messageDataTypeForm) throws DataException {

        boolean b = messageDataTypeService.checkForm(messageDataTypeForm, 1);
        if (b) {
            return ActionResult.fail("单行输入不能重复");
        }
        UserInfo userInfo = userProvider.get();
        MessageDataTypeEntity entity = messageDataTypeService.getInfo(id);
        if (entity != null) {
            messageDataTypeForm.setLastModifyTime(DateUtil.getNow());
            messageDataTypeForm.setLastModifyUserId(userInfo.getUserId());
            MessageDataTypeEntity subentity = JsonUtil.getJsonToBean(messageDataTypeForm, MessageDataTypeEntity.class);
            subentity.setCreatorTime(entity.getCreatorTime());
            subentity.setCreatorUserId(entity.getCreatorUserId());
            boolean b1 = messageDataTypeService.updateById(subentity);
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
        MessageDataTypeEntity entity = messageDataTypeService.getInfo(id);
        if (entity != null) {
            messageDataTypeService.delete(entity);

        }
        return ActionResult.success("删除成功");
    }


}
