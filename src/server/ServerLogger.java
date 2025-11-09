package server;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.logging.*;

public class ServerLogger {
  private static final Logger LOGGER = Logger.getLogger(ServerLogger.class.getName());

  static {
    try {
      LogManager.getLogManager().readConfiguration(new FileInputStream("src/logging.properties"));
      FileHandler fileHandler = new FileHandler("src/server/server.log", true);
      fileHandler.setFormatter(new SimpleFormatter());
      LOGGER.addHandler(fileHandler);
      LOGGER.setUseParentHandlers(false);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  public static void log(Level level, String message) {
    LOGGER.log(level, message);
  }

  public static void log(Level level, String message, Throwable thrown) {
    LOGGER.log(level, message, thrown);
  }

  public static void info(String message) {
    log(Level.INFO, message);
  }

  public static void warning(String message) {
    log(Level.WARNING, message);
  }

  public static void error(String message) {
    log(Level.SEVERE, message);
  }

  public static void error(String message, Throwable thrown) {
    log(Level.SEVERE, message, thrown);
  }
}