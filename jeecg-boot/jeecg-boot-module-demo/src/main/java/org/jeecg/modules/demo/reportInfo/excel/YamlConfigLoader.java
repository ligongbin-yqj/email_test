package org.jeecg.modules.demo.reportInfo.excel;

import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.util.Map;

public class YamlConfigLoader {
    @SuppressWarnings("unchecked")
    public static Map<String, Map<String, Integer>> loadYamlConfig(String fileName) {
        Yaml yaml = new Yaml();
        try (InputStream inputStream = YamlConfigLoader.class
                .getClassLoader()
                .getResourceAsStream(fileName)) {
            if (inputStream == null) {
                throw new IllegalArgumentException("YAML file not found: " + fileName);
            }
            return (Map<String, Map<String, Integer>>) yaml.load(inputStream);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse YAML config", e);
        }
    }
}