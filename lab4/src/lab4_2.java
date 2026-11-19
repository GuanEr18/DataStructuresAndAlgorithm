import java.util.*;
/**
 * Lab4 第 2 题：
 * 向 HashMap、HashSet、TreeMap、TreeSet 放入完全相同的数据，
 * 再删除 1~2 个数据，打印删除前后的全部内容，
 * 以此体会"哈希表"与"二叉(搜索)树"这两种数据结构的差别。
 * 观察要点：
 *  1. HashSet/HashMap 的打印顺序由散列值(桶下标)决定，与插入顺序无关，也不是升序；
 *     TreeSet/TreeMap 的打印顺序永远是键的升序(红黑树的中序遍历)。
 *  2. 两者都不允许重复：HashSet 用 hashCode()+equals() 判重，
 *     TreeSet 用 compareTo()(Integer 的自然顺序)判重。
 *  3. 哈希表增删查平均 O(1) 但无序；树结构 O(log n) 但天然有序。
 */
public class lab4_2 {
    private static int[] DATA={45,12,78,3,56,23,89,34,67,10};
    private static int[] DELETE={12,78};
    private static void printMap(String title, Map<Integer,String> map) {
        System.out.println(title + "   (size=" + map.size() + ")");
        System.out.print("   ");
        for (Map.Entry<Integer, String> e : map.entrySet())
            System.out.print(e.getKey() + "=" + e.getValue() + "  ");
        System.out.println();
    }
    /**
     * 打印 Set 中所有元素。
     * Set 也没有下标，用 Iterator 显式迭代(课本风格的迭代器)
     * @param title 标题
     * @param set   待打印的 Set
     */
    private static void printSet(String title, Set<Integer> set) {
        System.out.println(title + "   (size=" + set.size() + ")");
        System.out.print("   ");
        Iterator<Integer> it = set.iterator();
        while (it.hasNext())
            System.out.print(it.next() + "  ");
        System.out.println();
    }
    public static void main(String[] args) {
        // ---------- 1. 建立四个容器：两个哈希表 + 两棵平衡二叉树 ----------
        Map<Integer, String> hashMap = new HashMap<>();   // 哈希表实现的 Map
        Set<Integer> hashSet = new HashSet<>();           // 哈希表实现的 Set
        TreeMap<Integer, String> treeMap = new TreeMap<>();   // 红黑树实现的 Map，按 key 排序
        TreeSet<Integer> treeSet = new TreeSet<>();           // 红黑树实现的 Set，按元素排序
        long t0 = System.nanoTime();                      // 开始计时
        for (int x : DATA) {                              // 同一组数据依次放入四个容器
            String value = "v" + x;                       // value 用 "v"+key，便于观察键值对
            hashMap.put(x, value);                        // 哈希表插入，平均 O(1)
            hashSet.add(x);
            treeMap.put(x, value);                        // 红黑树插入，O(log n)
            treeSet.add(x);
        }
        long t1 = System.nanoTime();                      // 结束计时
        System.out.println("Data: ");
        for (int x : DATA)
            System.out.print(x + " ");
        System.out.println();
        System.out.println("插入 4 个容器共耗时: " + (t1 - t0) + " ns");
        System.out.println();
        // ---------- 2. 打印插入后的全部内容 ----------
        printMap("HashMap", hashMap);                     // 顺序 = 桶下标顺序(无序)
        printSet("HashSet", hashSet);
        printMap("TreeMap", treeMap);                     // 顺序 = 键的升序
        printSet("TreeSet", treeSet);                     // 顺序 = 元素的升序
        System.out.println();
        // ---------- 3. 每个容器各删除 2 个数据 ----------
        for (int x : DELETE) {
            // Map.remove 返回被删的 value(不存在返回 null)；Set.remove 返回 boolean
            System.out.println("delete " + x + " -> hashMap:" + hashMap.remove(x)
                + "  hashSet:" + hashSet.remove(x)
                + "  treeMap:" + treeMap.remove(x)
                + "  treeSet:" + treeSet.remove(x));
        }
        System.out.println();
        // ---------- 4. 打印删除后的全部内容 ----------
        printMap("HashMap", hashMap);
        printSet("HashSet", hashSet);
        printMap("TreeMap", treeMap);
        printSet("TreeSet", treeSet);
        System.out.println();
        // ---------- 5. 查一下：12 已被删，45 仍在表中 ----------
        System.out.println("contains(12)  HashSet=" + hashSet.contains(12)
            + "  TreeSet=" + treeSet.contains(12)
            + "  HashMap=" + hashMap.containsKey(12)
            + "  TreeMap=" + treeMap.containsKey(12));
        System.out.println("contains(45)  HashSet=" + hashSet.contains(45)
            + "  TreeSet=" + treeSet.contains(45)
            + "  HashMap=" + hashMap.containsKey(45)
            + "  TreeMap=" + treeMap.containsKey(45));
        System.out.println();
        // ---------- 6. 有序结构特有的能力：直接取最小/最大键 ----------
        // 哈希表做不到，只能遍历全部元素自己比较
        System.out.println("TreeMap first=" + treeMap.firstKey()
            + "  last=" + treeMap.lastKey());
        System.out.println("TreeSet first=" + treeSet.first()
            + "  last=" + treeSet.last());
        System.out.println();
        // ---------- 7. 结论 ----------
        System.out.println("Note: HashSet/HashMap 的遍历顺序由散列桶决定(无序，"
            + "与插入顺序无关); TreeSet/TreeMap 的遍历顺序恒为升序(中序遍历)。");
    }
}

