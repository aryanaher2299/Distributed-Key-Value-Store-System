package client;

import java.io.IOException;

import server.AbstractHandler;

/**
 * AbstractClient interface
 * <p>
 * This interface defines the methods that a client should implement.
 */
public interface AbstractClient {

  /**
   * Method to execute a command on the server.
   *
   * @param command the command to execute
   * @param remoteServer the server handler
   * @return the response from the server
   * @throws IOException if an I/O error occurs
   */
  String executeCommand(String command, AbstractHandler remoteServer) throws IOException;
}