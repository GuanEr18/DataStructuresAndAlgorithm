import java.lang.management.ManagementFactory;
import java.util.*;

public class lab5_1 {
    /** 需要测试的数据规模 N，同时也是表 1 的列 */
    private static final int[] SIZES = {100, 1000, 5000, 10000, 50000, 100000};
    /** 随机整数的取值上界：生成 [0, MAX_VALUE) 之间的整数，桶排序需要知道值域 */
    private static final int MAX_VALUE = 1_000_000;
    /** 固定随机种子，保证每次运行得到的数据完全一样，报告里的数据可复现 */
    private static final long SEED = 2025L;
    /** 算法名称，顺序与 SORTERS 一一对应，也就是表 1 的行 */
    private static final String[] NAMES = {
        "Selection sort", "Bubble sort", "Insertion sort", "Shell sort",
        "Merge sort", "Quick sort", "Bucket sort", "Radix sort"};
    /** 结果表：TIMES[算法下标][规模下标]，单位毫秒(ms) */
    private static final double[][] TIMES = new double[NAMES.length][SIZES.length];
    /** 把"排序"抽象成一个简单接口，主循环里就不必为 8 种算法写 8 个分支 */
    private interface Sorter {
        void sort(int[] a);
    }
    private static final Sorter[] SORTERS = {
        lab5_1::selectionSort, lab5_1::bubbleSort, lab5_1::insertionSort, lab5_1::shellSort,
        lab5_1::mergeSort, lab5_1::quickSort, lab5_1::bucketSort, lab5_1::radixSort};
    private static void selectionSort(int[] a) {
        for (int i = 0; i < a.length - 1; i++) {
            int min = i;                                  // 本趟最小元素的下标
            for (int j = i + 1; j < a.length; j++) {
                if (a[j] < a[min]) min = j;               // 发现更小的就更新
            }
            swap(a, i, min);                              // 一趟只交换一次
        }
    }
    private static void bubbleSort(int[] a) {
        for (int i = a.length - 1; i > 0; i--) {          // i 是本趟比较的右边界
            boolean swapped = false;                      // 标记本趟是否发生过交换
            for (int j = 0; j < i; j++) {
                if (a[j] > a[j + 1]) {
                    swap(a, j, j + 1);                    // 逆序则交换
                    swapped = true;
                }
            }
            if (!swapped) return;                         // 本趟没交换说明已经有序，提前结束
        }
    }
    private static void insertionSort(int[] a) {
        for (int i = 1; i < a.length; i++) {
            int t = a[i];                                 // 待插入的元素
            int j = i;
            while (j > 0 && a[j - 1] > t) {               // 比 t 大的元素整体后移一格
                a[j] = a[j - 1];
                j--;
            }
            a[j] = t;                                     // 空出来的位置放入 t
        }
    }
    private static void shellSort(int[] a) {
        for (int gap = a.length / 2; gap > 0; gap /= 2) {  // 增量序列：N/2, N/4, ..., 1
            for (int i = gap; i < a.length; i++) {        // 对每个分组做一次插入排序
                int t = a[i];
                int j = i;
                while (j >= gap && a[j - gap] > t) {      // 组内比 t 大的元素后移
                    a[j] = a[j - gap];
                    j -= gap;
                }
                a[j] = t;
            }
        }
    }
    private static void mergeSort(int[] a) {
        mergeSort(a, new int[a.length], 0, a.length - 1);
    }
    private static void mergeSort(int[] a, int[] tmp, int left, int right) {
        if (left >= right) return;                        // 少于等于 1 个元素，天然有序
        int mid = (left + right) >>> 1;
        mergeSort(a, tmp, left, mid);                     // 排左半段
        mergeSort(a, tmp, mid + 1, right);                // 排右半段
        int i = left, j = mid + 1, k = left;              // i 指左段，j 指右段，k 指辅助数组
        while (i <= mid && j <= right) {                  // 两个有序段归并
            tmp[k++] = a[i] <= a[j] ? a[i++] : a[j++];    // 取较小者，相等时取左段保证稳定
        }
        while (i <= mid) tmp[k++] = a[i++];               // 左段剩余元素直接搬过去
        while (j <= right) tmp[k++] = a[j++];             // 右段剩余元素直接搬过去
        System.arraycopy(tmp, left, a, left, right - left + 1);  // 结果写回原数组
    }
    private static void quickSort(int[] a) {
        quickSort(a, 0, a.length - 1);
    }
    private static void quickSort(int[] a, int left, int right) {
        if (left >= right) return;                        // 0 或 1 个元素不必排序
        int i = left, j = right;
        int pivot = a[(left + right) >>> 1];              // 枢轴取中间元素，避免有序输入退化
        while (i <= j) {
            while (a[i] < pivot) i++;                     // 左边找 >= 枢轴的元素
            while (a[j] > pivot) j--;                     // 右边找 <= 枢轴的元素
            if (i <= j) {
                swap(a, i, j);                            // 一对逆序元素交换
                i++;
                j--;
            }
        }
        quickSort(a, left, j);                            // 递归处理左段
        quickSort(a, i, right);                           // 递归处理右段
    }
    private static void bucketSort(int[] a) {
        int n=a.length;
        if (n<2) return;
        List<List<Integer>> buckets = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            buckets.add(new ArrayList<>());
        }
        for(int i:a) {
            int k=(int)((long)i*n/MAX_VALUE);   //进入第K个桶 桶的宽度是MAX_VALUE/n
            if(k>=n) k=n-1; //边界保护
            buckets.get(k).add(i);  //入桶
        }
        int idx=0;
        for (List<Integer> bucket : buckets) {  //桶按照值域大小写回原数组
            Collections.sort(bucket);
            for (int i : bucket) a[idx++] = i;
        }
    }
    private static void radixSort(int[] a) {
        int n=a.length;
        if (n<2) return;
        int max=a[0];
        for (int x:a) if (x>max) max=x;
        int[] temp=new int[n];
        int[] count=new int[10];    //十个桶，分别装0-9的数字
        for(int exp=1;max/exp>0;exp*=10) {
            Arrays.fill(count, 0);
            for (int i=0;i<n;i++) count[(a[i]/exp)%10]++;
            for (int i=1;i<10;i++) count[i]+=count[i-1];
            for (int i=n-1;i>=0;i--) {
                int d=(a[i]/exp)%10;
                temp[--count[d]]=a[i];
            }
            for (int i=0;i<n;i++) a[i]=temp[i];
        }
    }
    /**
     * 通用方法部分
     */
    private static void swap(int[] a, int i, int j) {
        int temp = a[i];
        a[i] = a[j];
        a[j] = temp;
    }
