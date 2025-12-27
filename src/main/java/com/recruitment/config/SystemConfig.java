package com.recruitment.config;

import java.io.*;
import java.util.*;

/**
 * 系统配置管理类
 * 使用单例模式管理系统配置
 */
public class SystemConfig {

    private static volatile SystemConfig instance;
    private final Properties properties;
    private String configFilePath;

    // 默认配置值
    private static final Map<String, String> DEFAULT_CONFIG = Map.ofEntries(
        Map.entry("system.name", "智能招聘系统"),
        Map.entry("system.version", "1.0.0"),
        Map.entry("ai.matching.threshold", "60.0"),
        Map.entry("ai.interview.enabled", "true"),
        Map.entry("ai.nlp.enabled", "true"),
        Map.entry("data.directory", "./data"),
        Map.entry("report.directory", "./reports"),
        Map.entry("log.level", "INFO"),
        Map.entry("job.max.applications", "100"),
        Map.entry("user.session.timeout", "30"),
        Map.entry("notification.email.enabled", "false"),
        Map.entry("notification.sms.enabled", "false")
    );

    /**
     * 私有构造函数（单例模式）
     */
    private SystemConfig() {
        properties = new Properties();
        loadDefaultConfig();
    }

    /**
     * 获取单例实例（双重检查锁定）
     */
    public static SystemConfig getInstance() {
        if (instance == null) {
            synchronized (SystemConfig.class) {
                if (instance == null) {
                    instance = new SystemConfig();
                }
            }
        }
        return instance;
    }

    /**
     * 加载默认配置
     */
    private void loadDefaultConfig() {
        properties.putAll(DEFAULT_CONFIG);
    }

    /**
     * 从文件加载配置
     */
    public void loadFromFile(String filePath) throws IOException {
        this.configFilePath = filePath;
        File configFile = new File(filePath);
        
        if (configFile.exists()) {
            try (InputStream input = new FileInputStream(configFile)) {
                properties.load(input);
                System.out.println("配置已从文件加载: " + filePath);
            }
        } else {
            // 如果配置文件不存在，创建默认配置文件
            saveToFile(filePath);
            System.out.println("已创建默认配置文件: " + filePath);
        }
    }

    /**
     * 保存配置到文件
     */
    public void saveToFile(String filePath) throws IOException {
        File configFile = new File(filePath);
        File parentDir = configFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }
        
        try (OutputStream output = new FileOutputStream(configFile)) {
            properties.store(output, "智能招聘系统配置文件");
        }
    }

    /**
     * 获取字符串配置
     */
    public String getString(String key) {
        return properties.getProperty(key, DEFAULT_CONFIG.get(key));
    }

    /**
     * 获取字符串配置（带默认值）
     */
    public String getString(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    /**
     * 获取整数配置
     */
    public int getInt(String key) {
        String value = getString(key);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return Integer.parseInt(DEFAULT_CONFIG.getOrDefault(key, "0"));
        }
    }

    /**
     * 获取浮点数配置
     */
    public double getDouble(String key) {
        String value = getString(key);
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return Double.parseDouble(DEFAULT_CONFIG.getOrDefault(key, "0.0"));
        }
    }

    /**
     * 获取布尔配置
     */
    public boolean getBoolean(String key) {
        String value = getString(key);
        return Boolean.parseBoolean(value);
    }

    /**
     * 设置配置
     */
    public void set(String key, String value) {
        properties.setProperty(key, value);
    }

    /**
     * 设置整数配置
     */
    public void setInt(String key, int value) {
        properties.setProperty(key, String.valueOf(value));
    }

    /**
     * 设置浮点数配置
     */
    public void setDouble(String key, double value) {
        properties.setProperty(key, String.valueOf(value));
    }

    /**
     * 设置布尔配置
     */
    public void setBoolean(String key, boolean value) {
        properties.setProperty(key, String.valueOf(value));
    }

    /**
     * 检查配置是否存在
     */
    public boolean hasKey(String key) {
        return properties.containsKey(key);
    }

    /**
     * 获取所有配置键
     */
    public Set<String> getAllKeys() {
        Set<String> keys = new HashSet<>();
        for (Object key : properties.keySet()) {
            keys.add(key.toString());
        }
        return keys;
    }

    /**
     * 获取系统名称
     */
    public String getSystemName() {
        return getString("system.name");
    }

    /**
     * 获取系统版本
     */
    public String getSystemVersion() {
        return getString("system.version");
    }

    /**
     * 获取AI匹配阈值
     */
    public double getAIMatchingThreshold() {
        return getDouble("ai.matching.threshold");
    }

    /**
     * 是否启用AI面试
     */
    public boolean isAIInterviewEnabled() {
        return getBoolean("ai.interview.enabled");
    }

    /**
     * 获取数据目录
     */
    public String getDataDirectory() {
        return getString("data.directory");
    }

    /**
     * 获取报告目录
     */
    public String getReportDirectory() {
        return getString("report.directory");
    }

    /**
     * 打印所有配置
     */
    public void printAllConfig() {
        System.out.println("=== 系统配置 ===");
        List<String> keys = new ArrayList<>(getAllKeys());
        Collections.sort(keys);
        for (String key : keys) {
            System.out.printf("  %s = %s%n", key, getString(key));
        }
        System.out.println("================");
    }

    /**
     * 重置为默认配置
     */
    public void resetToDefault() {
        properties.clear();
        loadDefaultConfig();
    }

    /**
     * 获取配置摘要
     */
    public String getConfigSummary() {
        return String.format(
            "%s v%s | AI匹配阈值: %.0f%% | AI面试: %s",
            getSystemName(),
            getSystemVersion(),
            getAIMatchingThreshold(),
            isAIInterviewEnabled() ? "启用" : "禁用"
        );
    }
}
