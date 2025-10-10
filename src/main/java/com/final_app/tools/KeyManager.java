package com.final_app.tools;

import com.final_app.changelisteners.LanguageChangeListener;
import com.final_app.db.dao.KeysDAO;
import com.final_app.db.dao.TranslationDAO;
import com.final_app.globals.GlobalKey;
import com.final_app.globals.TKey;
import com.final_app.models.Language;
import io.github.cdimascio.dotenv.Dotenv;
import javafx.beans.property.StringProperty;

import javax.sql.DataSource;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.io.IOException;
import java.io.FileReader;

public class KeyManager {
  private static volatile KeyManager instance;

  private final String ENV_FILE_NAME = ".env";

  private final KeysDAO dao;
  private Map<String, String> keys = new HashMap<>();

  private enum Mode {
    DB,
    ENV
  }

  private static Mode mode = Mode.DB;

  private KeyManager(DataSource ds) throws Exception {
    this.dao = new KeysDAO(ds);
    keys = new HashMap<>();
    loadKeys();
  }

  /**
   * Initialize the singleton with a DataSource
   */
  public static synchronized void init(DataSource ds) throws Exception {
    if (instance == null) {
      instance = new KeyManager(ds);
    }
  }

  /**
   * Return the instance of the KeyManager
   */

  public static KeyManager get() {
    if (instance == null) {
      throw new IllegalStateException("KeyManager not initialized. Call init() first.");
    }
    return instance;
  }

  private void loadKeys() {
    try {
      File env = new File(ENV_FILE_NAME);
      if (env.exists() && !env.isDirectory()) {
        mode = Mode.ENV;
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        for (GlobalKey k : GlobalKey.values()) {
          String key = dotenv.get(k.getValue());
          if (key != null) {
            keys.put(k.getValue(), key);
          }
        }
      } else {
        mode = Mode.DB;
        keys = dao.loadKeys();
        // System.out.println("Keys: " + keys);
      }
    } catch (Exception e) {
      System.err.println("An error occurred while loading the API key: " + e.getMessage());
    }
  }

  public Optional<String> loadKey(GlobalKey key) {
    try {
      // System.out.println("onloadkey: " + keys);
      if (keys.containsKey(key.name())) {
        return Optional.ofNullable(keys.get(key.name()));
      } else {
        return Optional.empty();
      }
    } catch (Exception e) {
      System.err.println("An error occurred while loading the key: " + e.getMessage());
      return Optional.empty();
    }
  }

  public boolean saveKey(GlobalKey key, String value) {
    if (key == null || value == null || value.trim().isEmpty()) {
      System.err.println("Cannot save an empty API key.");
      return false;
    }
    try {
      if (mode == Mode.ENV) {
        // List<String> lines = new ArrayList<>();
        // boolean keyFound = false;
        // String newEntry = key.getValue() + "=" + value;
        // try (BufferedReader reader = new BufferedReader(new FileReader(new
        // File(ENV_FILE_NAME)))) {
        // String line;
        // while ((line = reader.readLine()) != null) {
        // // Step 2: Check if the current line is the one we want to update
        // if (line.trim().startsWith(key.getValue() + "=")) {
        // lines.add(newEntry); // Add the updated key
        // keyFound = true;
        // } else {
        // lines.add(line); // Keep the existing line
        // }
        // }
        // loadKeys();
        // } catch (IOException e) {
        // System.err.println("Error reading .env file for update: " + e.getMessage());
        // return false;
        // }
        // return true;
        return false;

      } else {
        dao.addOrUpdateGlobalKey(key, value);
        loadKeys();
        return true;
      }
    } catch (Exception e) {
      System.err.println("Error saving key: " + e.getMessage());
      return false;
    }
  }
}
