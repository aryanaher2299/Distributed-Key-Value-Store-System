package client;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.logging.*;

public class ClientLogger {
  private static final Logger LOGGER = Logger.getLogger(ClientLogger.class.getName());

  static {
    try {
      LogManager.getLogManager().readConfiguration(new FileInputStream("src/logging.properties"));
      FileHandler fileHandler = new FileHandler("src/client/client.log", true);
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

  public static void error(String message, Exception e) {
    log(Level.SEVERE, message);
  }
}