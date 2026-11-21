package com.uninter.ads.back_end.infrastructure.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigUtils {
    private static final Properties PROPERTIES = new Properties();

    static {
        // Carrega application.properties do classpath
        try (InputStream input = ConfigUtils.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (input == null) {
                throw new RuntimeException("application.properties não encontrado");
            }
            PROPERTIES.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Falha ao carregar arquivo de configuração", e);
        }
    }

    public static String get(String key) {
        return PROPERTIES.getProperty(key);
    }
}
