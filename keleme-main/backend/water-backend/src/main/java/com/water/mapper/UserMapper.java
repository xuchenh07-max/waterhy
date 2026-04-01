package com.water.mapper;

import com.water.pojo.Params;
import com.water.pojo.User;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;
import tk.mybatis.mapper.common.Mapper;

import java.util.List;

/**
 * Created with IntelliJ IDEA 2021.
 *
 * @Author: Mr Qin
 * @Date: 2023/09/07/21:32
 * @Description: 该持久层操作的是user
 */
@Repository
public interface UserMapper extends Mapper<User> {

    /**
     * 分页查询
     * @param params
     * @return
     */
    List<User> findBySearch(@Param("params") Params params);

    /**
     * 根据学号模糊查询
     * @param student_id
     * @return
     */
    @Select("select * from user where student_id = #{student_id} limit 1;")
    User findByName(@Param("student_id") String student_id);

    /**
     * 根据学号、密码、学校 ID 精准查询登录用户
     * @param studentId
     * @param password
     * @param schoolId
     * @return
     */
    User findByStudentIdAndPassAndSchoolId(@Param("studentId") String studentId, @Param("password") String password, @Param("schoolId") Integer schoolId);

    /**
     * 根据手机号、密码、学校 ID 精准查询登录用户（管理员登录）
     * @param phone
     * @param password
     * @param schoolId
     * @return
     */
    User findByPhoneAndPassAndStation(@Param("phone") String phone, @Param("password") String password, @Param("schoolId") Integer schoolId);

    // ... existing code ...

    /**
     * 根据手机号查询用户
     * @param phone
     * @return
     */
    @Select("select * from user where phone = #{phone} limit 1;")
    User findByPhone(@Param("phone") String phone);

    @Select("select * from user where userid = #{userid} limit 1;")
    User findByStudentId(@Param("userid") Long userid);

}

