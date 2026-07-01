package com.fund.invest.domain.analysis;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service for loading and managing prompt templates.
 * Follows Single Responsibility Principle - only handles template loading.
 */
@Service
public class PromptTemplateService {
    private static final Logger log = LoggerFactory.getLogger(PromptTemplateService.class);

    private static final String TEMPLATE_DIR = "promptTemplates/";
    private final Map<String, String> templateCache = new ConcurrentHashMap<>();

    /**
     * Load a template by name from classpath.
     */
    private String loadTemplate(String templateName) {
        return templateCache.computeIfAbsent(templateName, this::loadFromClasspath);
    }

    /**
     * Load a template with parameters replaced.
     */
    public String loadTemplate(String templateName, Map<String, Object> parameters) {
        String template = loadTemplate(templateName);
        return replaceParameters(template, parameters);
    }

    private String loadFromClasspath(String templateName) {
        String resourcePath = TEMPLATE_DIR + templateName;
        try {
            ClassPathResource resource = new ClassPathResource(resourcePath);
            if (!resource.exists()) {
                log.warn("Template not found: {}", resourcePath);
                return null;
            }
            return Files.readString(Paths.get(resource.getURI()));
        } catch (IOException e) {
            log.error("Failed to load template {}: {}", templateName, e.getMessage(), e);
            return null;
        }
    }

    private String replaceParameters(String template, Map<String, Object> parameters) {
        if (template == null || parameters == null) {
            return template;
        }

        String result = template;
        for (Map.Entry<String, Object> entry : parameters.entrySet()) {
            String placeholder = "%" + entry.getKey() + "%";
            String value = entry.getValue() != null ? entry.getValue().toString() : "";
            result = result.replace(placeholder, value);
        }
        return result;
    }

    /**
     * Clear template cache (useful for development).
     */
    public void clearCache() {
        templateCache.clear();
    }
}