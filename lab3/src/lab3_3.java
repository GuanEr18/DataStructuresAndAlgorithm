import java.io.IOException;
import java.nio.file.*;
import java.util.*;
// lab3_3: 用 TreeMap 统计英文文件中每个单词出现的次数
public class lab3_3 {
    // 候选相对路径：依次覆盖几种常见的工作目录起点
    // 项目根目录运行 -> "lab3/english_text.txt"；在 lab3 目录运行 -> "english_text.txt"
    private static final String[] CANDIDATES = {
        "english_text.txt",
        "lab3/english_text.txt",
        "src/english_text.txt",
        "../english_text.txt"
    };
    // 兜底路径：所有候选都不存在时，在这个位置自动创建一份样例文本
    private static final String FALLBACK = "lab3/english_text.txt";
    // 供自动创建使用的英文样例（故意包含重复单词与大小写混用，便于验证统计正确性）
    private static final String SAMPLE_TEXT = """
            the quick brown fox jumps over the lazy dog
            The dog barks and the fox runs again and again
            english text word count tree map java algorithm
            """;
    private static Path resolveFile(String[] args) throws IOException {
        // 情形 1：允许手动指定文件路径，提高通用性
        if (args.length > 0) {
            return Path.of(args[0]);
        }
        // 情形 2：多路径探测，避免因工作目录不同而抛 NoSuchFileException
        for (String candidate : CANDIDATES) {
            Path p = Path.of(candidate);
            if (Files.isRegularFile(p)) {
                return p;
            }
        }
        // 情形 3：自动创建样例文件（父目录不存在时先建目录）
        Path p = Path.of(FALLBACK);
        Path parent = p.toAbsolutePath().getParent();
        if (parent != null && Files.notExists(parent)) {
            Files.createDirectories(parent);
        }
        Files.writeString(p, SAMPLE_TEXT);
        System.out.println("[warn] 未找到英文文本，已自动生成样例文件：" + p.toAbsolutePath());
        return p;
    }
    public static void main(String[] args) throws IOException {
        // 定位文件：命令行参数 > 候选路径探测 > 自动创建样例文件
        Path file = resolveFile(args);
        System.out.println("Reading file: " + file.toAbsolutePath());
        // 读取全文内容（UTF-8）
        String text = Files.readString(file);
        // TreeMap 按键(单词)字典序自动排序，值为出现次数
        TreeMap<String, Integer> count = new TreeMap<>();
        // 按非字母字符切分成单词；转小写以忽略大小写；跳过空串
        for (String w : text.toLowerCase().split("[^a-z]+")) {
            if (!w.isEmpty()) {
                // merge：已有则 +1，没有则初始化为 1，一行完成计数
                count.merge(w, 1, Integer::sum);
            }
        }
        // 输出每个单词及其次数，以及不同单词总数
        count.forEach((word, num) -> System.out.printf("%s：%d%n", word, num));
        System.out.println("Distinct words: " + count.size());
        // 总词数（所有次数之和），用于快速核对分割结果是否合理
        System.out.println("Total words: " + count.values().stream().mapToInt(Integer::intValue).sum());
    }
}
