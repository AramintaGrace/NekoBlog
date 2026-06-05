package com.neko.blog.service;

import java.util.List;
import java.util.Map;

public interface DockerService {
    /**
     * Get status of all blog-related Docker containers.
     * Each map contains: name, containerName, status, health.
     */
    List<Map<String, String>> getContainerStatuses();
}
