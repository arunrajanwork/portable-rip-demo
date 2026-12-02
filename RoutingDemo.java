/*
 * Copyright 2026 Arun Rajan
 * SPDX-License-Identifier: Apache-2.0
 */

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RoutingDemo {
    private static final int TIMEOUT_MS = 2_000;
    private static final int UNREACHABLE = Integer.MAX_VALUE;
    private static final List<String> NODES = List.of("H1", "H2", "R1", "R2", "R3", "R4");
    private static final List<Link> LINKS = List.of(
            new Link(0, 2, 2), new Link(2, 3, 10), new Link(2, 4, 1),
            new Link(3, 5, 4), new Link(4, 5, 5), new Link(5, 1, 2));

    private record Link(int left, int right, int cost) {}
    private record Routes(int[] costs, int[] nextHops) {}

    public static void main(String[] args) throws IOException {
        int[] known = new int[NODES.size()];
        for (int i = 0; i < LINKS.size(); i++) {
            Link link = LINKS.get(i);
            known[link.left()] |= 1 << i;
            known[link.right()] |= 1 << i;
        }

        List<ServerSocket> listeners = new ArrayList<>();
        try {
            for (String node : NODES) {
                ServerSocket listener = new ServerSocket(0, 1, InetAddress.getLoopbackAddress());
                listeners.add(listener);
                listener.setSoTimeout(TIMEOUT_MS);
            }

            int round = 1;
            while (true) {
                // Every advertisement uses the sender's view at the start of this round.
                int[] next = known.clone();
                for (Link link : LINKS) {
                    next[link.right()] |= exchange(listeners.get(link.right()), known[link.left()]);
                    next[link.left()] |= exchange(listeners.get(link.left()), known[link.right()]);
                }
                if (Arrays.equals(next, known)) {
                    System.out.printf("Converged at round %d (no changes)%n", round);
                    break;
                }
                System.out.printf("Round %d: topology knowledge expanded%n", round);
                known = next;
                round++;
            }
        } finally {
            for (ServerSocket listener : listeners) {
                listener.close();
            }
        }

        for (int source = 0; source < NODES.size(); source++) {
            Routes routes = shortestPaths(source, known[source]);
            for (int destination = 0; destination < NODES.size(); destination++) {
                if (source != destination && routes.costs()[destination] != UNREACHABLE) {
                    System.out.printf("%s -> %s: cost %d, next hop %s%n",
                            NODES.get(source), NODES.get(destination), routes.costs()[destination],
                            NODES.get(routes.nextHops()[destination]));
                }
            }
        }
    }

    private static int exchange(ServerSocket listener, int known) throws IOException {
        try (Socket sender = new Socket()) {
            sender.connect(new InetSocketAddress(listener.getInetAddress(), listener.getLocalPort()), TIMEOUT_MS);
            try (Socket receiver = listener.accept()) {
                receiver.setSoTimeout(TIMEOUT_MS);
                DataOutputStream output = new DataOutputStream(sender.getOutputStream());
                output.writeInt(known);
                output.flush();
                return new DataInputStream(receiver.getInputStream()).readInt();
            }
        }
    }

    private static Routes shortestPaths(int source, int known) {
        int[] costs = new int[NODES.size()];
        int[] nextHops = new int[NODES.size()];
        Arrays.fill(costs, UNREACHABLE);
        Arrays.fill(nextHops, -1);
        costs[source] = 0;

        for (int pass = 1; pass < NODES.size(); pass++) {
            for (int i = 0; i < LINKS.size(); i++) {
                if ((known & (1 << i)) != 0) {
                    Link link = LINKS.get(i);
                    relax(source, link.left(), link.right(), link.cost(), costs, nextHops);
                    relax(source, link.right(), link.left(), link.cost(), costs, nextHops);
                }
            }
        }
        return new Routes(costs, nextHops);
    }

    private static void relax(int source, int from, int to, int weight, int[] costs, int[] nextHops) {
        if (costs[from] != UNREACHABLE && costs[from] + weight < costs[to]) {
            costs[to] = costs[from] + weight;
            nextHops[to] = from == source ? to : nextHops[from];
        }
    }
}
