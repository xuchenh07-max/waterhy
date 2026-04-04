package com.water.controller;

import com.github.pagehelper.PageInfo;
import com.water.common.R;
import com.water.pojo.Address;
import com.water.pojo.Params;
import com.water.service.AddressService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author Alin
 * @date 2023/9/13 013 15:53
 * @Description:
 */
@RestController
@RequestMapping("/address")
@CrossOrigin
public class AddressController {
    @Resource
    private AddressService addressService;

    /**
     * 查询全部地址
     * @return
     */
    @GetMapping
    public R findAll(){
        List<Address> list = addressService.findAll();
        return R.success(list);
    }

    /**
     *分页查询
     * @param params
     * @return
     */
    @GetMapping("/search")
    public R findBySearch(Params params){
        PageInfo<Address> info = addressService.findBySearch(params);
        return R.success(info);
    }


    /**
     * 新增地址
     * 如果该用户的该楼栋和房间号已存在，则提示已存在，否则直接新增
     * @param address
     * @return
     */
    @PostMapping
    public R save(@RequestBody Address address){
        // 参数校验
        if (address.getAddress_userid() == null) {
            return R.error("用户ID不能为空");
        }
        if (address.getBuildingId() == null) {
            return R.error("楼宇ID不能为空");
        }
        if (address.getRoomNumber() == null || address.getRoomNumber().trim().isEmpty()) {
            return R.error("房间号不能为空");
        }
        
        // 检查该用户的该楼栋和房间号是否已存在
        Address existingAddress = addressService.checkAddressExists(
                address.getAddress_userid(), 
                address.getBuildingId(), 
                address.getRoomNumber()
        );
        
        if (existingAddress != null) {
            return R.error("该地址已存在，请勿重复添加");
        }
        
        // 直接新增地址
        addressService.add(address);
        return R.success("地址保存成功");
    }

    /**
     * 根据address_userid查询用户地址
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    public R findAddressById(@PathVariable("id") Integer id){
        List<Address> list = addressService.getAddressById(id);
        return R.success(list);
    }
    /**
     * 根据id删除某条记录
     * @param id
     * @return
     */
    @DeleteMapping("/{id}")
    public R delete(@PathVariable("id") Integer id){
        addressService.delete(id);
        return R.success();
    }

    /**
     * 根据id查询地址
     * @param id
     * @return
     */
    @GetMapping("/search/{id}")
    public R searchAddressById(@PathVariable("id") Long id){
        Address address = addressService.getAddressByAddrid(id);
        return R.success(address);
    }
}






