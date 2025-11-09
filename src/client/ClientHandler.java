package client;

import java.io.IOException;

import server.AbstractHandler;

public class ClientHandler implements AbstractClient {

  public ClientHandler() {}

  @Override
  public String executeCommand(String command, AbstractHandler remoteServer) throws IOException {
    String tokens[] = command.split(" ");
    String operation = tokens[0];
    String key = tokens[1];
    String value = tokens.length > 2 ? tokens[2] : null;
    switch (operation.toUpperCase()) {
      case "PUT":
        remoteServer.put(key, value);
        return "PUT operation successful";
      case "GET":
        return remoteServer.get(key);
      case "DELETE":
        remoteServer.delete(key);
        return "DELETE operation successful";
    }
    return "";
  }
}