//    随机数生成
    private static int[] generateRandomArray(int size, int maxValue) {
        Random random = new Random(SEED);
        int[] a = new int[size];
        for (int i = 0; i < size; i++) {
            a[i] = random.nextInt(maxValue);
        }
        return a;
    }
    private static boolean isSorted(int[] a) {
        for (int i = 1; i < a.length; i++) {
            if (a[i] < a[i - 1]) {
                return false;
            }
        }
        return true;
    }
    /** 预热：先让 8 个算法各跑一次小数据，把 JIT 编译开销挡在正式计时之外 */
    private static void warmUp() {
        int[] warm = generateRandomArray(3000, MAX_VALUE);
        for (Sorter s : SORTERS) s.sort(Arrays.copyOf(warm, warm.length));
    }
    /** 打印运行环境（报告要求写 CPU、内存、操作系统） */
    private static void printEnvironment() {
        System.out.println("========== Run environment ==========");
        System.out.println("OS   : " + System.getProperty("os.name") + " "
            + System.getProperty("os.version") + " (" + System.getProperty("os.arch") + ")");
        System.out.println("CPU  : " + Runtime.getRuntime().availableProcessors()
            + " logical processors (CPU 型号请按实际填写)");
        long totalMem = ((com.sun.management.OperatingSystemMXBean)
            ManagementFactory.getOperatingSystemMXBean()).getTotalMemorySize();
        System.out.printf("RAM  : %.1f GB%n", totalMem / 1024.0 / 1024 / 1024);
        System.out.println("JVM  : " + System.getProperty("java.vm.name") + " "
            + System.getProperty("java.version"));
        System.out.println();
    }
    
    /** 按表 1 的格式打印结果（单位 ms） */
    private static void printTable() {
        System.out.println();
        System.out.println("Table 1  Performances of sorting (time in ms, same input for all algorithms)");
        System.out.printf("%-16s", "Algorithm");
        for (int n : SIZES) System.out.printf("%10d", n);   // 表头：各规模 N
        System.out.println();
        for (int i = 0; i < NAMES.length; i++) {            // 每个算法一行
            System.out.printf("%-16s", NAMES[i]);
            for (int j = 0; j < SIZES.length; j++) System.out.printf("%10.3f", TIMES[i][j]);
            System.out.println();
        }
        System.out.println();
        System.out.println("Note: Selection/Bubble/Insertion O(N^2), Shell O(N^1.5), "
            + "Merge/Quick O(NlogN), Bucket/Radix O(N)");
    }
    public static void main(String[] args) {
        printEnvironment();                 // 1. 打印运行环境，报告里直接抄
        warmUp();                           // 2. 预热 JVM，减小第一次运行的偏差
        System.out.println("Sorting, please wait ... "
            + "(N=100000 时选择/冒泡/插入排序各需要十几秒)");
        for (int j = 0; j < SIZES.length; j++) {              // 3. 逐个规模做实验
            int n = SIZES[j];
            int[] base = generateRandomArray(n, MAX_VALUE);                      // 同一 N 下所有算法共用这组数据（不计时）
            int[] answer = null;                              // 留第一个算法的结果做标准答案
            for (int i = 0; i < SORTERS.length; i++) {
                int[] a = Arrays.copyOf(base, n);             // 复制一份，复制过程不计入时间
                System.gc();                                  // 计时前回收垃圾，减少 GC 干扰
                long t0 = System.nanoTime();                  // 4. 开始计时
                SORTERS[i].sort(a);                           //    执行排序
                long t1 = System.nanoTime();                  //    结束计时
                TIMES[i][j] = (t1 - t0) / 1e6;                // 纳秒换算成毫秒
                if (answer == null) {                         // 校验正确性：已排序 + 结果一致
                    answer = a;
                    if (!isSorted(a)) System.out.println("  [警告] " + NAMES[i] + " 未排好序");
                } else if (!Arrays.equals(answer, a)) {
                    System.out.println("  [警告] " + NAMES[i] + " 结果与其它算法不一致");
                }
            }
            System.out.println("  N = " + n + " finished");
        }
        printTable();
    }
}
