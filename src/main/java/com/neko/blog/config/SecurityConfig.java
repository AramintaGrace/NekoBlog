package com.neko.blog.config;

import com.neko.blog.filter.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {
    
    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**", "/api/public/**", "/api/util/**", "/doc.html", "/webjars/**", "/v3/api-docs/**", "/swagger-ui/**", "/api-docs/**", "/uploads/**").permitAll()
                .requestMatchers("/api/profile/owner").permitAll()
                .requestMatchers("/api/profile/about").permitAll() // 关于我公开
                .requestMatchers("/api/featured/**").permitAll() // 推荐内容公开
                .requestMatchers("/api/doc-categories").permitAll() // 文档分类列表公开访问
                .requestMatchers("/api/navigation-categories").permitAll() // 导航分类列表公开
                .requestMatchers("/api/tags", "/api/tags/**").permitAll() // 标签列表公开
                .requestMatchers("/api/article-categories").permitAll() // 文章分类公开
                .requestMatchers("/api/projects/**").permitAll() // 项目公开
                .requestMatchers(HttpMethod.POST, "/api/projects/*/like").permitAll()
                .requestMatchers(HttpMethod.DELETE, "/api/projects/*/like").permitAll()
                .requestMatchers("/api/project-categories").permitAll() // 项目分类公开
                .requestMatchers("/api/project-tags").permitAll() // 项目标签公开
                .requestMatchers("/api/project-tags/**").permitAll() // 项目标签详情公开
                .requestMatchers("/api/document-tags").permitAll() // 文档标签公开
                .requestMatchers("/api/document-tags/**").permitAll()
                .requestMatchers("/api/navigation-tags").permitAll()
                .requestMatchers("/api/navigation-tags/**").permitAll() // 文档标签详情公开
                .requestMatchers(HttpMethod.GET, "/api/documents", "/api/documents/**").permitAll() // 文档列表和详情（GET）公开访问
                .requestMatchers(HttpMethod.GET, "/api/articles", "/api/articles/**").permitAll() // 文章列表和详情（GET）公开访问
                .requestMatchers(HttpMethod.POST, "/api/articles/*/like").permitAll() // 点赞公开
                .requestMatchers(HttpMethod.DELETE, "/api/articles/*/like").permitAll() // 取消点赞公开
                .requestMatchers("/api/articles/admin/**").hasRole("ADMIN") // 文章管理（重建索引等）需要管理员权限
                .requestMatchers("/api/navigations/public", "/api/navigations/public/**").permitAll() // 导航列表公开访问
                .requestMatchers("/api/navigation-categories/public", "/api/navigation-categories/public/**").permitAll() // 导航分类列表公开访问
                .requestMatchers("/api/navigations/**").hasRole("ADMIN") // 导航管理需要管理员权限
                .requestMatchers("/api/navigation-categories/**").hasRole("ADMIN") // 导航分类管理需要管理员权限
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/doc-categories/**").hasRole("ADMIN") // 文档分类管理需要管理员权限
                .requestMatchers("/api/documents/**").hasRole("ADMIN") // 文档的创建、更新、删除需要管理员权限
                .requestMatchers("/api/profile/**").authenticated()
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // 明确指定允许的源，不要使用通配符
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:5173", "http://localhost:3000"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        // 明确指定允许的请求头，不要使用通配符
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With"));
        configuration.setAllowCredentials(true);
        // 设置预检请求的缓存时间
        configuration.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}

