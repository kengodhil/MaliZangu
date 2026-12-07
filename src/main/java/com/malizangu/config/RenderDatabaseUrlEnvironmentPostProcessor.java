package com.malizangu.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Converts Render / Heroku style DATABASE_URL (postgres://user:pass@host:port/db)
 * into Spring Boot JDBC properties. Runs before DataSource auto-configuration.
 */
public class RenderDatabaseUrlEnvironmentPostProcessor implements EnvironmentPostProcessor, Ordered {

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String raw = firstNonBlank(
                environment.getProperty("DATABASE_URL"),
                System.getenv("DATABASE_URL")
        );
        if (!StringUtils.hasText(raw)) {
            return;
        }

        Map<String, Object> map = new HashMap<>();

        if (raw.startsWith("jdbc:")) {
            map.put("spring.datasource.url", ensureSsl(raw));
            environment.getPropertySources().addFirst(new MapPropertySource("renderDatabaseUrl", map));
            return;
        }

        try {
            String normalized = raw.trim();
            if (normalized.startsWith("postgres://")) {
                normalized = "postgresql://" + normalized.substring("postgres://".length());
            }
            URI uri = URI.create(normalized);

            String user = null;
            String password = null;
            String userInfo = uri.getUserInfo();
            if (userInfo != null) {
                String[] parts = userInfo.split(":", 2);
                user = decode(parts[0]);
                if (parts.length > 1) {
                    password = decode(parts[1]);
                }
            }

            String host = uri.getHost();
            int port = uri.getPort() > 0 ? uri.getPort() : 5432;
            String path = uri.getPath() == null ? "" : uri.getPath();
            String jdbc = "jdbc:postgresql://" + host + ":" + port + path;
            jdbc = ensureSsl(jdbc);

            map.put("spring.datasource.url", jdbc);
            if (user != null) {
                map.put("spring.datasource.username", user);
            }
            if (password != null) {
                map.put("spring.datasource.password", password);
            }

            environment.getPropertySources().addFirst(new MapPropertySource("renderDatabaseUrl", map));
            System.out.println("[MaliZangu] DATABASE_URL converted to JDBC for host=" + host);
        } catch (Exception e) {
            System.err.println("[MaliZangu] Failed to parse DATABASE_URL: " + e.getMessage());
        }
    }

    private static String decode(String value) {
        try {
            return URLDecoder.decode(value, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return value;
        }
    }

    private static String ensureSsl(String jdbcUrl) {
        if (jdbcUrl.contains("sslmode=")) {
            return jdbcUrl;
        }
        if (jdbcUrl.contains("localhost") || jdbcUrl.contains("127.0.0.1")) {
            return jdbcUrl;
        }
        return jdbcUrl.contains("?") ? jdbcUrl + "&sslmode=require" : jdbcUrl + "?sslmode=require";
    }

    private static String firstNonBlank(String a, String b) {
        if (StringUtils.hasText(a)) return a;
        if (StringUtils.hasText(b)) return b;
        return null;
    }
}
