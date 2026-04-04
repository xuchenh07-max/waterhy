package com.water.controller;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import com.github.pagehelper.PageInfo;
import com.water.common.R;
import com.water.pojo.*;
import com.water.service.GoodService;
import com.water.service.OrderDetailService;
import com.water.service.OrderService;
import com.water.service.StationsService;
import com.water.utils.Calculating;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

@RestController
@RequestMapping("/order")
public class OrderController {

    @Resource
    private OrderService orderService;

    @Resource
    private OrderDetailService detailService;

    @Resource
    private StationsService stationsService;

    @Resource
    private GoodService goodService;

    @GetMapping
    public R findAll() {
        List<Orders> list = orderService.findAll();
        return R.success(list);
    }

    @GetMapping("/{id}")
    public R findById(@PathVariable("id") Long id) {
        List<Orders> list = orderService.findById(id);
        return R.success(list);
    }

    @GetMapping("/search")
    public R findBySearch(Params params) {
        PageInfo<Orders> info = orderService.findBySearch(params);
        return R.success(info);
    }

    @GetMapping("/search/{id}")
    public R searchAddressById(@PathVariable("id") Long id) {
        Orders orders = orderService.findOrderById(id);
        return R.success(orders);
    }

    @PostMapping
    public R save(@RequestBody Orders orders) {
        if (orders.getOrderid() != null) {
            Orders existingOrder = orderService.findOrderById(orders.getOrderid());
            if (orders.getStatu() == 1 || orders.getStatu() == 2 || orders.getStatu() == 3) {
                existingOrder.setStatu(orders.getStatu() + 1);
            }
            orderService.updateForOrder(existingOrder);
        } else {
            return R.error("订单不存在");
        }
        return R.success();
    }

    @PostMapping("/cancel")
    public R cancel(@RequestBody Orders orders) {
        if (orders.getOrderid() != null) {
            Orders existingOrder = orderService.findOrderById(orders.getOrderid());
            if (orders.getStatu() == 1 || orders.getStatu() == 2) {
                existingOrder.setStatu(0);
            }
            orderService.updateForOrder(existingOrder);
        }
        return R.success();
    }

    @DeleteMapping("/{id}")
    public R delete(@PathVariable("id") Long id) {
        orderService.delete(id);
        return R.success();
    }

    @PutMapping("/delBatch")
    public R delBatch(@RequestBody List<Orders> list) {
        for (Orders orders : list) {
            orderService.delete(orders.getOrderid());
        }
        return R.success();
    }

    /**
     * 创建订单接口 - 已移除地理范围校验
     */
    @PostMapping("/create")
    public R save(@RequestBody Params params) {
        System.out.println("收到下单请求: " + params);
        
        // 调试日志：打印接收到的参数
        if (params.getAddress() != null) {
            System.out.println("地址信息: " + params.getAddress());
            System.out.println("地址用户ID: " + params.getAddress().getAddress_userid());
        }
        if (params.getUserid() != null) {
            System.out.println("Params中的用户ID: " + params.getUserid());
        }

        // 获取传入的商品列表（来自前端选择）
        List<OrderItem> inputGoods = params.getGoodList();
        if (inputGoods == null || inputGoods.isEmpty()) {
            return R.error("未选择商品");
        }
        
        // 校验地址信息
        if (params.getAddress() == null) {
            return R.error("地址信息不能为空");
        }

        // 存储匹配到的数据库商品对象
        List<Good> resultGoods = new ArrayList<>();

        // 核心修改：直接通过商品ID查找商品，跳过所有经纬度/水站距离计算逻辑
        for (OrderItem item : inputGoods) {
            Good good = goodService.findById(item.getGoodid());
            if (good != null) {
                resultGoods.add(good);
            }
        }

        // 校验：如果前端传来的商品在数据库里找不全，说明有问题
        if (resultGoods.size() != inputGoods.size()) {
            return R.error("部分商品信息异常，请刷新重试");
        }

        // 库存校验逻辑
        for (int i = 0; i < inputGoods.size(); i++) {
            OrderItem inputItem = inputGoods.get(i);
            int inputCount = inputItem.getCount();

            // 找到对应的数据库商品对象检查库存
            for (Good dbGood : resultGoods) {
                if (dbGood.getGoodid().equals(inputItem.getGoodid())) {
                    if (inputCount > dbGood.getQuantity()) {
                        return R.error(dbGood.getGoodname() + " 商品库存不足");
                    }
                    break;
                }
            }
        }

        // 生成唯一订单 ID
        Snowflake snowflake = IdUtil.getSnowflake(1, 1);
        Long ordersId;

        synchronized (this) {
            Orders orders = new Orders();
            Long orderId = snowflake.nextId();
            ordersId = orderId;

            orders.setOrderid(orderId);
            orders.setOrdernum(orderId);
            orders.setMoney(params.getOrders().getMoney());
            orders.setCreatetime(DateUtil.now());
            
            // 设置用户ID - 优先从地址对象获取，其次从params直接获取
            Long userId = params.getAddress().getAddress_userid();
            System.out.println("从地址对象获取的用户ID: " + userId);
            
            // 如果地址对象中没有用户ID，尝试从params中获取
            if (userId == null && params.getUserid() != null) {
                userId = params.getUserid().longValue();
                System.out.println("从params获取的用户ID: " + userId);
            }
            
            // 最终校验：用户ID不能为空
            if (userId == null) {
                System.err.println("错误：用户ID为空，无法创建订单");
                return R.error("用户信息异常，请重新登录");
            }
            
            System.out.println("最终使用的用户ID: " + userId);
            orders.setOrder_userid(userId);
            orders.setAddress_id(params.getAddress().getAddressid());
            orders.setRemark(params.getOrders().getRemark());

            // 写入订单主表
            orderService.add(orders);

            // 写入订单详情表并扣减库存
            for (int i = 0; i < resultGoods.size(); i++) {
                Good currentGood = resultGoods.get(i);
                int orderCount = inputGoods.get(i).getCount();

                OrderDetails details = new OrderDetails();
                details.setName(currentGood.getGoodname());
                details.setOrder_id(orderId);
                details.setGood_id(currentGood.getGoodid());
                details.setNumber(orderCount);
                details.setPrice(currentGood.getNewprice() * orderCount);

                // 更新商品库存和销量
                currentGood.setQuantity(currentGood.getQuantity() - orderCount);
                currentGood.setSold(currentGood.getSold() + orderCount);
                goodService.update(currentGood);

                // 写入详情表
                detailService.add(details);
            }
        }

        // 返回生成的订单 ID
        return R.success(ordersId.toString());
    }
}