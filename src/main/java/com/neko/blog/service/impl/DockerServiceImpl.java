package com.neko.blog.service.impl;

import com.neko.blog.service.DockerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
public class DockerServiceImpl implements DockerService {

    private static final String[] CONTAINERS = {
        "blog_mysql", "blog_redis", "blog_minio", "blog_elasticsearch", "blog_rabbitmq"
    };

    private static final Map<String, String> DISPLAY_NAMES = Map.of(
        "blog_mysql", "MySQL",
        "blog_redis", "Redis",
        "blog_minio", "MinIO",
        "blog_elasticsearch", "Elasticsearch",
        "blog_rabbitmq", "RabbitMQ"
    );

    private static final Map<String, String> ICONS = Map.of(
        "blog_mysql", "🐬",
        "blog_redis", "⚡",
        "blog_minio", "💾",
        "blog_elasticsearch", "🔍",
        "blog_rabbitmq", "🐰"
    );

    @Override
    public List<Map<String, String>> getContainerStatuses() {
        List<Map<String, String>> result = new ArrayList<>();

        // Build command: docker inspect all containers in one call
        List<String> cmd = new ArrayList<>();
        cmd.add("docker");
        cmd.add("inspect");
        cmd.add("--format");
        cmd.add("{{.Name}}|{{.State.Status}}|{{.State.Health.Status}}");
        cmd.addAll(Arrays.asList(CONTAINERS));

        // Parse output — one line per existing container
        Set<String> found = new HashSet<>();
        try {
            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.redirectErrorStream(true);
            Process process = pb.start();
            String output = new String(process.getInputStream().readAllBytes()).trim();
            process.waitFor();

            for (String line : output.split("\\R")) {
                String[] parts = line.split("\\|");
                if (parts.length >= 3) {
                    String containerName = parts[0].replaceFirst("^/", "");
                    found.add(containerName);
                    result.add(buildStatus(containerName, parts[1], parts[2]));
                }
            }
        } catch (Exception e) {
            log.warn("Failed to query Docker containers: {}", e.getMessage());
        }

        // Fill in any containers not found
        for (String name : CONTAINERS) {
            if (!found.contains(name)) {
                result.add(buildStatus(name, "not_found", "N/A"));
            }
        }

        return result;
    }

    private Map<String, String> buildStatus(String name, String status, String health) {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("name", name);
        map.put("displayName", DISPLAY_NAMES.getOrDefault(name, name));
        map.put("icon", ICONS.getOrDefault(name, "📦"));
        map.put("status", status);
        map.put("health", health != null ? health : "N/A");
        return map;
    }
}
