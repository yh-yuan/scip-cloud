package scip.message.service.impl;


import scip.message.entity.MessageDataTypeEntity;
import scip.message.mapper.MessageDataTypeMapper;
import scip.message.service.MessageDataTypeService;

import scip.service.*;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import scip.util.RandomUtil;

import java.math.BigDecimal;

import cn.hutool.core.util.ObjectUtil;
import scip.permission.model.authorize.AuthorizeConditionModel;


import java.lang.reflect.Field;

import com.baomidou.mybatisplus.annotation.TableField;

import java.util.stream.Collectors;

import scip.message.model.messagedatatype.*;


import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import java.text.SimpleDateFormat;

import scip.util.*;

import java.util.*;

/**
 * 消息中心类型数据
 * 版本： V3.2.0
 * 版权： scip
 * 作者： scip开发平台组
 * 日期： 2022-08-18
 */
@Service
public class MessageDataTypeServiceImpl extends ServiceImpl<MessageDataTypeMapper, MessageDataTypeEntity> implements MessageDataTypeService {


    @Autowired
    private UserProvider userProvider;


    @Override
    public List<MessageDataTypeEntity> getList(MessageDataTypePagination messageDataTypePagination) {
        return getTypeList(messageDataTypePagination, messageDataTypePagination.getDataType());
    }

    @Override
    public List<MessageDataTypeEntity> getTypeList(MessageDataTypePagination messageDataTypePagination, String dataType) {
        String userId = userProvider.get().getUserId();
        int total = 0;
        int messageDataTypeNum = 0;
        QueryWrapper<MessageDataTypeEntity> messageDataTypeQueryWrapper = new QueryWrapper<>();

        if (ObjectUtil.isNotEmpty(messageDataTypePagination.getName())) {
            messageDataTypeNum++;
            messageDataTypeQueryWrapper.lambda().like(MessageDataTypeEntity::getFullName, messageDataTypePagination.getName());
        }

        if (ObjectUtil.isNotEmpty(messageDataTypePagination.getCode())) {
            messageDataTypeNum++;
            messageDataTypeQueryWrapper.lambda().like(MessageDataTypeEntity::getEnCode, messageDataTypePagination.getCode());
        }

        //排序
        if (StringUtil.isEmpty(messageDataTypePagination.getSidx())) {
            messageDataTypeQueryWrapper.lambda().orderByDesc(MessageDataTypeEntity::getCreatorTime);
        } else {
            try {
                String sidx = messageDataTypePagination.getSidx();
                MessageDataTypeEntity messageDataTypeEntity = new MessageDataTypeEntity();
                Field declaredField = messageDataTypeEntity.getClass().getDeclaredField(sidx);
                declaredField.setAccessible(true);
                String value = declaredField.getAnnotation(TableField.class).value();
                messageDataTypeQueryWrapper = "asc".equals(messageDataTypePagination.getSort().toLowerCase()) ? messageDataTypeQueryWrapper.orderByAsc(value) : messageDataTypeQueryWrapper.orderByDesc(value);
            } catch (NoSuchFieldException e) {
                e.printStackTrace();
            }
        }
        if ("0".equals(dataType)) {
            if (total > 0  || total == 0) {
                Page<MessageDataTypeEntity> page = new Page<>(messageDataTypePagination.getCurrentPage(), messageDataTypePagination.getPageSize());
                IPage<MessageDataTypeEntity> userIPage = this.page(page, messageDataTypeQueryWrapper);
                return messageDataTypePagination.setData(userIPage.getRecords(), userIPage.getTotal());
            } else {
                List<MessageDataTypeEntity> list = new ArrayList();
                return messageDataTypePagination.setData(list, list.size());
            }
        } else {
            return this.list(messageDataTypeQueryWrapper);
        }
    }


    @Override
    public List<MessageDataTypeEntity> getListByType(List<String> type) {
        QueryWrapper<MessageDataTypeEntity> queryWrapper = new QueryWrapper<>();
        if (type != null && type.size() > 0) {
            queryWrapper.lambda().in(MessageDataTypeEntity::getType, type);
        } else {
            queryWrapper.lambda().eq(MessageDataTypeEntity::getType, "-1");
        }
        queryWrapper.lambda().orderByAsc(MessageDataTypeEntity::getEnCode);
        return this.list(queryWrapper);
    }

    @Override
    public MessageDataTypeEntity getInfo(String id) {
        QueryWrapper<MessageDataTypeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(MessageDataTypeEntity::getId, id);
        return this.getOne(queryWrapper);
    }

    @Override
    public MessageDataTypeEntity getInfo(String type, String code) {
        QueryWrapper<MessageDataTypeEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(MessageDataTypeEntity::getType, type);
        queryWrapper.lambda().eq(MessageDataTypeEntity::getEnCode, code);
        return this.getOne(queryWrapper);
    }

    @Override
    public void create(MessageDataTypeEntity entity) {
        this.save(entity);
    }

    @Override
    public boolean update(String id, MessageDataTypeEntity entity) {
        entity.setId(id);
        return this.updateById(entity);
    }

    @Override
    public void delete(MessageDataTypeEntity entity) {
        if (entity != null) {
            this.removeById(entity.getId());
        }
    }
    //子表方法

    //列表子表数据方法


    //验证表单唯一字段
    @Override
    public boolean checkForm(MessageDataTypeForm form, int i) {
        int total = 0;
        if (total > i) {
            return true;
        }
        return false;
    }



}