package com.music.platform.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "file")
public class FileProperties {

    private String uploadDir = "uploads";

    private long audioMaxSize = 50 * 1024 * 1024L;

    private long imageMaxSize = 5 * 1024 * 1024L;
}
