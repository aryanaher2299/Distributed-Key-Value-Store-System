package server;

import java.util.List;
import java.util.Random;

class Proposal {
  public final String key;
  public final String value;
  public final int proposalNumber;

  public Proposal(String key, String value, int proposalNumber) {
    this.key = key;
    this.value = value;
    this.proposalNumber = proposalNumber;
  }
}

class Proposer implements Runnable {
  private final List<Acceptor> acceptorList;
  private final Learner learner;
  private int proposalCounter;
  private final Random random;

  public Proposer(List<Acceptor> acceptorList, Learner learner) {
    this.acceptorList = acceptorList;
    this.learner = learner;
    this.random = new Random();
    this.proposalCounter = 0;
  }

  @Override
  public void run() {
    while (true) {
      try {
        Thread.sleep(random.nextInt(10000)); // Simulate proposal generation delay
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        e.printStackTrace();
      }
    }
  }

  public int getNextProposalNumber() {
    return proposalCounter++;
  }

  public boolean propose(Proposal proposal) {
    int promiseCount = 0;
    int majority = acceptorList.size() / 2 + 1;

    for (Acceptor acceptor : acceptorList) {
      if (acceptor.prepareProposal(proposal.proposalNumber)) {
        promiseCount++;
      }
    }

    if (promiseCount < majority) {
      return false; // Consensus not achieved
    }

    int acceptCount = 0;
    for (Acceptor acceptor : acceptorList) {
      if (acceptor.acceptProposal(proposal)) {
        acceptCount++;
      }
    }

    if (acceptCount < majority) {
      return false; // Proposal rejected
    }

    learner.learn(proposal.key, proposal.value);
    return true;
  }
}

class Acceptor implements Runnable {
  private int highestProposalNumber = -1;
  private final Random random = new Random();

  public synchronized boolean prepareProposal(int proposalNumber) {
    if (proposalNumber > highestProposalNumber) {
      highestProposalNumber = proposalNumber;
      return true; // Promise made
    }
    return false;
  }

  public synchronized boolean acceptProposal(Proposal proposal) {
    if (proposal.proposalNumber >= highestProposalNumber) {
      highestProposalNumber = proposal.proposalNumber;
      return true; // Proposal accepted
    }
    return false;
  }

  @Override
  public void run() {
    try {
      Thread.sleep(random.nextInt(10000)); // Simulate delays or failures
      if (random.nextBoolean()) {
        throw new RuntimeException("Acceptor encountered an error");
      }
    } catch (Exception e) {
      ServerLogger.error(e.getMessage(), e);
    }
  }
}

class Learner {
  private final KeyValueSynchronizer synchronizer;
  private final List<AbstractHandler> remoteReplicas;

  public Learner(KeyValueSynchronizer synchronizer, List<AbstractHandler> remoteReplicas) {
    this.synchronizer = synchronizer;
    this.remoteReplicas = remoteReplicas;
  }

  public synchronized void learn(String key, String value) {
    // Update local store
    if (value == null) {
      synchronizer.removeKey(key);
      ServerLogger.info("Key deleted locally: " + key);
    } else {
      synchronizer.storeValue(key, value);
      ServerLogger.info("Key updated locally: " + key + " -> " + value);
    }

    // Propagate updates to all replicas
    for (AbstractHandler replica : remoteReplicas) {
      try {
        if (value == null) {
          replica.delete(key); // Notify deletion
          ServerLogger.info("Key deleted on replica: " + key);
        } else {
          replica.put(key, value); // Notify update
          ServerLogger.info("Key updated on replica: " + key + " -> " + value);
        }
      } catch (Exception e) {
        ServerLogger.error("Failed to propagate update to replica for key: " + key, e);
      }
    }
  }

  public String retrieveValue(String key) {
    // Try local store first
    String value = synchronizer.retrieveValue(key);
    if (value != null) {
      ServerLogger.info("Value retrieved locally for key: " + key + " -> " + value);
      return value;
    }

    // Query all remote replicas
    for (AbstractHandler replica : remoteReplicas) {
      try {
        value = replica.get(key);
        if (value != null) {
          ServerLogger.info("Value retrieved from remote replica for key: " + key + " -> " + value);
          return value;
        }
      } catch (Exception e) {
        ServerLogger.error("Failed to retrieve value from replica for key: " + key, e);
      }
    }

    ServerLogger.info("Key not found: " + key);
    return "Key not found";
  }
}


