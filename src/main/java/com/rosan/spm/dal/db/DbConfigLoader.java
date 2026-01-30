package com.rosan.spm.dal.db;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class DbConfigLoader {
    private static final Path CONFIG_PATH = resolveConfigPath();

    private DbConfigLoader() {}

    private static Path resolveConfigPath() {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            return Path.of("C:/ProgramData/SPM/spmdb.properties");
        } else {
            return Path.of("/etc/spm/spmdb.properties");
        }
    }

    public static Properties load() {
        try {
            if (Files.notExists(CONFIG_PATH)) {
                createDefaultConfig();
            }

            Properties props = new Properties();
            try (InputStream in = Files.newInputStream(CONFIG_PATH)) {
                props.load(in);
            }

            validate(props);
            return props;

        } catch (IOException e) {
            throw new RuntimeException(
                    "No se pudo cargar la configuración de la base de datos: " + CONFIG_PATH,
                    e
            );
        }
    }

    private static void createDefaultConfig() throws IOException {
        Files.createDirectories(CONFIG_PATH.getParent());

        Properties defaults = new Properties();
        defaults.setProperty("db.url", "jdbc:mysql://localhost:3306/spm-db");
        defaults.setProperty("db.user", "root");
        defaults.setProperty("db.password", "change_me");
        defaults.setProperty("db.driver", "com.mysql.cj.jdbc.Driver");

        try (OutputStream out = Files.newOutputStream(CONFIG_PATH)) {
            defaults.store(out, "SPM Database Configuration");
        }
    }

    private static void validate(Properties props) {
        if (props.getProperty("db.url") == null ||
                props.getProperty("db.user") == null ||
                props.getProperty("db.password") == null) {

            throw new RuntimeException(
                    "Configuración DB incompleta en " + CONFIG_PATH
            );
        }
    }

    public static Path getConfigPath() {
        return CONFIG_PATH;
    }
}
