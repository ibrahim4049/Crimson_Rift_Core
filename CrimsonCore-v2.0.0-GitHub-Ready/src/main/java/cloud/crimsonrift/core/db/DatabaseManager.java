package cloud.crimsonrift.core.db;

import cloud.crimsonrift.core.CrimsonCore;

import java.io.File;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class DatabaseManager {
    public record RankRecord(UUID uuid, String name, String rankId, String previousRank, long expiresAt) {
        public boolean isTemp() { return expiresAt > 0; }
        public boolean isExpired(long now) { return expiresAt > 0 && now >= expiresAt; }
    }

    public record AuditEntry(String action, String rankId, String actor, String duration, long createdAt) {}

    private final CrimsonCore plugin;
    private Connection connection;

    public DatabaseManager(CrimsonCore plugin) {
        this.plugin = plugin;
        connect();
    }

    private synchronized void connect() {
        try {
            if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
            String fileName = plugin.getConfig().getString("database.file", "data.db");
            File dbFile = new File(plugin.getDataFolder(), fileName);
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile.getAbsolutePath());
            initSchema();
            plugin.getLogger().info("Connected to SQLite database: " + dbFile.getName());
        } catch (Exception e) {
            plugin.getLogger().severe("SQLite initialization failed: " + e.getMessage());
        }
    }

    private void initSchema() throws SQLException {
        try (Statement st = connection.createStatement()) {
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS player_ranks (
                    uuid TEXT PRIMARY KEY,
                    name TEXT,
                    rank_id TEXT NOT NULL,
                    previous_rank TEXT,
                    expires_at INTEGER NOT NULL DEFAULT -1
                );
            """);
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS rank_audit_log (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    player_uuid TEXT NOT NULL,
                    player_name TEXT,
                    action TEXT NOT NULL,
                    rank_id TEXT NOT NULL,
                    actor TEXT NOT NULL,
                    duration TEXT,
                    created_at INTEGER NOT NULL
                );
            """);
        }
    }

    public synchronized RankRecord getRankRecord(UUID uuid) {
        String sql = "SELECT uuid, name, rank_id, previous_rank, expires_at FROM player_ranks WHERE uuid = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, uuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new RankRecord(
                            UUID.fromString(rs.getString("uuid")),
                            rs.getString("name"),
                            rs.getString("rank_id"),
                            rs.getString("previous_rank"),
                            rs.getLong("expires_at")
                    );
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("getRankRecord error: " + e.getMessage());
        }
        return null;
    }

    public synchronized void setRank(UUID uuid, String name, String rankId, String previousRank, long expiresAt) {
        String sql = """
            INSERT INTO player_ranks (uuid, name, rank_id, previous_rank, expires_at)
            VALUES (?, ?, ?, ?, ?)
            ON CONFLICT(uuid) DO UPDATE SET
                name = excluded.name,
                rank_id = excluded.rank_id,
                previous_rank = excluded.previous_rank,
                expires_at = excluded.expires_at;
        """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, uuid.toString());
            ps.setString(2, name);
            ps.setString(3, rankId.toLowerCase());
            ps.setString(4, previousRank);
            ps.setLong(5, expiresAt);
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("setRank error: " + e.getMessage());
        }
    }

    public synchronized List<RankRecord> getExpiredTempRanks(long now) {
        List<RankRecord> list = new ArrayList<>();
        String sql = "SELECT uuid, name, rank_id, previous_rank, expires_at FROM player_ranks WHERE expires_at > 0 AND expires_at <= ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, now);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new RankRecord(
                            UUID.fromString(rs.getString("uuid")),
                            rs.getString("name"),
                            rs.getString("rank_id"),
                            rs.getString("previous_rank"),
                            rs.getLong("expires_at")
                    ));
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("getExpiredTempRanks error: " + e.getMessage());
        }
        return list;
    }

    public synchronized void logAudit(UUID uuid, String name, String action, String rankId, String actor, String duration) {
        String sql = "INSERT INTO rank_audit_log (player_uuid, player_name, action, rank_id, actor, duration, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, uuid.toString());
            ps.setString(2, name);
            ps.setString(3, action);
            ps.setString(4, rankId);
            ps.setString(5, actor);
            ps.setString(6, duration == null ? "-" : duration);
            ps.setLong(7, System.currentTimeMillis());
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().warning("logAudit error: " + e.getMessage());
        }
    }

    public synchronized List<AuditEntry> getRecentHistory(UUID uuid, int limit) {
        List<AuditEntry> list = new ArrayList<>();
        String sql = "SELECT action, rank_id, actor, duration, created_at FROM rank_audit_log WHERE player_uuid = ? ORDER BY id DESC LIMIT ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, uuid.toString());
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new AuditEntry(
                            rs.getString("action"),
                            rs.getString("rank_id"),
                            rs.getString("actor"),
                            rs.getString("duration"),
                            rs.getLong("created_at")
                    ));
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().warning("getRecentHistory error: " + e.getMessage());
        }
        return list;
    }

    public synchronized int getTotalTrackedPlayers() {
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM player_ranks")) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException ignored) {}
        return 0;
    }

    public synchronized void close() {
        try {
            if (connection != null && !connection.isClosed()) connection.close();
        } catch (SQLException ignored) {}
    }
}
