package server;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

public class ServerApp {

  public static void main(String[] args) {
    int port = args.length > 0 ? Integer.parseInt(args[0]) : 1111;
    List<AbstractHandler> remoteReplicas = new ArrayList<>();

    try {
      // Create an instance of the server handler with remote replicas
      ServerHandler handler = new ServerHandler(remoteReplicas);

      // Export the object for RMI
      AbstractHandler exportedHandler = (AbstractHandler) UnicastRemoteObject.exportObject(handler, port);

      // Bind to the registry
      Registry registry = LocateRegistry.createRegistry(port);
      registry.bind("KeyValueStore-" + port, exportedHandler);

      // Connect to other servers
      for (int i = 1111; i <= 1115; i++) {
        if (i != port) {
          try {
            Registry otherRegistry = LocateRegistry.getRegistry("localhost", i);
            AbstractHandler otherHandler = (AbstractHandler) otherRegistry.lookup("KeyValueStore-" + i);
            remoteReplicas.add(otherHandler);
            System.out.println("Connected to replica on port " + i);
          } catch (Exception e) {
            //System.err.println("Could not connect to replica on port " + i + ": " + e.getMessage());
          }
        }
      }

      // Add a console output to confirm the server is running
      System.out.println("Server connected and listening on port " + port);
    } catch (Exception e) {
      System.err.println("Server failed to start: " + e.getMessage());
      e.printStackTrace();
    }
  }
}