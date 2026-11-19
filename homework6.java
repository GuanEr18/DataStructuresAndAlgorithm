public class homework6 {
    /**
     * homework6：堆排序与归并排序（《数据结构与算法分析》第 7 章排序）
     * 第1题：展示堆排序处理输入
     * 142,543,123,65,453,879,572,434,111,242,811,102的完整过程
     * 第2题：展示归并排序对 3, 1, 4, 1, 5, 9, 2, 6 的完整排序过程
     * 核心算法代码均取自课本 7.5 节（堆排序）与 7.6 节（归并排序）示范代码；
     * 为了"展示处理过程"，另写 heapsortShow / mergeSortShow 两个演示方法，
     * 它们完全复用课本原版算法，仅在关键步骤处增加打印语句。
     */
//    public static <AnyType> void swap(AnyType[] a,int index1,int index2) {
//        AnyType temp = a[index1];   // 暂存index1处的值
//        a[index1] = a[index2];  // 交换index1和index2处的值
//        a[index2] = temp;   // 将暂存的值放入index2处
//    }
////    返回堆中的左子树
//    private static int leftChild(int i) {
//        return 2 * i + 1;
//    }
//
//    /**
//     * 下滤方法是 bulid heap 和 deletemax 的核心
//     * 从第i位开始，向较大子树下移直到满足堆的性质
//     * @param a 待排序数组
//     * @param i 待下滤的位
//     * @param n 堆中元素个数(0~n)
//     * @param <AnyType>
//     */
//    private static <AnyType extends Comparable<? super AnyType>> void percDown(AnyType[] a, int i, int n) {
//        int child;  // 左子树的节点索引
//        AnyType tmp = a[i];  // 暂存i处的值 待下滤的元素
//        for(;leftChild(i)<n;i=child) {
//            child = leftChild(i);
////            如果右子树存在且比左子树大 child 指向右子树 要取较大者
//            if(child!=n-1 && a[child].compareTo(a[child+1])<0)
//                child++;
////            子树比 tmp 大就下移
//            if(tmp.compareTo(a[child])<0) {
//                a[i] = a[child];
//                a[child] = tmp;
//            }
//            else break;
//        }
//        a[i]=tmp;
//    }
//
//    /**
//     * 排序代码 一开始 build heap
//     *  从最后一个非叶结点 a.length/2 - 1 起逐个下滤，构造最大堆
//     * 然后反复删除堆顶元素(delete max)
//     *  将堆顶最大值与当前堆的最后一个元素交换，
//     *  再对缩小后的堆顶下滤，重复 n-1 次得到升序数组
//     * @param a
//     * @param <AnyType>
//     */
//    public static <AnyType extends Comparable<? super AnyType>> void heapsort(AnyType[] a) {
////        build
//        for(int i=a.length/2-1;i>=0;i--) {
//            percDown(a,i,a.length);
//        }
////        delete
//        for(int i=a.length-1;i>0;i--) {
//            swap(a,0,i);    // 将堆顶最大值与当前堆的最后一个元素交换
//            percDown(a,0,i);    // 对缩小后的堆顶下滤 能恢复剩余部分的堆序
//        }
//    }
//    public static <AnyType extends Comparable<? super AnyType>> void heapsortShow(AnyType[] a) {
//        System.out.println("初始数组：");
//        printArray(a,a.length);
////        build
//        System.out.println("build heap:");
//        for(int i=a.length/2-1;i>=0;i--) {
//            percDown(a,i,a.length);
//            System.out.println("after percDown "+i+":");
//            printArray(a,a.length);
//        }
////        delete
//        System.out.println("delete max:");
//        for(int i=a.length-1;i>0;i--) {
//            swap(a,0,i);    // 将堆顶最大值与当前堆的最后一个元素交换
//            percDown(a,0,i);    // 对缩小后的堆顶下滤 能恢复剩余部分的堆序
//            System.out.println("after swap "+i+":");
//            printArray(a,a.length);
//        }
//    }
    
    /**第二题 归并排序
     * 归并（课本示范代码）：把 a 中两个有序子数组 [leftPos..rightPos-1] 与
     *      * [rightPos..rightEnd] 合并到 tmpArray，再复制回原数组
     *      * @param a        原数组
     *      * @param tmpArray 临时数组，存放归并结果
     *      * @param leftPos  左半部分起点
     *      * @param rightPos 右半部分起点
     *      * @param rightEnd 右半部分终点
     */
    private static <AnyType extends Comparable<? super AnyType>> void merge(AnyType[] a, AnyType[] tmpArray, int leftPos, int rightPos, int rightEnd) {
        int leftEnd = rightPos - 1;
        int tmpPos = leftPos;
        int numElements = rightEnd - leftPos + 1;
//        主循环 两边同时比较 比较小的先进tmpArray
        while(leftPos <= leftEnd && rightPos <= rightEnd) {
            if(a[leftPos].compareTo(a[rightPos]) <= 0)
                tmpArray[tmpPos++] = a[leftPos++];
            else
                tmpArray[tmpPos++] = a[rightPos++];
        }
//        赋值左边剩余
        while(leftPos <= leftEnd)
            tmpArray[tmpPos++] = a[leftPos++];
//        右边同理
        while(rightPos <= rightEnd)
            tmpArray[tmpPos++] = a[rightPos++];
//        把归并的结果重新赋值会圆数组
        for(int i=0;i<numElements;i++,rightEnd--) {
            a[rightEnd] = tmpArray[rightEnd];
        }
    }
    
    /**
     * 并归主体方法
     * @param a 待排序数组
     * @param tmpArray 临时数组
     * @param left 区间左端点
     * @param right 区间右端点
     * @param <AnyType>
     */
    private static <AnyType extends Comparable<? super AnyType>> void mergeSort(AnyType[] a, AnyType[] tmpArray, int left, int right) {
//        确保区间大于一
        if(left<right) {
            int center = (left + right) / 2;
            mergeSort(a, tmpArray, left, center);   // 对左半部分排序
            mergeSort(a, tmpArray, center + 1, right);  // 对右半部分排序
            merge(a, tmpArray, left, center + 1, right);    // 合并两个有序区
        }
    }
    public static <AnyType extends Comparable<? super AnyType>> void mergeSortShow(AnyType[] a) {
        AnyType[] tmpArray = (AnyType[]) new Comparable[a.length];
        mergeSortShow(a, tmpArray, 0, a.length - 1);
    }
    private static <AnyType extends Comparable<? super AnyType>> void mergeSortShow(AnyType[] a,AnyType[] tmpArray,int left,int right) {
        if(left<right) {
            int center = (left + right) / 2;
            mergeSortShow(a, tmpArray, left, center);
            mergeSortShow(a, tmpArray, center + 1, right);
            merge(a, tmpArray, left, center + 1, right);
            System.out.println("after merge "+left+" "+right+":");
            printArray(a,a.length);
        }
    }
    /**
     * 打印数组
     * @param a
     * @param sortForm
     * @param <AnyType>
     */
    private static <AnyType> void printArray(AnyType[] a,int sortForm) {
        StringBuilder sb=new StringBuilder("[");
        for(int i=0;i<a.length;i++) {
            if(i==sortForm)
                sb.append("|");
            sb.append(a[i]);
            if(i!=a.length-1)
                sb.append(",");
        }
        sb.append("]");
        System.out.println(sb.toString());
    }
    public static void main(String[] args) {
//        // ============ 第 1 题：堆排序 ============
//        System.out.println("================ 第 1 题：堆排序 heapsort ================");
//        Integer[] a = {142,543,123,65,453,879,572,434,111,242,811,102};
//        heapsortShow(a);   // 展示处理过程（复用课本原版 percDown / swapReferences）
//        System.out.println("\n堆排序最终结果（升序）：");
//        printArray(a, a.length);
        // ============ 第 2 题：归并排序 ============
        System.out.println("\n================ 第 2 题：归并排序 mergesort ================");
        Integer[] b = {3,1,4,1,5,9,2,6};
        mergeSortShow(b);  // 展示处理过程（复用课本原版 merge）
        System.out.println("\n归并排序最终结果（升序）：");
        printArray(b, b.length);
    }
}
