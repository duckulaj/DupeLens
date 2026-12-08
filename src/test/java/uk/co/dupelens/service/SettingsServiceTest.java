package uk.co.dupelens.service;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.SingleConnectionDataSource;
import uk.co.dupelens.model.AppSettings;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SettingsServiceTest {
    @Test
    void upgradesPreviousAiDefaultOnceAndPreservesSubsequentUserChoice() {
        var dataSource = new SingleConnectionDataSource("jdbc:sqlite::memory:", true);
        try {
            JdbcTemplate jdbc = new JdbcTemplate(dataSource);
            jdbc.execute("CREATE TABLE app_setting (setting_key TEXT PRIMARY KEY, setting_value TEXT NOT NULL)");
            jdbc.update("INSERT INTO app_setting(setting_key, setting_value) VALUES(?, ?)", "ai.model", "gemma3:4b");
            SettingsService settings = new SettingsService(jdbc);

            assertEquals("qwen3.8:latest", settings.get().aiModel());

            settings.save(new AppSettings(
                    8, 10, 0.03, "http://127.0.0.1:11434", "gemma3:4b", "", "", 1, 0, "PREFERRED"));

            assertEquals("gemma3:4b", settings.get().aiModel());
        } finally {
            dataSource.destroy();
        }
    }

    @Test
    void doesNotWriteDefaultsAgainAfterInitialization() {
        var dataSource = new SingleConnectionDataSource("jdbc:sqlite::memory:", true);
        try {
            JdbcTemplate jdbc = new JdbcTemplate(dataSource);
            jdbc.execute("CREATE TABLE app_setting (setting_key TEXT PRIMARY KEY, setting_value TEXT NOT NULL)");
            SettingsService settings = new SettingsService(jdbc);

            settings.get();
            jdbc.execute("""
                    CREATE TRIGGER reject_setting_writes BEFORE INSERT ON app_setting
                    BEGIN SELECT RAISE(ABORT, 'unexpected settings write'); END
                    """);

            assertEquals("qwen3.8:latest", settings.get().aiModel());
        } finally {
            dataSource.destroy();
        }
    }

    @Test
    void persistsScanRootsAndRemovesBlankAndDuplicateEntries() {
        var dataSource = new SingleConnectionDataSource("jdbc:sqlite::memory:", true);
        try {
            JdbcTemplate jdbc = new JdbcTemplate(dataSource);
            jdbc.execute("CREATE TABLE app_setting (setting_key TEXT PRIMARY KEY, setting_value TEXT NOT NULL)");
            SettingsService settings = new SettingsService(jdbc);

            settings.saveScanRoots(List.of("/photos", "", "/videos", "/photos"));

            assertEquals(List.of("/photos", "/videos"), settings.getScanRoots());
        } finally {
            dataSource.destroy();
        }
    }
}
