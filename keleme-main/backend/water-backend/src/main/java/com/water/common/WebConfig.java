package com.water.common;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;

/**
 * Created with IntelliJ IDEA 2021.
 *
 * @Author: Mr Qin
 * @Date: 2023/08/30/15:03
 * @Description:    TODO:配置拦截器
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Resource
    private JwtInterceptor jwtInterceptor;

    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        //指定controller统一的接口前缀
        configurer.addPathPrefix("/api",clazz -> clazz.isAnnotationPresent(RestController.class));
    }

    //加自定义拦截器 JwtInterceptor
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor).addPathPatterns("/api/**")
                .excludePathPatterns("/api/files/**")
                .excludePathPatterns("/api/captcha")
                .excludePathPatterns("/api/type/upload")
                .excludePathPatterns("/api/user/login")
                .excludePathPatterns("/api/employee/login")
                .excludePathPatterns("/api/good/**")
                .excludePathPatterns("/api/address/**")
                .excludePathPatterns("/api/school")  // 学校列表接口免认证
                .excludePathPatterns("/api/school/**")  // 新增：支持根据站点查询学校
                .excludePathPatterns("/api/building/**")  // 楼宇查询接口免认证
                .excludePathPatterns("/api/userProfile/**")  // 用户资料接口免认证
                .excludePathPatterns("/api/station")
                .excludePathPatterns("/api/station/suitable")
                .excludePathPatterns("/api/user/register");
    }

}
