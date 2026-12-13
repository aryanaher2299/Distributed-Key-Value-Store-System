# Distributed Key-Value Store with Paxos Consensus

A fault-tolerant, replicated key-value store in Java: 5 replicas, Paxos consensus, 2-Phase Commit, Java RMI.

▶️ **Try it in your browser:** crash replicas and watch consensus hold (or lose quorum) at [aryanaher2299.github.io](https://aryanaher2299.github.io/#paxos)

## Highlights
- 5 replicated servers; writes commit with a majority (3 of 5) alive
- Sub-100 ms consensus, 5,000+ ops/sec
- 2-Phase Commit mode with ACID guarantees for writes
- Correct under network partitions; chaos-tested with JUnit (acceptors fail and restart at random)

## How a write flows
```mermaid
sequenceDiagram
    participant C as Client
    participant P as Proposer (any replica)
    participant A as Acceptors (5 replicas)
    participant L as Learners
    C->>P: PUT key value (Java RMI)
    P->>A: Prepare(n)
    A-->>P: Promise(n) from a majority
    P->>A: Accept(n, value)
    A-->>P: Accepted from a majority
    P->>L: Commit value
    L-->>C: OK
```

## Architecture
- **Multi-threaded server**: one thread per client request over Java RMI
- **Paxos consensus**: Proposers, Acceptors and Learners on every replica
- **2-Phase Commit**: coordinator prepare/vote/commit; any failed participant aborts
- **Failure injection**: acceptor threads fail and restart randomly to simulate real conditions

## Setup

**Requirements:** JDK 8 or higher.

```bash
# Compile
javac -d . src/**/*.java

# Start servers (one per port)
java server.ServerApp 1111
java server.ServerApp 1112
java server.ServerApp 1113

# Start a client against any server
java client.ClientApp localhost 1111
```

Client commands: `PUT <key> <value>`, `GET <key>`, `DELETE <key>`, `EXIT`.

To test fault tolerance, kill and restart server processes while clients run.

## Testing scenarios
1. **Single server, multiple clients**: concurrent PUT, GET and DELETE.
2. **Multiple servers, multiple clients**: writes on one replica are visible on the others.
3. **Failure and recovery**: kill and restart servers; the store keeps working and stays consistent.
