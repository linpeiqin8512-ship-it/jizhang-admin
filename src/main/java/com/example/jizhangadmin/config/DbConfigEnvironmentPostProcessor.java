package com.example.jizhangadmin.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * 动态数据库配置：启动时请求 Gist 获取公网地址，将数据源连接字符串中的 IP 和端口替换为隧道地址，确保后端始终连上 TCP 隧道。
 * 统一配置源（与 Android 方案 C 一致），禁止在代码/配置文件中写死。
 * 优先级：环境变量 > 配置 URL；解析 db_host/db_port 或 host/port。
 */
public class DbConfigEnvironmentPostProcessor implements EnvironmentPostProcessor {

    /** Gist Raw 链接，返回 JSON 含 host/db_host、port/db_port 等 */
    private static final String CONFIG_URL = "https://gist.githubusercontent.com/linpeiqin8512-ship-it/ce6d236c694b44d79e108ef85fa54a16/raw/ee4ad70ffeee00993efdcb450d41257dc02abb6d/db_config.json";
    private static final String DEFAULT_DB_NAME = "AccountBookDB";
    private static final String DEFAULT_USER = "sa";
    private static final String DEFAULT_PASSWORD = "123456";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String host = null;
        String port = null;
        String dbName = null;
        String user = null;
        String password = null;

        // 1) 优先使用环境变量（生产建议）
        host = environment.getProperty("DB_HOST");
        port = environment.getProperty("DB_PORT");
        dbName = environment.getProperty("DB_NAME");
        user = environment.getProperty("DB_USER");
        password = environment.getProperty("DB_PASSWORD");

        // 2) 若 host/port 未从环境变量获取，则从 Gist 读取（必须使用 db_host、db_port 字段）
        if (isEmpty(host) || isEmpty(port)) {
            Map<String, String> fromUrl = fetchFromConfigUrl();
            if (fromUrl != null) {
                if (isEmpty(host)) host = fromUrl.get("db_host");
                if (isEmpty(port)) port = fromUrl.get("db_port");
                if (isEmpty(dbName)) dbName = fromUrl.get("dbName");
                if (isEmpty(user)) user = firstNonEmpty(fromUrl.get("user"), fromUrl.get("username"));
                if (isEmpty(password)) password = fromUrl.get("password");
            }
        }

        // 3) 应用默认值（与需求约定一致）；端口取数字部分以兼容 JSON 中 port 为数字或带多余字段
        if (isEmpty(host)) host = "localhost";
        if (isEmpty(port)) port = "1433";
        else port = digitsOnly(port);
        if (isEmpty(dbName)) dbName = DEFAULT_DB_NAME;
        if (isEmpty(user)) user = DEFAULT_USER;
        if (isEmpty(password)) password = DEFAULT_PASSWORD;

        String url = buildJdbcUrl(host.trim(), port.trim(), dbName.trim());
        Map<String, Object> props = new HashMap<>();
        props.put("spring.datasource.url", url);
        props.put("spring.datasource.username", user.trim());
        props.put("spring.datasource.password", password);

        environment.getPropertySources().addFirst(new MapPropertySource("dbConfig", props));
    }

    private static boolean isEmpty(String s) {
        return s == null || s.isBlank();
    }

    private static String firstNonEmpty(String... values) {
        for (String v : values) {
            if (!isEmpty(v)) return v.trim();
        }
        return null;
    }

    /** 只保留数字部分，兼容 port 为数字或混入其它字符（如 Gist 中 port 与下一键之间无逗号） */
    private static String digitsOnly(String s) {
        if (s == null) return null;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            if (Character.isDigit(s.charAt(i))) sb.append(s.charAt(i));
        }
        return sb.length() > 0 ? sb.toString() : s.trim();
    }

    private static String buildJdbcUrl(String host, String port, String databaseName) {
        return "jdbc:sqlserver://" + host + ":" + port
                + ";databaseName=" + databaseName
                + ";encrypt=true;trustServerCertificate=true;loginTimeout=30";
    }

    /**
     * 请求配置 URL 获取 JSON，解析 host、port、dbName、user、password（若存在）。
     */
    private static Map<String, String> fetchFromConfigUrl() {
        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(CONFIG_URL))
                    .GET()
                    .timeout(Duration.ofSeconds(10))
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) return null;
            return parseSimpleJson(response.body());
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 简单解析仅包含 "key": "value" 或 "key": number 的 JSON，满足当前 Gist 格式。
     */
    private static Map<String, String> parseSimpleJson(String json) {
        Map<String, String> out = new HashMap<>();
        if (json == null || json.isBlank()) return out;
        json = json.trim();
        if (!json.startsWith("{")) return out;
        String inner = json.substring(1, json.length() - 1).trim();
        String[] pairs = inner.split(",");
        for (String pair : pairs) {
            String[] kv = pair.split(":", 2);
            if (kv.length != 2) continue;
            String k = kv[0].trim().replace("\"", "").trim();
            String v = kv[1].trim();
            if (v.startsWith("\"")) v = v.substring(1);
            if (v.endsWith("\"")) v = v.substring(0, v.length() - 1);
            v = v.trim();
            out.put(k, v);
        }
        return out;
    }
}
