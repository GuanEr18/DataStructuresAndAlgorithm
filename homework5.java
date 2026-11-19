import java.util.LinkedList;

public class homework5 {
    /**
     * 哈希表四种处理冲突的策略
     */
    static final int[] a={4371,1323,6173,4199,4344,9679,1989};
    static final int tableSize=10;
    /**
     * a 方法，链地址法散列表：每个槽位维护一条链表，冲突的关键字追加到链表中
     */
    static class SeparateChainingHashST<T>{
        private final LinkedList<T>[] theLists;
        public SeparateChainingHashST(int size) {
            theLists = (LinkedList<T>[]) new LinkedList[size];
            for (int i = 0; i < size; i++) {
//                每个余数对应的链初始化
                theLists[i] = new LinkedList<>();
            }
        }
        public void insert(T x,int hash) {
//            散链不允许重复
            if(!theLists[hash].contains(x))
                theLists[hash].addFirst(x);
        }
        public boolean contains(T x,int hash) {
            return theLists[hash].contains(x);
        }
        public void print() {
            for (int i = 0; i < theLists.length; i++) {
                StringBuilder sb = new StringBuilder("  [" + i + "] ");
                for (T item : theLists[i])
                    sb.append(item).append(" -> ");
                System.out.println(sb + "null");
            }
        }
    }
    /**
     * 开地址法散列表：冲突的关键字重新计算哈希值，直到找到空槽位
     */
    abstract static class OpenAddressingHashST<T>{
        protected final Object[] theArray;
        protected final String name;
        OpenAddressingHashST(int size, String name) {
            theArray = new Object[size];
            this.name = name;
        }
//        求第 i 次探测的槽位下标，由子类(不同冲突策略)决定
        protected abstract int find(T x,int h1,int h2,int i);
        public void insert(T x,int h1,int h2) {
            for (int i = 0; i < theArray.length; i++) {
                int pos = find(x, h1, h2, i);        // 第 i 次探测位置
                if (theArray[pos] == null) {             // 发现空槽，插入成功
                    theArray[pos] = x;
                    return;
                }
                if (theArray[pos].equals(x))             // 关键字已存在，拒绝重复插入
                    return;
            }
            System.out.println("表满，插入失败: " + x);   // 探测完整个表仍无空位
        }
        public boolean contains(T x, int h1, int h2) {
            for (int i = 0; i < theArray.length; i++) {
                int pos = find(x, h1, h2, i);
                if (theArray[pos] == null)               // 开放定址中遇空即表示不存在
                    return false;
                if (theArray[pos].equals(x))
                    return true;
            }
            return false;
        }
//        逐槽打印散列表内容
        public void print() {
            System.out.println("  " + name + " 散列表结果：");
            for (int i = 0; i < theArray.length; i++)
                System.out.println("  [" + i + "] " + (theArray[i] == null ? "" : theArray[i]));
        }
    }
    /**
     * b 线性探测法：第 i 次探测位置 = (h(x) + i) mod m，逐个检查后继槽位
     */
    static class LinearProbingHashTable<T> extends OpenAddressingHashST<T> {
        public LinearProbingHashTable(int size) {
            super(size, "线性探测");
        }
        @Override
        protected int find(T x, int h1, int h2, int i) {
            return (h1 + i) % theArray.length;   // 线性增量：1, 2, 3, ...
        }
    }
    /**
     * c. 平方探测：第 i 次探测位置 = (h(x) + i^2) mod m，探测序列 1^2, 2^2, ...
     */
    static class QuadraticProbingHashTable<T> extends OpenAddressingHashST<T> {
        public QuadraticProbingHashTable(int size) {
            super(size, "平方探测");
        }
        @Override
        protected int find(T x, int h1, int h2, int i) {
            return (h1 + i * i) % theArray.length;   // 二次增量，可避免一次聚集
        }
    }
    /**
     * d. 双重哈希：第 i 次探测位置 = (h1(x) + i * h2(x)) mod m
     */
    static class DoubleHashingHashTable<T> extends OpenAddressingHashST<T> {
        public DoubleHashingHashTable(int size) {
            super(size, "双重哈希");
        }
        @Override
        protected int find(T x, int h1, int h2, int i) {
            return (h1 + i * h2) % theArray.length;  // 以 h2(x) 为固定步长跳跃探测
        }
    }
    public static void main(String[] args) {
        // ============ a. 链地址法 ============
        System.out.println("a. Separate Chaining (链地址法):");
        SeparateChainingHashST<Integer> chain = new SeparateChainingHashST<>(tableSize);
        for (int key : a)
            chain.insert(key, key % 10);            // h(x) = x mod 10
        chain.print();
        // ============ b. 线性探测 ============
        System.out.println("\nb. 线性探测:");
        LinearProbingHashTable<Integer> linear = new LinearProbingHashTable<>(tableSize);
        for (int key : a)
            linear.insert(key, key % 10, 0);        // 线性探测不需要第二哈希函数
        linear.print();
        // ============ c. 平方探测 ============
        System.out.println("\nc. 平方探测:");
        QuadraticProbingHashTable<Integer> quad = new QuadraticProbingHashTable<>(tableSize);
        for (int key : a)
            quad.insert(key, key % 10, 0);          // 探测序列 h + i^2
        quad.print();
        // ============ d. 双重哈希 ============
        System.out.println("\nd. 双重哈希, h2(x) = 7 - x mod 7:");
        DoubleHashingHashTable<Integer> dbl = new DoubleHashingHashTable<>(tableSize);
        for (int key : a)
            dbl.insert(key, key % 10, 7 - key % 7); // 第二哈希函数提供步长
        dbl.print();
    }
}
