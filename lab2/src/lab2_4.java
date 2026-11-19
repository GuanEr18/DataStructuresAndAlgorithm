public class lab2_4 {
    /**
     * 链表实现两个多项式的加法与乘法(乘法不做了)，不破坏输入。
     * Term{系数 c,指数 exp,后继 next}，
     * 链表按指数降序排列，head==null表示零多项式，只存非零项。
     * 不破坏输入：运算全程只读取输入链表，结果结点全部用new复制生成。
     */
    private static class term {
        int c;  // 系数
        int exp;    // 指数
        term next;
        term(int c,int exp) {
            this.c=c;
            this.exp=exp;
        }
    }
//    多项式
//    这个不明白
    private static class polynomial {
        term head;
        polynomial() { head = null; }
    }
    /**
     * 向多项式插入一项：维持降序并合并同类项。
     * 找到第一个指数 <= 待插指数的位置；若有同类项则系数相加（和为 0 时删除结点），
     * 否则在该位置前插入新结点。仅用于结果链表，不动输入。
     * @param p 多项式
     * @param c 系数
     * @param exp 指数
     */
    private static void insertTerm(polynomial p, int c, int exp) {
        if(c==0) return;
        term prev=null,cur=p.head;
//        排序
        while(cur!=null && cur.exp>exp) {
            prev=cur;
            cur=cur.next;
        }
//        指数相同时相加的情况
        if(cur!=null && cur.exp==exp) {
            cur.c+=c;
            if(cur.c==0) {
                if(prev==null) p.head=cur.next;
                else prev.next=cur.next;
            }
        } else {
            term newTerm = new term(c, exp);
            newTerm.next=cur;
            if(prev==null) p.head=newTerm;
            else prev.next=newTerm;
        }
    }
    
    /**
     * 按照(c,exp)建立多项式
     * 他说是为了测试使用 ，可是下面还有一个add
     * @param terms
     * @return
     */
    private static polynomial build(int[][] terms) {
        polynomial p=new polynomial();
        for(int[] t:terms) insertTerm(p,t[0],t[1]);
        return p;
    }
    /**
     * 多项式加法
     * 其中的双指针是能优化插入排序的表现
     * @param p1
     * @param p2
     * @return
     */
    private static polynomial add(polynomial p1, polynomial p2) {
//        这里新建的结果链表
        polynomial p=new polynomial();
        term cur1=p1.head,cur2=p2.head;
        while(cur1!=null && cur2!=null) {
//            这里能体现指数大的数字插入结果数列
            if(cur1.exp>cur2.exp) {
                insertTerm(p,cur1.c,cur1.exp);
                cur1=cur1.next;
            } else if(cur1.exp<cur2.exp) {
                insertTerm(p,cur2.c,cur2.exp);
                cur2=cur2.next;
            } else {
                insertTerm(p,cur1.c+cur2.c,cur1.exp);
                cur1=cur1.next;
                cur2=cur2.next;
            }
        }
        while(cur1!=null) {
            insertTerm(p,cur1.c,cur1.exp);
            cur1=cur1.next;
        }
        while(cur2!=null) {
            insertTerm(p,cur2.c,cur2.exp);
            cur2=cur2.next;
        }
        return p;
    }
    
    /**
     * 多项式乘法
     * M*N 得到M*N个乘积项 逐个insert进链表 降序并且合并同类项
     * @param p1
     * @param p2
     * @return
     */
    private static polynomial mul(polynomial p1, polynomial p2) {
//        同理新建
        polynomial p=new polynomial();
        term cur1=p1.head;
        while(cur1!=null) {
            term cur2=p2.head;
            while(cur2!=null) {
                insertTerm(p,cur1.c*cur2.c,cur1.exp+cur2.exp);
                cur2=cur2.next;
            }
            cur1=cur1.next;
        }
        return p;
    }
    private static String toString(polynomial p) {
        StringBuilder sb=new StringBuilder();
        term cur=p.head;
        while(cur!=null) {
            if(cur.c>0) sb.append("+");
            sb.append(cur.c).append("x^").append(cur.exp);
            cur=cur.next;
        }
        return sb.toString();
    }
    public static void main(String[] args) {
        // P1 = 10x^1000 + 5x^14 + 1        (M = 3 项)
        // P2 = 3x^1990 - 2x^1492 + 11x + 5 (N = 4 项)
        polynomial p1 = build(new int[][]{{10, 1000}, {5, 14}, {1, 0}});
        polynomial p2 = build(new int[][]{{3, 1990}, {-2, 1492}, {11, 1}, {5, 0}});
        System.out.println("P1(x) = "+toString(p1));
        System.out.println("P2(x) = "+toString(p2));
        long t0=System.nanoTime();
        polynomial sum=add(p1,p2);         // 加法
        polynomial product=mul(p1,p2); // 乘法
        long elapsed=System.nanoTime()-t0;
        System.out.println("P1 + P2 = "+toString(sum));
        System.out.println("P1 * P2 = "+toString(product));
        // 运算后输入应原样保留（不破坏输入）
        System.out.println("运算后输入应原样保留（不破坏输入）");
        System.out.println("P1(x) = "+toString(p1));
        System.out.println("P2(x) = "+toString(p2));
        System.out.println("运算耗时: "+elapsed+" ns");
    }
}
