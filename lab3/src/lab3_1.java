public class lab3_1 {
    // ============================================================
    // lab3_1: 向空二叉搜索树依次插入 3,1,4,6,9,7,5,2
    // (1) 统计树叶个数 (2) 前序、中序、后序遍历并打印
    // 结点类与 add 方法沿用课本 BinarySearchTree 的实现
    // ============================================================
    static class BinaryNode {
        Object element;
        BinaryNode left;
        BinaryNode right;
        BinaryNode(Object theElement) {
            element = theElement;
            left = null;
            right = null;
        }
    }
    static class BinarySearchTree {
        private BinaryNode root;
        public BinarySearchTree() {
            root = null;
        }
        // 比较两个可比较对象，返回 -1 / 0 / 1
        private int compare(Object a, Object b) {
            return ((Comparable) a).compareTo(b);
        }
        // 递归插入：小于结点值走左子树，大于走右子树，
        // 遇到 null 位置就创建新结点（课本标准写法）
        private BinaryNode insert(Object x, BinaryNode t) {
            if (t == null)
                return new BinaryNode(x);        // 找到插入位置
            if (compare(x, t.element) < 0)
                t.left = insert(x, t.left);      // 插入左子树
            else if (compare(x, t.element) > 0)
                t.right = insert(x, t.right);    // 插入右子树
            else
                ;                                // 重复元素，不做处理
            return t;
        }
        public void add(Object x) {
            root = insert(x, root);
        }
//        统计树叶个数
        public int countLeaves(BinaryNode t) {
            if(t==null)
                return 0;
            if(t.left==null&&t.right==null)
                return 1;
//            递归
            return countLeaves(t.left)+countLeaves(t.right);
        }
//        前序遍历
        public void preOrderTraversal(BinaryNode t) {
            if(t!=null) {
                System.out.print(t.element+" ");
                preOrderTraversal(t.left);
                preOrderTraversal(t.right);
            }
        }
//        中序遍历
        public void inOrderTraversal(BinaryNode t) {
            if(t!=null) {
                inOrderTraversal(t.left);
                System.out.print(t.element+" ");
                inOrderTraversal(t.right);
            }
        }
//        后序遍历
        public void postOrderTraversal(BinaryNode t) {
            if(t!=null) {
                postOrderTraversal(t.left);
                postOrderTraversal(t.right);
                System.out.print(t.element+" ");
            }
        }
    }
    public static void main(String[] args) {
        int[] data={3,1,4,6,9,7,5,2};
        BinarySearchTree tree=new BinarySearchTree();
//        先依次插入 然后通过中序遍历展现过程
        long startTime = System.nanoTime();          // 记录开始时间
        for (int i = 0; i < data.length; i++) {
            tree.add(data[i]);
            System.out.println("insert " + data[i]);
            System.out.print( " -> inorder: ");
            tree.inOrderTraversal(tree.root);                     // 见下方说明
            System.out.println();
        }
        long elapsed = System.nanoTime() - startTime;
        System.out.println();
        System.out.println("====================");
        // i. 输出树叶个数
        System.out.println("Number of leaves: " + tree.countLeaves(tree.root));
        // ii. 输出三种遍历结果
        System.out.print("前序");
        tree.preOrderTraversal(tree.root);
        System.out.println();
        System.out.print("中序");
        tree.inOrderTraversal(tree.root);
        System.out.println();
        System.out.print("后序");
        tree.postOrderTraversal(tree.root);
        System.out.println();
        System.out.println("Total time: " + elapsed + " ns");
    }
}
