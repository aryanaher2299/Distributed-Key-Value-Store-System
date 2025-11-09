package server;

import java.util.HashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class KeyValue {
  private final HashMap<String, String> keyStorage;
  private final ReentrantReadWriteLock lock;

  public KeyValue() {
    this.keyStorage = new HashMap<>();
    this.lock = new ReentrantReadWriteLock();
  }

  public String retrieveValue(String key) {
    this.lock.readLock().lock();
    try {
      return this.keyStorage.getOrDefault(key, "Key not found");
    } finally {
      this.lock.readLock().unlock();
    }
  }

  public void storeValue(String key, String value) {
    this.lock.writeLock().lock();
    try {
      this.keyStorage.put(key, value);
    } finally {
      this.lock.writeLock().unlock();
    }
  }

  public void removeKey(String key) {
    this.lock.writeLock().lock();
    try {
      this.keyStorage.remove(key);
    } finally {
      this.lock.writeLock().unlock();
    }
  }
}