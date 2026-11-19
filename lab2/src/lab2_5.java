import java.util.Stack;

public class lab2_5 {
    /**
     * Lab2 第五题：中缀表达式求值（最简双栈法）。
     * 支持 + - * / 四种运算、圆括号、多位整数与小数、空格跳过。
     * 算法：一次扫描，边扫边算，无需显式转换为后缀表达式。
     *   值栈 vals 存操作数；符栈 ops 存运算符和 '('。
     *   遇数字 -> 解析后压值栈；
     *   遇 '(' -> 压符栈；
     *   遇运算符 -> 先弹出并计算栈顶所有「优先级 >= 它」的运算符（保证先乘除后加减），再压入；
     *   遇 ')' -> 弹出并计算直到遇见 '('，括号本身丢弃；
     *   扫描结束 -> 清空计算符栈，值栈唯一元素即结果。
     */
    private static boolean isOperator(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/';
    }
//    计算优先级
    private static int priority(char op) {
        return (op=='+' || op=='-') ? 1 : 2;
    }
    
    /**
     * 运算部分
     * 对栈顶元素应用运算符 op，结果压栈。
     * @param op
     * @param val
     */
    private static void apply(char op, Stack<Double> val) {
        if(val.size()<2) {
            throw new IllegalArgumentException("缺少操作数");
        }
        double b = val.pop();
        double a = val.pop();
        double r;
        switch (op) {
            case '+': r = a + b; break;
            case '-': r = a - b; break;
            case '*': r = a * b; break;
            case '/':
                if(b==0)
                    throw new IllegalArgumentException("除数不能为零");
                r = a / b;
                break;
            default: throw new IllegalArgumentException("非法运算符: " + op);
        }
        val.push(r);
    }
    /**
     * 中缀表达式求解的主过程
     */
    public static double evaluate(String expr) {
        Stack<Double> vals = new Stack<>();
        Stack<Character> ops = new Stack<>();
        int i=0;
        while (i < expr.length()) {
            char c = expr.charAt(i);
            if(Character.isWhitespace(c)) {
                i++;
            } else if (Character.isDigit(c) || c=='.') {
                int j=i;
                while (j < expr.length() && (Character.isDigit(expr.charAt(j)) || expr.charAt(j)=='.')) {
                    j++;
                }
                vals.push(Double.parseDouble(expr.substring(i, j)));
                i = j;
            } else if (c=='(') {
                ops.push(c);
                i++;
            } else if (c==')') {
                // 先算完括号内所有运算，直到栈顶出现 '('
                while (!ops.isEmpty() && ops.peek() != '(') {
                    apply(ops.pop(), vals); // 应用运算符并弹出栈顶元素
                }
                if (ops.isEmpty()) {
                    throw new IllegalArgumentException("括号不匹配：缺少 '('");
                }
                ops.pop();                         // 丢弃匹配的 '('
                i++;
            }  else if (isOperator(c)) {
                // 栈顶优先级不低于当前运算符就先算（左结合 + 先乘除后加减）
                while (!ops.isEmpty() && ops.peek() != '('
                    && priority(ops.peek()) >= priority(c)) {
                    apply(ops.pop(), vals);
                }
                ops.push(c);                       // 当前运算符入栈待后续计算
                i++;
            }
            else
                throw new IllegalArgumentException("非法字符: " + c);
        }
        // 表达式扫描完毕，清空剩余运算符（此时优先级顺序即栈弹出顺序）
        while (!ops.isEmpty()) {
            char op = ops.pop();
            if (op == '(') throw new IllegalArgumentException("括号不匹配：多余 '('");
            apply(op, vals);
        }
        if (vals.size() != 1) {
            throw new IllegalArgumentException("表达式格式错误");
        }
        return vals.pop(); // 值栈唯一元素即最终结果
    }
    public static void main(String[] args) {
        // 测试用例：覆盖优先级、括号、多级嵌套、多位数、除不尽等场景
        String[] tests = {
            "1+2*3",                    // 先乘后加 => 7
            "(1+2)*3",                  // 括号提升优先级 => 9
            "10/(2+3)",                 // => 2.0
            "2*(3+4*(5-1))",            // 嵌套括号 => 38
            "100-30*2+50/5",            // 同级左结合 => 50
            "3.5+0.5*2",                // 小数运算 => 4.5
            " ((2+3)) * (4-1) ",        // 空格与冗余括号 => 15
        };
        for (String t : tests) {
            System.out.println(t + " = " + evaluate(t));
        }
        // 异常用例：验证错误输入能被检出
        String[] bad = {"1+(2*3", "1+2)", "5/0", "1++"};
        for (String t : bad) {
            try {
                System.out.println(t + " = " + evaluate(t));
            } catch (Exception e) {
                System.out.println("[" + t + "] 捕获异常：" + e.getMessage());
            }
        }
    }
}
