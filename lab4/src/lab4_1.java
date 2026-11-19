import java.util.LinkedList;
import java.util.List;

public class lab4_1 {
    // ============================================================
    // Lab4 Hashing —— 第 1 题
    // 输入 {4371,1223,6173,4199,4344,9679,1989}, h(x) = x % 11
    //  (i)   分离链接
    //  (ii)  线性探测f(i)=i
    //  (iii) 平方探测f(i)=f(i-1)+2i-1
    //  (iv)  双散列f(i)=i*h2(x),h2(x)=7-(x%7)
    //  (v)   带再散列(rehashing)的开放地址散列表
    // 数据都是非负 int,因此Integer.hashCode()就是元素本身,
    // 于是myhash(x)=x%tableSize,与题目的h(x)=x%11一致。
    // ============================================================
    enum ProbeType {
        QUADRATIC,  // f(i)=f(i-1)+2i-1
        LINEAR, // f(i)=i
        DOUBLE  // f(i)=i*h2(x)
    }
//    分离链接
    static class SeparateChainingHashTable<AnyType> {
        private static final int DEFAULT_TABLE_SIZE = 11;
        private List<AnyType>[] theLists;   // 桶数组，每格都是一个链表
        private int currentSize;
        public SeparateChainingHashTable() {
            this(DEFAULT_TABLE_SIZE);
        }
//        表长取不小于 size 的最小素数 分布均匀
        public SeparateChainingHashTable(int size) {
            theLists = (List<AnyType>[]) new List[nextPrime(size)];
            for (int i = 0; i < theLists.length; i++) {
                theLists[i] = new LinkedList<AnyType>();
            }
        }
        public void insert(AnyType item) {
            List<AnyType> whichList = theLists[myhash(item)];
            if(!whichList.contains(item)){
                whichList.add(item);
                if(++currentSize > theLists.length) {
                    rehash();
                }
            }
        }
//        只扫描这个元素对应的那条链表
        public boolean contains(AnyType item) {
            return theLists[myhash(item)].contains(item);
        }
        private void rehash() {
            List<AnyType>[] oldLists = theLists;
            theLists = (List<AnyType>[]) new List[nextPrime(oldLists.length * 2)];
            for(int i=0;i<theLists.length;i++)
                theLists[i] = new LinkedList<AnyType>();
            for (int i = 0; i < oldLists.length; i++)
                for (AnyType item : oldLists[i])
                    insert(item);
        }
        private int myhash(AnyType item) {
            int hashVal = item.hashCode() % theLists.length;
            hashVal %= theLists.length;
            if(hashVal < 0)
                hashVal += theLists.length;
            return hashVal;
        }
        public void printTable() {
            for(int i=0;i< theLists.length;i++)
                System.out.println("["+i+"]->"+theLists[i]);
        }
    }
    /* ============================================================
     * 开放地址法散列表
     *   数组 + HashEntry{element, isActive}, 元素个数超过表长一半再散列。
     * 仅把探测步长参数化, 用来实现线性探测 / 平方探测 / 双散列。
     * ============================================================ */
    static class QuadraticProbingHashTable<AnyType> {
        private static class HashEntry<AnyType> {
            public AnyType element;
            public boolean isActive;
            public HashEntry(AnyType e, boolean i) {
                element = e;
                isActive = i;
            }
        }
        private static final int DEFAULT_TABLE_SIZE = 11;
        private HashEntry<AnyType>[] array; //散列表数组
        private int currentSize;
        private final ProbeType probeType;
        private boolean autoRehash=false;
        private boolean trace=false;
        public QuadraticProbingHashTable(ProbeType probeType) {
            this(probeType, DEFAULT_TABLE_SIZE);
        }
        public QuadraticProbingHashTable(ProbeType probeType, int size) {
            this.probeType = probeType;
            allocateArray(size);
        }
        private void allocateArray(int arraySize) {
            array=new HashEntry[nextPrime(arraySize)];
            currentSize=0;
            for (int i=0; i<array.length; i++)
                array[i]=null;
        }
        public void setAutoRehash(boolean flag) {this.autoRehash=flag;}
        public void setTrace(boolean flag) {this.trace=flag;}
        public int size() {return currentSize;}
        public int tableSize() {return array.length;}
        public void insert(AnyType item) {
            int currentPos = findPos(item);
            if(isActive(currentPos)) return;
            array[currentPos] = new HashEntry<>(item, true);
            currentSize++;
            if(autoRehash && currentSize >= array.length/2)
                rehash();
            if(trace) printTable();
        }
//        找到这个单元之后查看是否有效
        public boolean contains(AnyType item) {
            return isActive(findPos(item));
        }
        private int findPos(AnyType item) {
            int offset = 1;
            int step=secondHash(item);
            int currentPos = myhash(item);
            while (array[currentPos] != null && !array[currentPos].element.equals(item)) {
                if(probeType == ProbeType.LINEAR)
                    currentPos++;
                else if(probeType == ProbeType.QUADRATIC) {
                    currentPos += offset;  // Compute ith probe
                    offset+=2;
                }
                else{currentPos += step;}
                currentPos%=array.length;
            }
            return currentPos;
        }
        private void rehash() {
            HashEntry<AnyType>[] oldArray = array;
            allocateArray(oldArray.length * 2); //建立新表，其实size会自动清空
            currentSize = 0;
            boolean oldTrace=trace;
            trace=false;
            for (HashEntry<AnyType> entry : oldArray)
                if (entry != null && entry.isActive)
                    insert(entry.element);
            trace=oldTrace;
        }
//        判断这个下表下面是不是放着有有效元素
        private boolean isActive(int currentPos) {
            return array[currentPos] != null && array[currentPos].isActive;
        }
        private int myhash(AnyType item) {
            int hashVal = item.hashCode() % array.length;
            hashVal %= array.length;
            if(hashVal < 0)
                hashVal += array.length;
            return hashVal;
        }
        private int secondHash(AnyType item) {
            int r=item.hashCode()%7;
            if(r<0) r+=7;
            return 7-r;
        }
        public void printTable() {
            System.out.println("(table size="+array.length+",n="+currentSize+")");
            for (int i = 0; i < array.length; i++) {
                boolean occupied = array[i] != null && array[i].isActive;
                System.out.printf("[%2d]%s%n", i, occupied ? String.valueOf(array[i].element) : "-");
            }
        }
    }
    private static int nextPrime(int n) {
        if(n%2==0) n++;
        while(!isPrime(n)) n+=2;
        return n;
    }
    private static boolean isPrime(int n) {
        if(n<=1) return false;
        if(n<=3) return true;
        if(n%2==0 || n%3==0) return false;
        for(int i=5; i*i<=n; i+=6)
            if(n%i==0 || n%(i+2)==0)
                return false;
        return true;
    }
    public static void main(String[] args) {
        int[] data = {4371, 1223, 6173, 4199, 4344, 9679, 1989};
        System.out.println("Input data : 4371 1223 6173 4199 4344 9679 1989");
        System.out.print("h(x)=x%11  : ");
        for (int x : data)
            System.out.print(x + "->" + (x % 11) + "  ");
        System.out.println();
        System.out.print("h2(x)=7-(x%7): ");
        for (int x : data)
            System.out.print(x + "->" + (7 - x % 7) + "  ");
        System.out.println();
        // ---------------- (i) 分离链接法 ----------------
        System.out.println();
        System.out.println("(i) Separate chaining hash table (table size = 11)");
        long t0 = System.nanoTime();                          // 开始计时
        SeparateChainingHashTable<Integer> chain = new SeparateChainingHashTable<>(11);
        for (int x : data)                                    // 依次插入给定序列
            chain.insert(x);
        long t1 = System.nanoTime();
        chain.printTable();
        System.out.println("  insert time: " + (t1 - t0) + " ns");
        // ---------------- (ii) 线性探测 ----------------
        System.out.println();
        System.out.println("(ii) Open addressing, linear probing f(i) = i (table size = 11)");
        t0 = System.nanoTime();
        QuadraticProbingHashTable<Integer> linear =
            new QuadraticProbingHashTable<>(ProbeType.LINEAR,11);
        for (int x : data)
            linear.insert(x);
        t1 = System.nanoTime();
        linear.printTable();
        System.out.println("  insert time: " + (t1 - t0) + " ns");
        // ---------------- (iii) 平方探测 ----------------
        System.out.println();
        System.out.println("(iii) Open addressing, quadratic probing f(i)=f(i-1)+2i-1 (table size = 11)");
        t0 = System.nanoTime();
        QuadraticProbingHashTable<Integer> quadratic =
            new QuadraticProbingHashTable<>(ProbeType.QUADRATIC,11);
        for (int x : data)
            quadratic.insert(x);
        t1 = System.nanoTime();
        quadratic.printTable();
        System.out.println("  insert time: " + (t1 - t0) + " ns");
        // ---------------- (iv) 双散列 ----------------
        System.out.println();
        System.out.println("(iv) Open addressing, double hashing h2(x)=7-(x%7), f(i)=i*h2(x) (table size = 11)");
        t0 = System.nanoTime();
        QuadraticProbingHashTable<Integer> doubleHash =
            new QuadraticProbingHashTable<>(ProbeType.DOUBLE,11);
        for (int x : data)
            doubleHash.insert(x);
        t1 = System.nanoTime();
        doubleHash.printTable();
        System.out.println("insert time:" + (t1 - t0) + " ns");
        // ---------------- (v) 再散列 ----------------
        System.out.println();
        System.out.println("(v) Open addressing with rehashing (start size 11, rehash when n > tableSize/2)");
        t0 = System.nanoTime();
        QuadraticProbingHashTable<Integer> rehashTable =
            new QuadraticProbingHashTable<>(ProbeType.QUADRATIC,11);
        rehashTable.setAutoRehash(true);                      // 打开"自动再散列"
        rehashTable.setTrace(true);                           // 每插一个就打印整张表
        for (int x : data) {
            System.out.println("insert " + x);
            rehashTable.insert(x);
        }
        rehashTable.setTrace(false);
        t1 = System.nanoTime();
        System.out.println("  final table size=" + rehashTable.tableSize()
            + ", n = " + rehashTable.size());
        System.out.println("insert time:" + (t1 - t0) + " ns");
    }
}

