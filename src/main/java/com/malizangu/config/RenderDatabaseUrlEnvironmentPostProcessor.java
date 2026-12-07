package com.malizangu.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

/** Converts Render's postgres:// DATABASE_URL into Spring JDBC settings. */
public class RenderDatabaseUrlEnvironmentPostProcessor implements EnvironmentPostProcessor {

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String raw = environment.getProperty("DATABASE_URL");
        if (!StringUtils.hasText(raw)) {
            return;
        }
        if (raw.startsWith("jdbc:")) {
            Map<String, Object> map = new HashMap<>();
            map.put("spring.datasource.url", ensureSsl(raw));
            environment.getPropertySources().addFirst(new MapPropertySource("renderDatabaseUrl", map));
            return;
        }

        try {
            String normalized = raw.replace("postgres://", "postgresql://");
            URI uri = URI.create(normalized);
            String user = null;
            String password = null;
            String userInfo = uri.getUserInfo();
            if (userInfo != null) {
                String[] parts = userInfo.split(":", 2);
                user = parts[0];
                if (parts.length > 1) {
                    password = parts[1];
                }
            }
            String host = uri.getHost();
            int port = uri.getPort() > 0 ? uri.getPort() : 5432;
            String path = uri.getPath() == null ? "" : uri.getPath();
            String jdbc = "jdbc:postgresql://" + host + ":" + port + path;
            jdbc = ensureSsl(jdbc);

            Map<String, Object> map = new HashMap<>();
            map.put("spring.datasource.url", jdbc);
            if (user != null) {
                map.put("spring.datasource.username", user);
            }
            if (password != null) {
                map.put("spring.datasource.password", password);
            }
            environment.getPropertySources().addFirst(new MapPropertySource("renderDatabaseUrl", map));
        } catch (Exception ignored) {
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
}
