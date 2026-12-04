# Portable RIP-inspired routing demo

H1 starts with one neighbor and a link cost of 2. Four rounds later, the demo knows that H1 can reach H2 at a total cost of 10 through R1. Run it to see where that number comes from.

I built the [original six-node routing lab](https://github.com/arunrajansharma/Routing-Information-Protocol-Using-Bellman-Ford-Algortihm) at Stony Brook with Mininet, MiniNExT, and Quagga. This rewrite keeps the nodes and link costs. One Java command starts the peers in the same JVM and exchanges their messages over TCP loopback, so the original terminal startup sequence is unnecessary.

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

## Follow the code from the output

Start at [RoutingDemo.java](RoutingDemo.java). The first part of `main` gives each node the IDs of the links attached to it. In each round, `exchange` sends what the source node knew at the start of that round. When a full round changes nothing, `shortestPaths` runs Bellman–Ford on the links each node learned. The route table prints the first hop alongside the full cost.

Try comparing the path through R3 with the one through R2. H1 uses R1 as its first hop in both cases. The rest of the path determines whether its total cost is 10 or 18.

## Assumptions and scope

- All nodes run in one JVM. The scheduler advances in logical rounds so the same topology gives repeatable output.
- Each node initially knows its incident links. Advertisements are bit sets of known links, with every node using the same fixed link catalog to decode them.
- Links are bidirectional, static, and have positive costs. The demo models learning routes and does not simulate link withdrawals, packet forwarding, or routing loops caused by failures.
- The exchange is inspired by RIP. RIPv2 advertises destination distances, while this experiment exchanges graph edges. See [RFC 2453](https://www.rfc-editor.org/rfc/rfc2453) for the protocol.

The portable implementation is released under [Apache License 2.0](LICENSE).
