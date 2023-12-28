package scip.message.controller;

import io.swagger.annotations.Api;
import scip.message.UserDeviceApi;
import scip.message.entity.UserDeviceEntity;
import scip.message.service.UserDeviceService;
import scip.util.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@Slf4j
@RestController
@Api(tags = "个推", value = "UserDevice")
@RequestMapping("/api/message/UserDevice")
public class UserDeviceController implements UserDeviceApi {
    @Autowired
    private UserDeviceService userDeviceService;


    @Override
    @GetMapping("/getInfoByClientId/{id}")
    public UserDeviceEntity getInfoByClientId(@RequestParam("id") String id) {
        return userDeviceService.getInfoByClientId(id);
    }

    @Override
    @PostMapping("/update/{id}")
    public Boolean update(@RequestParam("id") String id, @RequestBody UserDeviceEntity entity){
        return userDeviceService.update(id, entity);
    }

    @Override
    @PostMapping("/create")
    public Boolean create(@RequestBody UserDeviceEntity userDeviceEntity){
        userDeviceService.create(userDeviceEntity);
        return true;
    }

    @Override
    @PostMapping("/delete")
    public void delete(@RequestBody UserDeviceEntity userDeviceEntity) {
        userDeviceService.delete(userDeviceEntity);
    }

}
