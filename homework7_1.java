import java.util.*;

public class homework7_1 {
    private static final int INF=Integer.MAX_VALUE;
    private static class Vertex {
        final String name;                          // 顶点名，如 "A"
        final int index;                            // 下标
        final List<Edge> adj = new ArrayList<>();   // 邻接表
        int dist = INF;                             // 当前最短路径长度
        Vertex prev;                                // 最短路径上的前驱
        boolean known;                              // 是否已确定
        Vertex(String name, int index) {
            this.name = name;
            this.index = index;
        }
        public String toString() {
            return name;
        }
    }
    /** 边：带权，实现 Comparable 便于以后放进优先队列 */
    private static class Edge implements Comparable<Edge> {
        final Vertex from, to;
        final int w;
        Edge(Vertex from, Vertex to, int w) {
            this.from = from;
            this.to = to;
            this.w = w;
        }
        public int compareTo(Edge o) {
            return Integer.compare(w, o.w);
        }
        public String toString() {
            return from + "-" + to + "(" + w + ")";
        }
    }
    //    图9.82
    private static final String[] NAME_982 = {"A", "B", "C", "D", "E", "F", "G"};
    private static final boolean DIRECTED_982 = false;
    private static final String[] EDGES_982 = {
        "A-B-4", "A-C-2", "B-G-1", "B-E-6", "G-E-2", "E-F-1", "E-D-2", "C-D-8"
    };
    //    建立图
    private static Vertex[] buildGraph(String[] name, String[] edges, boolean directed) {
        Vertex[] g=new Vertex[name.length];
        Map<String,Vertex> map=new HashMap<>();
        for (int i=0; i<name.length; i++) {
            g[i]=new Vertex(name[i], i);
            map.put(name[i], g[i]);
        }
        for (String s : edges) {
            String[] parts=s.split("-");
            Vertex from=map.get(parts[0]);
            Vertex to=map.get(parts[1]);
            int w=Integer.parseInt(parts[2]);
            from.adj.add(new Edge(from, to, w));
            if (!directed) {
                to.adj.add(new Edge(to, from, w));
            }
        }
        return g;
    }
    private static void dijkstra(Vertex[] g, int start) {
        for (Vertex v : g) {
            v.known=false;
            v.dist=INF;
            v.prev=null;
        }
        g[start].dist = 0;
        for (int i = 0; i < g.length; i++) {
            Vertex u = null;
            for (Vertex v : g) {
                // 选 dist 最小的未知顶点
                if (!v.known && v.dist != INF && (u == null || v.dist < u.dist)) {
                    u = v;
                }
            }
            if (u == null) {
                // 剩下的顶点都不可达
                break;
            }
            u.known = true;
            for (Edge e : u.adj) {
                // 松弛
                if (!e.to.known && u.dist + e.w < e.to.dist) {
                    e.to.dist = u.dist + e.w;
                    e.to.prev = u;
                }
            }
        }
    }
    //    第一题 无权重最短路径
//    从 s 出发按层做广度优先搜索，
//    第一次到达某顶点时的 dist 就是最少的边数
    private static void unweighted(Vertex[] g, int start) {
        for (Vertex v : g) {
            v.known = false;
            v.dist = INF;
            v.prev = null;
        }
        Queue<Vertex> q = new LinkedList<>();   // 课本 9.3.1：用队列按层推进
        g[start].dist = 0;
        q.add(g[start]);
        while (!q.isEmpty()) {
            Vertex v = q.remove();
            v.known = true;
            for (Edge e : v.adj) {
                if (!e.to.known && e.to.dist == INF) {   // 首次到达 => 边数最少
                    e.to.dist = v.dist + 1;              // 无权图每条边算 1
                    e.to.prev = v;
                    q.add(e.to);
                }
            }
        }
    }
    /** 递归回溯出最短路径，如 A->B->G */
    private static String path(Vertex v) {
        return v.prev == null ? v.name : path(v.prev) + "->" + v.name;
    }
    /** 打印"顶点 : 距离  路径" */
    private static void showTable(Vertex[] g, String source) {
        for (Vertex v : g) {
            if (v.name.equals(source)) {
                continue;
            }
            if (v.dist == INF) {
                System.out.println("  " + v.name + " : 不可达");
            } else {
                System.out.println("  " + v.name + " : " + v.dist + "   " + path(v));
            }
        }
    }
    public static void main(String[] args) {
        /* ---------- 1.a 图 9.82：A 到其余各顶点（带权） ---------- */
        Vertex[] g82 = buildGraph(NAME_982, EDGES_982, DIRECTED_982);
        System.out.println("========== 1.a 从 A 出发的最短路径（Dijkstra，带权） ==========");
        dijkstra(g82,0);
        showTable(g82, "A");
        /* ---------- 1.b 图 9.82：B 到其余各顶点（无权） ---------- */
        System.out.println("\n========== 1.b 从 B 出发的最短路径（BFS，无权） ==========");
        unweighted(g82,1);
        showTable(g82, "B");
    }
}

