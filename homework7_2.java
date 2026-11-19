import java.util.*;

/**
 * homework7_2：第 2 题（图 9.84，最小生成树）
 * a. 分别用 Prim 与 Kruskal 求最小生成树，输出所选边与总权值
 * b. 判定该最小生成树是否唯一，并给出理由
 * 算法取自课本 9.5.1 节（Prim / Kruskal）与第 8 章（不相交集）
 */
public class homework7_2 {

    /** 顶点：邻接表（课本 9.1.1 节的存图方式） */
    private static class Vertex {
        final String name;                          // 顶点名，如 "A"
        final int index;                            // 下标，供不相交集使用
        final List<Edge> adj = new ArrayList<>();   // 邻接表
        Vertex(String name, int index) {
            this.name = name;
            this.index = index;
        }
        public String toString() {
            return name;
        }
    }
    /** 边：带权，实现 Comparable 以便放进优先队列（课本 9.5.1 节 Edge 类） */
    private static class Edge implements Comparable<Edge> {
        final Vertex from, to;
        final int w;
        Edge(Vertex from, Vertex to, int w) {
            this.from = from;
            this.to = to;
            this.w = w;
        }
        public int compareTo(Edge o) {
            if (w != o.w) {
                return Integer.compare(w, o.w);                 // 先按权值从小到大
            }
            if (from.index != o.from.index) {
                return Integer.compare(from.index, o.from.index); // 等权时按起点下标
            }
            return Integer.compare(to.index, o.to.index);        // 再按终点下标，保证结果可复现
        }
        public String toString() {
            return from + "-" + to + "(" + w + ")";
        }
    }
    /* ======================= 图 9.84 的数据 ======================= */
    private static final String[] NAME_984 = {"A", "B", "C", "D", "E", "F", "G"};
    /** 图 9.84 的边，格式 "起点-终点-权值"（请对照书上的图核对数字） */
    private static final String[] EDGES_984 = {
        "A-B-1", "B-C-2", "A-C-2", "C-D-3", "B-D-7",
        "D-E-4", "E-F-5", "D-F-5", "F-G-6", "E-G-8"
    };
    /**
     * 用 "起点-终点-权值" 的边表建无向图（邻接表，每条边双向各存一条）
     */
    private static Vertex[] buildGraph(String[] name, String[] edges) {
        Vertex[] g = new Vertex[name.length];
        Map<String, Vertex> map = new HashMap<>();
        for (int i = 0; i < name.length; i++) {
            g[i] = new Vertex(name[i], i);
            map.put(name[i], g[i]);
        }
        for (String s : edges) {
            String[] parts = s.split("-");
            Vertex from = map.get(parts[0]);
            Vertex to = map.get(parts[1]);
            int w = Integer.parseInt(parts[2]);
            from.adj.add(new Edge(from, to, w));
            to.adj.add(new Edge(to, from, w));      // 无向图：反向存一条
        }
        return g;
    }
    /** 取出无向图的全部边（每条边只取一次，相当于课本的 Edge[] 边集） */
    private static List<Edge> allEdges(Vertex[] g) {
        List<Edge> edges = new ArrayList<>();
        for (Vertex v : g) {
            for (Edge e : v.adj) {
                if (e.to.index > v.index) {         // 只收 from.index < to.index 的那一条
                    edges.add(e);
                }
            }
        }
        return edges;
    }
    /** 按大小求并 + 路径压缩 */
    private static class DisjointSets {
        private final int[] s;    // s[i] < 0 表示 i 是根，绝对值是树的大小
        DisjointSets(int n) {
            s = new int[n];
            Arrays.fill(s, -1);
        }
        int find(int x) {
            if (s[x] < 0) {
                return x;
            }
            return s[x] = find(s[x]);              // 路径压缩
        }
        void union(int a, int b) {
            a = find(a);
            b = find(b);
            if (a == b) {
                return;
            }
            if (s[a] > s[b]) {                     // 保证 a 是较大的树
                int t = a;
                a = b;
                b = t;
            }
            s[a] += s[b];
            s[b] = a;
        }
    }
    /**
     * Prim 算法（课本 9.5.1 节）：从 start 出发维护一棵树，
     * 优先队列里放"树内 -> 树外"的边，每次取权值最小的那条把新顶点拉进树
     */
    private static List<Edge> prim(Vertex[] g, int start){
        List<Edge> mst = new ArrayList<>();
        boolean[] in = new boolean[g.length];
        PriorityQueue<Edge> pq = new PriorityQueue<>();
        in[start] = true;
        pq.addAll(g[start].adj);                   // 起点连出去的所有边入队
        while (!pq.isEmpty() && mst.size() < g.length - 1) {
            Edge e = pq.remove();
            if (in[e.to.index]) {                  // 两端都在树中会成环，丢弃
                continue;
            }
            in[e.to.index] = true;
            mst.add(e);
            pq.addAll(e.to.adj);                   // 新顶点连出去的边入队
        }
        return mst;
    }
    /**
     * Kruskal 算法（课本 9.5.1 节）：所有边按权值排序依次考察，
     * 用不相交集判断两端是否已连通（连通则再加就会成环）
     */
    private static List<Edge> kruskal(Vertex[] g, List<Edge> edges) {
        List<Edge> mst = new ArrayList<>();
        DisjointSets ds = new DisjointSets(g.length);
        PriorityQueue<Edge> pq = new PriorityQueue<>(edges);
        while (!pq.isEmpty() && mst.size() < g.length - 1) {
            Edge e = pq.remove();
            if (ds.find(e.from.index) != ds.find(e.to.index)) {ds.union(e.from.index, e.to.index);
                mst.add(e);
            }
        }
        return mst;
    }
    /** 打印一棵生成树：边集 + 边数 + 总权值 */
    private static void showMST(String title, Vertex[] g,List<Edge> mst) {
        int total = 0;
        System.out.print(title + " :");
        for (Edge e : mst) {
            total += e.w;
            System.out.print("  " + e);
        }
        System.out.println("\n  边数 = " + mst.size() + " / " + (g.length - 1)
            + "，总权值 = " + total);
        if (mst.size() < g.length - 1) {
            System.out.println("  注意：图不连通，得到的是最小生成森林");
        }
    }
    /**唯一性判定
     * 判定最小生成树是否唯一（割/环性质）：
     * 对每条不在树上的边 (u,v,w)，求树上 u->v 路径上的最大边权 maxW。
     * 若 w == maxW，把它换成 (u,v) 可得到另一棵同权生成树 => 不唯一；
     * 若所有非树边都满足 w > maxW，交换后总权必变大 => 唯一。
     */
    private static boolean isUnique(Vertex[] g, List<Edge> mst){
        List<List<int[]>> tree = new ArrayList<>();        // 生树的邻接表 {to, w}
        for (int i = 0; i < g.length; i++) {
            tree.add(new ArrayList<>());
        }
        boolean[][] inTree = new boolean[g.length][g.length];
        for (Edge e : mst) {
            tree.get(e.from.index).add(new int[]{e.to.index, e.w});
            tree.get(e.to.index).add(new int[]{e.from.index, e.w});
            inTree[e.from.index][e.to.index] = true;
            inTree[e.to.index][e.from.index] = true;
        }
        for (Edge e : allEdges(g)) {                       // 逐条考察非树边
            if (inTree[e.from.index][e.to.index]) {
                continue;                                  // 这条边已在树上
            }
            int maxW = maxEdgeOnPath(tree, e.from.index,e.to.index, 0, -1);
            if (e.w == maxW) {
                System.out.println("  非树边 " + e + " 与树上路径的最大边等权，可等权替换");
                return false;
            }
        }
        return true;
    }
    /** 在生成树上 DFS，求 u->v 路径上的最大边权 */
    private static int maxEdgeOnPath(List<List<int[]>> tree, int u, int v, int maxSoFar, int parent) {
        if (u == v) {
            return maxSoFar;
        }
        int best = Integer.MIN_VALUE;
        for (int[] x : tree.get(u)) {
            if (x[0] == parent) {
                continue;
            }
            best = Math.max(best,
                maxEdgeOnPath(tree, x[0], v, Math.max(maxSoFar, x[1]), u));
        }
        return best;
    }
    public static void main(String[] args) {
        Vertex[] g84 = buildGraph(NAME_984, EDGES_984);
        /* ---------- 2.a Prim 与 Kruskal ---------- */
        System.out.println("========== 2.a 图 9.84 的最小生成树 ==========");
        List<Edge> byPrim = prim(g84, 0);
        showMST("Prim    (从 A 出发)", g84, byPrim);
        List<Edge> byKruskal = kruskal(g84, allEdges(g84));
        showMST("Kruskal              ", g84, byKruskal);
        /* ---------- 2.b 唯一性 ---------- */
        System.out.println("\n========== 2.b 最小生成树是否唯一 ==========");
        boolean unique = isUnique(g84, byKruskal);
        if (unique) {
            System.out.println("结论：唯一。每条非树边的权值都严格大于它在树上对应路径上的最大边权，无法等权替换。");
        } else {
            System.out.println("结论：不唯一。存在与树上路径最大边等权的树边，替换后可得到另一棵同权生成树。");
        }
    }
}
