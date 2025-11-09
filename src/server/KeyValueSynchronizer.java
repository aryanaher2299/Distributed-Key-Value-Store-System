package server;

import java.util.ArrayList;
import java.util.List;

public class KeyValueSynchronizer {
  private final List<KeyValue> replicas;

  public KeyValueSynchronizer() {
    this.replicas = new ArrayList<>();
  }

  public void addKeyValueStore(KeyValue replica) {
    this.replicas.add(replica);
  }

  public String retrieveValue(String key) {
    for (KeyValue replica : replicas) {
      String value = replica.retrieveValue(key);
      if (!value.equals("Key not found")) {
        return value;
      }
    }
    return "Key not found";
  }

  public void storeValue(String key, String value) {
    for (KeyValue replica : replicas) {
      replica.storeValue(key, value);
    }
  }

  public void removeKey(String key) {
    for (KeyValue replica : replicas) {
      replica.removeKey(key);
    }
  }
}