package com.mln.cnh_hdh_vietnam_2045.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

/**
 * Cấu hình CORS — cho phép ReactTS (Vite port 5173) gọi API
 *
 * Áp dụng cho toàn bộ endpoint /api/**
 * Cho phép: GET, POST, PUT, DELETE, OPTIONS
 */
@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {

        CorsConfiguration config = new CorsConfiguration();

        // ── Origins được phép ────────────────────────────────────────
        // ReactTS Vite dev server (port 5173 & 5174)
        config.setAllowedOrigins(List.of(
                "http://localhost:5173",
                "http://localhost:5174",
                "http://127.0.0.1:5173",
                "http://127.0.0.1:5174"
        ));

        // ── HTTP Methods ──────────────────────────────────────────────
        config.setAllowedMethods(List.of("*"));

        // ── Headers ───────────────────────────────────────────────────
        config.setAllowedHeaders(List.of("*"));

        // ── Cho phép gửi cookie / Authorization header ────────────────
        config.setAllowCredentials(true);

        // ── Cache preflight 1 giờ (giảm số lần OPTIONS) ──────────────
        config.setMaxAge(3600L);

        // Áp dụng cho toàn bộ path
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return new CorsFilter(source);
    }
}
