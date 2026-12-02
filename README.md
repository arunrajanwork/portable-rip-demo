# Portable RIP-inspired routing demo

This project revisits [Arun Rajan's original Stony Brook routing experiment](https://github.com/arunrajansharma/Routing-Information-Protocol-Using-Bellman-Ford-Algortihm). The original repository preserves the Java implementation, Mininet/MiniNExT and Quagga setup, topology files, and sample outputs.

This Java 17 rewrite keeps the original six nodes, link costs, and core experiment: neighbors exchange known graph edges and each node computes shortest paths with Bellman–Ford. A single command now runs the entire demo and exits after convergence. It uses TCP on loopback with automatically assigned ports.

For a walkthrough of the topology, convergence rounds, and next hops, read [How Routers Learn Paths from Their Neighbors](https://www.learnwitharunrajan.com/blog/how-routers-learn-paths-from-their-neighbors).

## Requirements

- JDK 17 or newer with `java` on your PATH
- Git to clone the repository
- A local environment that permits loopback TCP sockets

The demo uses the Java standard library. No build tool, third-party packages, network emulator, or administrator privileges are required.

## Run

```sh
git clone https://github.com/arunrajanwork/portable-rip-demo.git
cd portable-rip-demo
java --source 17 RoutingDemo.java
```

The program prints each exchange round and the final route table. Check for these lines:

```text
Converged at round 4 (no changes)
H1 -> H2: cost 10, next hop R1
H2 -> H1: cost 10, next hop R4
```

The shortest path from H1 to H2 goes through R1, R3, and R4. The costs are 2 + 1 + 5 + 2.

## Assumptions and scope

- All nodes run in one JVM. The scheduler advances in logical rounds so the same topology gives repeatable output.
- Each node initially knows its incident links. Advertisements are bit sets of known links, with every node using the same fixed link catalog to decode them.
- Links are bidirectional, static, and have positive costs. The demo models learning routes and does not simulate link withdrawals, packet forwarding, or routing loops caused by failures.
- The exchange is inspired by RIP. RIPv2 advertises destination distances, while this experiment exchanges graph edges. See [RFC 2453](https://www.rfc-editor.org/rfc/rfc2453) for the protocol.

The portable implementation is released under [Apache License 2.0](LICENSE).
