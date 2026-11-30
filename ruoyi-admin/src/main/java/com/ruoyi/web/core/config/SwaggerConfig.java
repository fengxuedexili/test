package com.ruoyi.web.core.config;

import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.ruoyi.common.config.RuoYiConfig;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

/**
 * SpringDoc / Swagger 接口文档配置
 * <p>
 * 访问：/swagger-ui.html（或 /swagger-ui/index.html）
 *
 * @author site
 */
@Configuration
public class SwaggerConfig
{
    /** 系统基础配置 */
    @Autowired
    private RuoYiConfig ruoyiConfig;

    /**
     * 全局 OpenAPI 信息与 JWT 认证方案
     */
    @Bean
    public OpenAPI customOpenApi()
    {
        return new OpenAPI()
            .components(new Components().addSecuritySchemes("Authorization", securityScheme()))
            .addSecurityItem(new SecurityRequirement().addList("Authorization"))
            .info(getApiInfo());
    }

    @Bean
    public SecurityScheme securityScheme()
    {
        return new SecurityScheme()
            .type(SecurityScheme.Type.HTTP)
            .scheme("bearer")
            .bearerFormat("JWT")
            .in(SecurityScheme.In.HEADER)
            .name("Authorization")
            .description("填写 /login 返回的 token 本身（Swagger 会自动补 Bearer 前缀）");
    }

    /**
     * 后台管理接口分组：/cms/**
     */
    @Bean
    public GroupedOpenApi cmsAdminApi()
    {
        return GroupedOpenApi.builder()
            .group("cms-admin")
            .displayName("后台管理 API（/cms）")
            .pathsToMatch("/cms/**")
            .build();
    }

    /**
     * 前台只读接口分组：/api/site/**
     */
    @Bean
    public GroupedOpenApi siteApi()
    {
        return GroupedOpenApi.builder()
            .group("site-api")
            .displayName("前台只读 API（/api/site）")
            .pathsToMatch("/api/site/**")
            .build();
    }

    /**
     * 文档摘要信息
     */
    public Info getApiInfo()
    {
        return new Info()
            .title("site 官网接口文档")
            .description("企业官网 CMS 后台与前台接口。后台接口需先调用 /login 获取 token，再点击 Authorize 填入 token。")
            .contact(new Contact().name(ruoyiConfig.getName()))
            .version(ruoyiConfig.getVersion());
    }
}

