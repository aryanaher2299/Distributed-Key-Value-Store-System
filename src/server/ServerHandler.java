package server;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;

public class ServerHandler implements AbstractHandler {
  private final KeyValueSynchronizer synchronizer;
  private final ThreadPoolExecutor executor;
  private final Learner learner;
  private final Proposer proposer;

  public ServerHandler(List<AbstractHandler> remoteReplicas) {
    int acceptorCount = 5;
    this.executor = (ThreadPoolExecutor) Executors.newFixedThreadPool(acceptorCount);
    this.synchronizer = new KeyValueSynchronizer();

    List<Acceptor> acceptorList = initAcceptors(acceptorCount);
    this.learner = new Learner(synchronizer, remoteReplicas);
    this.proposer = new Proposer(acceptorList, learner);

    this.executor.execute(proposer);
  }

  private List<Acceptor> initAcceptors(int count) {
    List<Acceptor> acceptors = new ArrayList<>();
    for (int i = 0; i < count; i++) {
      Acceptor acceptor = new Acceptor();
      acceptors.add(acceptor);
      this.executor.execute(acceptor);
      this.synchronizer.addKeyValueStore(new KeyValue());
    }
    return acceptors;
  }

  @Override
  public synchronized String put(String key, String value) throws RemoteException {
    Proposal proposal = new Proposal(key, value, proposer.getNextProposalNumber());
    boolean consensusReached = proposer.propose(proposal);
    if (consensusReached) {
      return learner.retrieveValue(key);
    }
    return "Consensus not reached";
  }

  @Override
  public synchronized String get(String key) throws RemoteException {
    return learner.retrieveValue(key);
  }

  @Override
  public synchronized String delete(String key) throws RemoteException {
    Proposal proposal = new Proposal(key, null, proposer.getNextProposalNumber());
    String value = learner.retrieveValue(key);
    boolean consensusReached = proposer.propose(proposal);
    if (consensusReached) {
      return value;
    }
    return "Cannot delete key";
  }
}