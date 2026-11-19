class avlNode {
    int element;
    avlNode left;
    avlNode right;
    int height; //以该节点为跟的子树的高度，空树为-1
    avlNode(int theElement) {
        element = theElement;
        left = null;
        right = null;
        height = 0;
    }
}
class AVLTree {
    private avlNode root;
    public AVLTree() {
        root = null;
    }
    //        求子树高度
    private int height(avlNode t) {
        return t == null ? -1 : t.height;
    }
    private int compare(Object c,Object b) {
        return ((Comparable)c).compareTo(b);
    }
    //        插入时要检查平衡因子，必要时侯进行旋转
    private avlNode insert(avlNode t, Object x) {
        if(t==null) {
            return new avlNode((int)x);
        }
        if(compare(x, t.element)<0) {
            t.left = insert(t.left, x);
            if (height(t.left) - height(t.right) > 1) {
//                    失衡
                if (compare(x, t.left.element) < 0)
//                        LL型 单次左旋
                    t = rotateWithLeftChild(t);
                else
//                        LR型 先左后右双旋
                    t = doubleWithLeftChild(t);
            }
        } else if (compare(x, t.element) > 0) {
            t.right = insert(t.right, x);
//                    失衡
            if (height(t.right) - height(t.left) > 1) {
                if (compare(x, t.right.element) > 0)
//                            RR型 单次右旋
                    t = rotateWithRightChild(t);
                else
//                            RL型 先右后左双旋
                    t = doubleWithRightChild(t);
            }
        }
        //                更新
        t.height = Math.max(height(t.left), height(t.right)) + 1;
        return t;
    }
    //        LL 的单次左旋
    private avlNode rotateWithLeftChild(avlNode k2) {
        avlNode k1 = k2.left;
        k2.left = k1.right; // k1 的右树交给 k2 的左边
        k1.right = k2;  // k2 变为 k1 的右子树
//            更新
        k2.height = Math.max(height(k2.left), height(k2.right)) + 1;
        k1.height = Math.max(height(k1.left), k2.height) + 1;
        return k1;
    }
    //        RR 的单次右旋
    private avlNode rotateWithRightChild(avlNode k1) {
        avlNode k2 = k1.right;
        k1.right = k2.left;
        k2.left = k1;
        k1.height = Math.max(height(k1.left), height(k1.right)) + 1;
        k2.height = Math.max(k1.height, height(k2.right)) + 1;
        return k2;
    }
    //        LR 的双旋
    private avlNode doubleWithLeftChild(avlNode k3) {
        k3.left = rotateWithRightChild(k3.left);
        return rotateWithLeftChild(k3);
    }
    //        RL 的双旋
    private avlNode doubleWithRightChild(avlNode k1) {
        k1.right = rotateWithLeftChild(k1.right);
        return rotateWithRightChild(k1);
    }
    public void add(Object x) {
        root = insert(root, x);
    }
    public int countLeaves() {
        return countLeaves(root);
    }
    private int countLeaves(avlNode t) {
        if (t == null) return 0;
        if (t.left == null && t.right == null) return 1;
        return countLeaves(t.left) + countLeaves(t.right);
    }
    //        前序
    public void preOrderTraversal() {
        preOrderTraversal(root);
    }
    private void preOrderTraversal(avlNode t) {
        if (t != null) {
            System.out.print(t.element + " ");
            preOrderTraversal(t.left);
            preOrderTraversal(t.right);
        }
    }
    //        中序
    public void inOrderTraversal() {
        inOrderTraversal(root);
    }
    private void inOrderTraversal(avlNode t) {
        if (t != null) {
            inOrderTraversal(t.left);
            System.out.print(t.element + " ");
            inOrderTraversal(t.right);
        }
    }
    //        后序
    public void postOrderTraversal() {
        postOrderTraversal(root);
    }
    private void postOrderTraversal(avlNode t) {
        if (t != null) {
            postOrderTraversal(t.left);
            postOrderTraversal(t.right);
            System.out.print(t.element + " ");
        }
    }
}
public class lab3_2 {
// ============================================================
// lab3_2: 向空 AVL 树依次插入 3,1,4,6,9,7,5,2
// 使用课本 avlNode（含 height 字段），实现单旋转 / 双旋转
// (1) 统计树叶个数 (2) 前序、中序、后序遍历并打印
// ============================================================
    public static void main(String[] args) {
        // 题目给定的插入序列
        int[] data = {3,1,4,6,9,7,5,2};
        AVLTree tree = new AVLTree();
        long startTime = System.nanoTime();       // 计时起点
        for (int v : data)
            tree.add(v);                          // 逐个插入，内部自动平衡
        long elapsed = System.nanoTime() - startTime;
        System.out.println("====================");
        System.out.println("Number of leaves: " + tree.countLeaves()); // i
        System.out.println("前序");
        tree.preOrderTraversal();
        System.out.println();
        System.out.println("中序");
        tree.inOrderTraversal();
        System.out.println();
        System.out.println("后序");
        tree.postOrderTraversal();
        System.out.println("Total time: " + elapsed + " ns");
    }
}
