# Distributed Key-Value Store with Paxos Consensus

A fault-tolerant, replicated key-value store implementation using Java RMI, 
2-Phase Commit, and Paxos consensus algorithm.

## Overview

This project implements a distributed key-value store across 5 replicated servers 
with fault tolerance through Paxos consensus. The system handles concurrent 
PUT/GET/DELETE operations from multiple clients while maintaining consistency 
across replicas even when acceptor threads randomly fail.

## Architecture

- **Multi-threaded Server**: Handles concurrent client requests using Java RMI
- **2-Phase Commit**: Ensures consistency across replicas for write operations
- **Paxos Consensus**: Achieves fault-tolerant consensus with Proposers, Acceptors, 
  and Learners
- **Random Failures**: Acceptor threads fail and restart randomly to simulate 
  real-world conditions


# Setup Instructions

### Requirements:

	•	Java Development Kit (JDK) 8 or higher.
	•	A terminal for running Java programs.

## Steps to Compile and Run

	1.	Compile the Code:
	•	Open a terminal and navigate to the project directory.
	•	Compile all .java files:
        javac -d . src/**/*.java

	2.	Start the Servers:
	•	Start multiple server instances, each on a different port.
	•	Example:
        java server.ServerApp 1111
        java server.ServerApp 1112
        java server.ServerApp 1113

	3.	Start the Clients:
	•	Start one or more client instances and connect to the desired server.
	•	Example:
        java client.ClientApp localhost 1111
        java client.ClientApp localhost 1112

	4.	Perform Operations:
	•	Use the client console to send commands:
        PUT <key> <value>
        GET <key>
        DELETE <key>
        EXIT

    5.	Simulate Server Failures:
    •	Manually kill and restart server processes to test fault tolerance.

## Testing Scenarios

	1.	Single Server, Multiple Clients:
	•	Connect multiple clients to a single server.
	•	Test PUT, GET, and DELETE operations concurrently.
	2.	Multiple Servers, Multiple Clients:
	•	Connect clients to different servers.
	•	Perform operations and check if changes propagate across replicas.
	3.	Failure and Recovery:
	•	Randomly kill and restart servers.
	•	Ensure the system continues functioning and maintains consistency.

