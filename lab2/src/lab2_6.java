import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class lab2_6 {
    private static int priority(char c) {
        return (c=='+' || c=='-')?1:2;
    }
    /**
     * 词法切分：用正则给每个运算符两侧插入空格，再按空白切分。
     * 例如"(1+2)*3"->["(","1","+","2",")","*","3"]。
     * 数字（含小数）天然保持完整，无需手写字符扫描。
     */
    private static String[] tokenize(String s) {
        String space=s.replaceAll("([()+\\-*/])", " $1 ");
        if(space.isEmpty()) return new String[0];
        return space.split("\\s+");
    }
    private static List<String> toPostfix(String tokens) {
        List<String> res = new ArrayList<>();
        Deque<Character> ops=new ArrayDeque<>();
        for (String s:tokenize(tokens)) {
            if(s.isEmpty()) continue;
            char c=s.charAt(0);
            if(Character.isDigit(c) || c=='.'){
                res.add(s);
            } else if(c=='('){
                ops.push(c);
            }else if(c==')'){
//                括号内的优先级更高
                while (!ops.isEmpty() && ops.peek()!='('){
                    res.add(String.valueOf(ops.pop()));
                }
                if(ops.isEmpty()) throw new IllegalArgumentException("括号不匹配");
                ops.pop();
            } else if (priority(c)>0) {
                // 栈顶优先级不低于自己 => 先输出它（保证先乘除后加减、左结合）
                while (!ops.isEmpty() && ops.peek() != '('
                    && priority(ops.peek()) >= priority(c)) {
                    res.add(String.valueOf(ops.pop()));
                }
                ops.push(c);
            } else {
                throw new IllegalArgumentException("非法字符"+c);
            }
        }
        while (!ops.isEmpty()) {
            char op=ops.pop();
            if(op=='(') throw new IllegalArgumentException("括号不匹配,多余左括号");
            res.add(String.valueOf(op));
        }
        return res;
    }
    /**
     * 阶段二：后缀表达式求值（栈的标准应用，无任何优先级规则）。
     * 数字压栈；遇运算符弹出两个操作数（先弹为右操作数 b）计算后压回；
     * 结束时栈顶即最终结果。
     */
    private static double evalPostfix(List<String> postfix) {
        Deque<Double> st = new ArrayDeque<>();
        for (String tok : postfix) {
            char c = tok.charAt(0);
            if (Character.isDigit(c) || c == '.') {
                st.push(Double.parseDouble(tok));         // 操作数入栈
            } else {
                if (st.size() < 2) throw new IllegalArgumentException("表达式缺少操作数");
                double b = st.pop();                      // 注意：先弹出的是右操作数
                double a = st.pop();
                double r;
                switch (c) {
                    case '+': r = a + b; break;
                    case '-': r = a - b; break;
                    case '*': r = a * b; break;
                    case '/':
                        if (b == 0) throw new ArithmeticException("除数为 0");
                        r = a / b;
                        break;
                    default: throw new IllegalArgumentException("未知运算符 " + c);
                }
                st.push(r); // 计算结果压回，可参与后续运算
            }
        }
        if (st.size() != 1) throw new IllegalArgumentException("表达式格式错误");
        return st.pop();
    }
    private static double calculate(String expr,boolean verbose) {
        List<String> postfix = toPostfix(expr);
        double result=evalPostfix(postfix);
        if(verbose)  {
            System.out.println("中缀表达式："+expr);
            System.out.println("后缀表达式："+postfix);
            System.out.println("计算结果："+result);
        }
        return result;
    }
    public static void main(String[] args) {
        long startTime = System.nanoTime();
        String[] tests = {
            "1+2*3",             // 后缀 1 2 3 * +   => 7.0（优先级）
            "(1+2)*3",           // 后缀 1 2 + 3 *   => 9.0（括号）
            "10/(2+3)",          // => 2.0
            "2*(3+4*(5-1))",     // => 38.0（嵌套括号）
            "100-30*2+50/5",     // => 50.0（左结合）
            "3.5+0.5*2",         // => 4.5（小数）
        };
        for (String t : tests) {
            calculate(t, true);
        }
        long endTime = System.nanoTime();
        System.out.println("用时：" + (endTime - startTime) + "纳秒");
    }
}
