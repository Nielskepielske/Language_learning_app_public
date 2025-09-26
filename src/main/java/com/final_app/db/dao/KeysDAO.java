package com.final_app.db.dao;

import com.final_app.globals.GlobalKey;
import com.final_app.models.Language;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;

/**
 * DAO for loading and updating translations in an H2 database.
 */
public class KeysDAO {
  private final DataSource dataSource;
  private static final String SQL_LOAD = "SELECT * FROM keys";
  private static final String SQL_LOAD_KEY = "SELECT * FROM keys WHERE key_name = ?";
  private static final String SQL_UPSERT = "MERGE INTO keys (key_name, key_value) KEY(key_name) VALUES (?, ?);";

  public KeysDAO(DataSource dataSource) {
    this.dataSource = dataSource;
  }

  /**
   * Load all translations for the given language.
   */
  public Map<String, String> loadKeys() throws Exception {
    Map<String, String> map = new HashMap<>();
    try (Connection conn = dataSource.getConnection();
        PreparedStatement ps = conn.prepareStatement(SQL_LOAD)) {
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          map.put(rs.getString("key_name"), rs.getString("key_value"));
        }
      }
    }
    return map;
  }

  /**
   * Add or update a single translation.
   */
  public void addOrUpdateGlobalKey(GlobalKey key, String value) throws Exception {
    try (Connection conn = dataSource.getConnection();
        PreparedStatement ps = conn.prepareStatement(SQL_UPSERT)) {
      ps.setString(1, key.name());
      ps.setString(2, value);
      ps.executeUpdate();
    }
  }
}
