import java.util.LinkedList;
import java.util.Queue;
import java.util.Stack;

public class lab2_7 {
    /**
     * 使用 java.util.Stack 和 java.util.Queue，编写程序分别输出以下操作序列的执行结果：
     * 插入整数序列 {1,2,3,4}，然后删除两个整数，再插入整数 5。
     * 题意要点：同一序列在栈和队列上各执行一遍——"删除两个元素"时栈删的是最后进的（4,3），
     * 队列删的是最先进的（1,2），最终弹出/移出顺序也完全不同，
     * 正好对照展示 LIFO 与 FIFO 的本质区别。
     */
//    栈只在栈顶插入和删除
    public static void main(String[] args) {
        Stack<Integer> stack = new Stack<>();
        for(int i = 1; i <= 4; i++) {
            stack.push(i);
        }
        System.out.println("== 栈 ==");
        System.out.println("插入 1,2,3,4 后（toString 自底向上显示）: " + stack);
        // 弹出两个元素。删掉的是最后的4和3
        System.out.println("弹出两个元素: " + stack.pop() + ", " + stack.pop());
        // 压入 5，栈中自底向上为 1,2,5
        stack.push(5);
        System.out.println("压入 5 后: " + stack);
        // 全部弹出，输出顺序即弹出顺序: 5 2 1
        StringBuilder sb = new StringBuilder("全部弹出顺序: ");
        while (!stack.isEmpty()) {
            sb.append(stack.pop()).append(" "); // pop 总取当前栈顶
        }
        System.out.println(sb);
        System.out.println("=========队列操作============");
        Queue<Integer> queue = new LinkedList<>();
        for(int i = 1; i <= 4; i++) {
            queue.add(i);
        }
        System.out.println("插入 1,2,3,4 后: " + queue);
        System.out.println("删除两个元素: " + queue.remove() + ", " + queue.remove());
        System.out.println("插入 5 后: " + queue);
        // 全部出队，输出顺序即进入顺序的延续: 3 4 5
        sb = new StringBuilder("全部出队顺序: ");
        while (!queue.isEmpty()) {
            sb.append(queue.poll()).append(" "); // poll 总取当前队头
        }
        System.out.println(sb);
        // 对比结论：同一序列，栈删除/输出的是「后进入」的元素，
        // 队列删除/输出的是「先进入」的元素 —— LIFO vs FIFO。
    }
}
