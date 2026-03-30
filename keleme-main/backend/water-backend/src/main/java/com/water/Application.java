package com.water;

import com.water.pojo.User;
import com.water.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import tk.mybatis.spring.annotation.MapperScan;

import javax.annotation.Resource;

@SpringBootApplication
@MapperScan("com.water.mapper")
public class Application {

    @Resource
    private UserService userService;

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }


}