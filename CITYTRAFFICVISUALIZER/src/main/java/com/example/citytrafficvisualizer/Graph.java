package com.example.citytrafficvisualizer;

import java.util.*;

class Graph {
    static class Edge {
        int dest;
        int weight;

        Edge(int d, int w) {
            dest = d;
            weight = w;
        }
    }
//for road network
    private final Map<Integer, List<Edge>> adjList = new HashMap<>(); //Integer is node ID , list is of edges
//for node names
    private final Map<Integer, String> nodeNames = new HashMap<>();


    private int nextNodeId = 1;


    //adds newnode
    public int addNode(String name) {
        int id = nextNodeId++;
        adjList.put(id, new ArrayList<>()); //empty list makes it ready for new connections
        nodeNames.put(id, name);
        return id;
    }

    public void addNodeWithId(int id, String name) {
        adjList.putIfAbsent(id, new ArrayList<>());
        nodeNames.put(id, name);
        if (id >= nextNodeId)
            nextNodeId = id + 1;
    }

    public void addEdge(int src, int dest, int weight) {
        if (adjList.containsKey(src) && adjList.containsKey(dest)) {
            adjList.get(src).add(new Edge(dest, weight)); //forward connection from newNode
            adjList.get(dest).add(new Edge(src, weight)); // backward connection to newNode
        }
    }

    public void removeNode(int id) {
        // Remove edges pointing to this node
        for (int u : adjList.keySet()) {
            adjList.get(u).removeIf(e -> e.dest == id);
        }
        // Remove the node itself
        adjList.remove(id);
        nodeNames.remove(id);
    }

    public void removeEdge(int src, int dest) {
        if (adjList.containsKey(src)) {
            adjList.get(src).removeIf(e -> e.dest == dest);
        }
        if (adjList.containsKey(dest)) {
            adjList.get(dest).removeIf(e -> e.dest == src);
        }
    }

    public List<Integer> getShortestPath(int start, int end) {
        Map<Integer, Integer> dist = new HashMap<>();
        Map<Integer, Integer> parent = new HashMap<>();

        //pq ensures that the node with the smallest distance is processed first
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));

        //1: Initialize distances to infinity
        for (int node : adjList.keySet())
            dist.put(node, Integer.MAX_VALUE);
        dist.put(start, 0);
        //offer adds the start node with distance 0 to the priority queue
        pq.offer(new int[]{start, 0});

        //2: search loop
        while (!pq.isEmpty()) {
            int[] curr = pq.poll();// poll used to retrieve and remove the element at the head of the queue
            int u = curr[0];
            int d = curr[1];

            if (d > dist.get(u))
                continue;
            if (u == end)
                break;

            //3 : Relaxation step
            for (Edge edge : adjList.get(u)) {
                int v = edge.dest;
                int newDist = dist.get(u) + edge.weight;
                if (newDist < dist.get(v)) {
                    dist.put(v, newDist);
                    parent.put(v, u);
                    pq.offer(new int[]{v, newDist});
                }
            }
        }

        // Reconstruct Path
        List<Integer> path = new ArrayList<>();
        Integer curr = end;
        if (!parent.containsKey(curr) && start != end)
            return path; // No path found

        while (curr != null) {
            path.add(0, curr);
            curr = parent.get(curr);
        }
        return path;
    }

    public List<Integer> bfs(int start) {
        List<Integer> result = new ArrayList<>();
        Set<Integer> visited = new HashSet<>();// to track visited nodes
        Queue<Integer> queue = new LinkedList<>();

        queue.offer(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            int node = queue.poll();
            result.add(node);

            for (Edge edge : adjList.get(node)) {
                if (!visited.contains(edge.dest)) {
                    visited.add(edge.dest);
                    queue.offer(edge.dest);
                }
            }
        }
        return result;
    }

    public List<Integer> dfs(int start) {
        List<Integer> result = new ArrayList<>();
        Set<Integer> visited = new HashSet<>();
        dfsHelper(start, visited, result);
        return result;
    }

    private void dfsHelper(int node, Set<Integer> visited, List<Integer> result) {
        visited.add(node);
        result.add(node);
        for (Edge edge : adjList.get(node)) {
            if (!visited.contains(edge.dest)) {
                dfsHelper(edge.dest, visited, result);
            }
        }
    }

    // PRIM'S MST
    public List<String> primMST(int startNode) {
        List<String> mst = new ArrayList<>();
        if (adjList.isEmpty()) return mst;

        if (!adjList.containsKey(startNode)) {
            if (adjList.keySet().isEmpty())
                return mst;
            startNode = adjList.keySet().iterator().next();
        }

        Set<Integer> visited = new HashSet<>();
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[2]));

        visited.add(startNode);

        if (adjList.containsKey(startNode)) {
            for (Edge edge : adjList.get(startNode)) {
                pq.offer(new int[]{startNode, edge.dest, edge.weight});
            }
        }

        while (!pq.isEmpty()) {
            int[] edge = pq.poll();
            int u = edge[0];
            int v = edge[1];
            int w = edge[2];

            if (visited.contains(v))
                continue;

            visited.add(v);
            mst.add(nodeNames.get(u) + " -> " + nodeNames.get(v) + " (Weight: " + w + ")");

            if (adjList.containsKey(v)) {
                for (Edge e : adjList.get(v)) {
                    if (!visited.contains(e.dest)) {
                        pq.offer(new int[]{v, e.dest, e.weight});
                    }
                }
            }
        }
        return mst;
    }

    public List<String> primMST() {
        if (adjList.isEmpty())
            return new ArrayList<>();
        return primMST(adjList.keySet().iterator().next());
    }

    static class UnionFind {
        int[] parent, rank;

        UnionFind(int n) {
            parent = new int[n];
            rank = new int[n];
            for (int i = 0; i < n; i++) parent[i] = i;
        }

        int find(int x) {
            if (parent[x] != x) parent[x] = find(parent[x]);
            return parent[x];
        }

        boolean union(int x, int y) {
            int px = find(x), py = find(y);
            if (px == py) return false;
            if (rank[px] < rank[py]) parent[px] = py;
            else if (rank[px] > rank[py]) parent[py] = px;
            else {
                parent[py] = px;
                rank[px]++;
            }
            return true;
        }
    }

    public List<String> kruskalMST() {
        List<String> mst = new ArrayList<>();
        if (adjList.isEmpty()) return mst;

        List<int[]> edges = new ArrayList<>();
        int maxId = 0;

        for (int u : adjList.keySet()) {
            if (u > maxId) maxId = u;
            for (Edge e : adjList.get(u)) {
                if (u < e.dest) edges.add(new int[]{u, e.dest, e.weight});
            }
        }

        edges.sort(Comparator.comparingInt(a -> a[2]));

        UnionFind uf = new UnionFind(maxId + 1);

        for (int[] edge : edges) {
            if (uf.union(edge[0], edge[1])) {
                mst.add(nodeNames.get(edge[0]) + " -> " + nodeNames.get(edge[1]) + " (Weight: " + edge[2] + ")");
            }
        }
        return mst;
    }


    public Map<Integer, List<Edge>> getAdjList() {
        return adjList; }
    public Map<Integer, String> getNodeNames() {
        return nodeNames; }

}
