package com.final_app.tools;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;

public class AppFileHelper {

  private static final String APP_DIR = ".lingualeap";

  /**
   * Returns a File object inside the user's app data folder.
   * Automatically creates the directory if it doesn't exist.
   *
   * Example: getAppFile("audio", "input.mp3")
   * -> ~/.lingualeap/audio/input.mp3
   */
  public static File getAppFile(String subDir, String fileName) {
    String userHome = System.getProperty("user.home");
    Path baseDir = Paths.get(userHome, APP_DIR);

    // Add optional subdirectory (e.g. "audio")
    Path targetDir = (subDir == null || subDir.isBlank())
        ? baseDir
        : baseDir.resolve(subDir);

    try {
      Files.createDirectories(targetDir); // Ensure folder exists
    } catch (IOException e) {
      throw new RuntimeException("Failed to create directory: " + targetDir, e);
    }

    return targetDir.resolve(fileName).toFile();
  }
}
