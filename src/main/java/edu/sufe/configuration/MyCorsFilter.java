package edu.sufe.configuration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

//配置跨域


@Configuration
public class MyCorsFilter {
    @Bean
    public CorsFilter corsFilter() {
        //1.添加CORS配置信息
        CorsConfiguration config = new CorsConfiguration();
        // 放行哪些原始域：优先从环境变量 ALLOWED_ORIGINS 中读取，逗号分隔。
        String allowed = System.getenv("ALLOWED_ORIGINS");
        if (allowed == null || allowed.isEmpty()) {
            // 开发时默认允许所有来源，生产环境请在容器/compose 中设置 ALLOWED_ORIGINS
            config.addAllowedOriginPattern("*");
        } else {
            for (String o : allowed.split(",")) {
                config.addAllowedOriginPattern(o.trim());
            }
        }
        // 是否发送 Cookie 信息（对于需要登录的 API，通常需要 true）
        config.setAllowCredentials(true);
        // 放行哪些原始域(请求方式) - 明确列出常用方法
        config.addAllowedMethod("GET");
        config.addAllowedMethod("POST");
        config.addAllowedMethod("PUT");
        config.addAllowedMethod("DELETE");
        config.addAllowedMethod("OPTIONS");
        // 放行哪些原始域(头部信息)
        config.addAllowedHeader("*");
        // 暴露哪些头部信息 - 避免暴露全部头部，列出常用的几项
        config.addExposedHeader("Authorization");
        config.addExposedHeader("Content-Type");
        config.addExposedHeader("X-Total-Count");

        //2.添加映射路径
        UrlBasedCorsConfigurationSource configSource = new UrlBasedCorsConfigurationSource();
        configSource.registerCorsConfiguration("/**", config);

        //3.返回新的CorsFilter.
        return new CorsFilter(configSource);
    }
}
