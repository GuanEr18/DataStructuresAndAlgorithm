import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * homework8：构造哈夫曼编码
 * 输入：文件中各字符的出现频率
 * 输出：1.合并过程  2.每个字符的编码  3.带权路径长度 WPL 与平均码长
 * 算法与课本一致：每次从优先队列取出两个权值最小的树合并，共合并 n-1 次后只剩一棵树。
 */
public class homework8 {
    /**
     * 哈夫曼节点树
     * 叶子存字符，内部结点只存合成的权值
     */
    private static class Node implements Comparable<Node> {
        final String ch;    // 叶子节点的字符 内部节点是null
        final int weight;    // 节点的权值  叶子节点是字符的出现频率 内部节点是左子节点和右子节点权值之和
        final Node left;     // 左子节点 0
        final Node right;    // 右子节点 1
        
        /**
         * 构造叶子节点 一个字符一个单节点树
         * @param ch
         * @param weight
         */
        Node(String ch, int weight) {
            this.ch = ch;
            this.weight = weight;
            this.left = null;
            this.right = null;
        }
//        内部节点的权值取两子树之和
        Node(Node left, Node right) {
            this.ch = null;
            this.weight = left.weight + right.weight;
            this.left = left;
            this.right = right;
        }
//        没有子树就是叶子
        boolean isLeaf() {
            return left == null && right == null;
        }
//        保证每次出队的都是最小的
        public int compareTo(Node other) {
            return Integer.compare(this.weight, other.weight);
        }
//        public String toString() {
//            return "Node{" +
//                    "ch='" + ch + '\'' +
//                    ", weight=" + weight +
//                    ", left=" + left +
//                    ", right=" + right +
//                    '}';
//        }
        public String toString() {
            return isLeaf() ? ch + "(" + weight + ")" : "*" + weight;
        }
        private static final String[] CHARS= {
            "冒号:", "空格", "换行", "逗号,", "0", "1", "2", "3", "4", "5", "6", "7", "8", "9"
        };
        private static final int[] FREQ = {
            100, 605, 100, 705, 431, 242, 176, 59, 185, 250, 174, 199, 205, 217
        };
        
        /**
         * 构造哈夫曼树   所有字符做成叶子放入优先队列，
         * 反复取出两个最小权值结点合并成一个新内部结点再放回，
         * 直到队列中只剩一个结点（树根）。
         * @param chars
         * @param freq
         * @return
         */
        private static Node buildTree(String[] chars,int[] freq) {
            PriorityQueue<Node> pq = new PriorityQueue<>();
            for (int i = 0; i < chars.length; i++) {
                pq.add(new Node(chars[i], freq[i]));
            }
            int step=0;
            while (pq.size() > 1) {
                Node left = pq.poll();
                Node right = pq.poll();
                Node parent = new Node(left, right);
                pq.add(new Node(left, right));
                step++;
                System.out.println("合并 " + step + ": " + left + " + " + right + " = " + parent);
            }
            return pq.remove();
        }
        
        /**
         * 构造哈夫曼编码表
         * @param t
         * @param code
         * @param table
         */
        private static void encode(Node t, String code, Map<String, String> table) {
            if (t.isLeaf()) {
                table.put(t.ch, code);
                return;
            }
            encode(t.left, code + "0", table);
            encode(t.right, code + "1", table);
        }
        public static void main(String[] args) {
            System.out.println("Huffman Tree:构造过程");
            Node root = buildTree(CHARS, FREQ);
            System.out.println("根结点权值 = " + root.weight + "（应等于字符总数）");
            /**
             * 通过树生成编码表
             */
            System.out.println("\n========== 2. 哈夫曼编码表 ==========");
            Map<String, String> table = new HashMap<>();
            encode(root, "", table);
            int wpl = 0;                                  // 带权路径长度
            int total = 0;                                // 字符总数
            for (int i = 0; i < CHARS.length; i++) {
                String code = table.get(CHARS[i]);
                wpl += FREQ[i] * code.length();           // 频率 × 码长 累加
                total += FREQ[i];
                System.out.println("  " + CHARS[i] + "  频率 " + FREQ[i]
                    + "  编码 " + code + "  码长 " + code.length());
            }
            System.out.println("\n========== 3. 结果分析 ==========");
            System.out.println("字符总数 = " + total);
            System.out.println("带权路径长度 WPL = " + wpl + " 位（即编码后文件的总位数）");
            System.out.println("平均码长 = " + wpl + " / " + total + " ≈ "
                + String.format("%.3f", (double) wpl / total) + " 位/字符");
            System.out.println("等长编码需 " + total * 4 + " 位，哈夫曼编码节省 "
                + (total * 4 - wpl) + " 位");
        }
    }
}
