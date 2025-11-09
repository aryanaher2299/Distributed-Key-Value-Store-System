package client;

import java.io.IOException;
import java.util.Scanner;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import server.AbstractHandler;

public class ClientApp {
  public static void main(String[] args) {
    String serverHost = args.length > 0 ? args[0] : "localhost";
    int port = args.length > 1 ? Integer.parseInt(args[1]) : 1111;

    try {
      AbstractClient clientHandler = new ClientHandler();
      Registry registry = LocateRegistry.getRegistry(serverHost, port);
      AbstractHandler serverHandler = (AbstractHandler) registry.lookup("KeyValueStore-" + port);

      System.out.println("Client connected to server: " + serverHost + " on port: " + port);
      System.out.println("Please Enter the commands in the following format:");
      System.out.println("PUT <key> <value>");
      System.out.println("GET <key>");
      System.out.println("DELETE <key>");
      System.out.println("EXIT");
      Scanner sc = new Scanner(System.in);
      while (true) {
        String command = sc.nextLine();
        String response = clientHandler.executeCommand(command, serverHandler);
        System.out.println(response);
      }
    } catch (Exception e) {
      System.err.println("Client failed to connect: " + e.getMessage());
      e.printStackTrace();
    }
  }
}