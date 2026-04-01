package com.water.pojo.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data // 确保有这个注解
public class StudentImportVO {

    @ExcelProperty("学号")
    private String student_id; // 变量名必须是这个

    @ExcelProperty("姓名")
    private String name;

    @ExcelProperty("性别")
    private String gender;
}