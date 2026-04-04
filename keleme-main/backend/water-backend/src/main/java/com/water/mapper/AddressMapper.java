package com.water.mapper;

import com.water.pojo.Address;
import com.water.pojo.Employee;
import com.water.pojo.Params;
import com.water.pojo.User;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;
import tk.mybatis.mapper.common.Mapper;

import java.util.List;

/**
 * @Author Alin
 * @date 2023/9/13 013 15:57
 * @Description:
 */
@Repository
public interface AddressMapper extends Mapper<Address> {

    /**
     * 分页查询
     * @param params
     * @return
     */
    List<Address> findBySearch(@Param("params") Params params);

    /**
     * 根据用户名模糊查询
     * @param student_num
     * @return
     */
    @Select("select * from address where student_num = #{student_num} limit 1;")
    Address findByName(@Param("student_num") String student_num);


    List<Address> getAddressById(Integer id);

    /**
     * 检查用户的地址是否已存在（根据building_id和room_number判断）
     * @param userId 用户ID
     * @param buildingId 楼宇ID
     * @param roomNumber 房间号
     * @return
     */
    @Select("select * from address where address_userid = #{userId} and building_id = #{buildingId} and room_number = #{roomNumber} limit 1")
    Address checkAddressExists(@Param("userId") Long userId, @Param("buildingId") Integer buildingId, @Param("roomNumber") String roomNumber);
}
