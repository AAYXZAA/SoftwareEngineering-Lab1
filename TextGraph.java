import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Random;
import java.util.Scanner;
// import java.util.Scanner;
import java.util.Set;

public class TextGraph {
    
    // 数据结构：有向图，采用嵌套哈希表实现邻接表
    private Map<String, Map<String, Integer>> adjList;
    private Random random;

    public TextGraph() {
        this.adjList = new HashMap<>();
        this.random = new Random();
    }

    private void addEdge(String src, String dest) {
        this.adjList.putIfAbsent(src, new HashMap<>());
        this.adjList.putIfAbsent(dest, new HashMap<>());
        Map<String, Integer> edges = this.adjList.get(src);
        edges.put(dest, edges.getOrDefault(dest, 0) + 1);
    }

    /**
     * 功能需求1：读取文件并构建有向图
     */
    public void buildGraph(String filePath) throws IOException {
        String content = new String(Files.readAllBytes(Paths.get(filePath)));
        content = content.replaceAll("[^a-zA-Z]", " ").toLowerCase();
        String[] words = content.split("\\s+");
        
        String prevWord = null;
        for (String currentWord : words) {
            if (currentWord.isEmpty()) {
                continue;
            }
            if (prevWord != null) {
                addEdge(prevWord, currentWord);
            }
            prevWord = currentWord;
        }
    }

    /**
     * 功能需求2：展示有向图
     */
    public void showDirectedGraph(TextGraph G) {
        System.out.println("\n----- Directed Graph Representation -----");
        for (Map.Entry<String, Map<String, Integer>> entry : G.adjList.entrySet()) {
            String src = entry.getKey();
            Map<String, Integer> edges = entry.getValue();
            
            if (edges.isEmpty()) {
                System.out.println(src + " -> [No outgoing edges]");
            } else {
                System.out.print(src + " -> ");
                StringBuilder sb = new StringBuilder();
                for (Map.Entry<String, Integer> edge : edges.entrySet()) {
                    sb.append(edge.getKey()).append("(w:").append(edge.getValue()).append("), ");
                }
                System.out.println(sb.substring(0, sb.length() - 2));
            }
        }
        System.out.println("-----------------------------------------\n");
        generateDotFile(G, "graph.dot");
    }

    private void generateDotFile(TextGraph G, String filename) {
        try (PrintWriter out = new PrintWriter(new FileWriter(filename))) {
            out.println("digraph G {");
            for (Map.Entry<String, Map<String, Integer>> entry : G.adjList.entrySet()) {
                String src = entry.getKey();
                for (Map.Entry<String, Integer> edge : entry.getValue().entrySet()) {
                    String dest = edge.getKey();
                    int weight = edge.getValue();
                    out.printf("    \"%s\" -> \"%s\" [label=\"%d\"];%n", src, dest, weight);
                }
            }
            out.println("}");
            System.out.println("[Notice] A Graphviz DOT file '" + filename + "' has been generated for external visualization.");
        } catch (IOException e) {
            System.err.println("Failed to generate DOT file: " + e.getMessage());
        }
    }

    /**
     * 功能需求3：查询桥接词
     */
    public String queryBridgeWords(String word1, String word2) {
        String w1 = word1.toLowerCase();
        String w2 = word2.toLowerCase();

        boolean hasW1 = this.adjList.containsKey(w1);
        boolean hasW2 = this.adjList.containsKey(w2);

        if (!hasW1 && !hasW2) {
            return "No \"" + w1 + "\" and \"" + w2 + "\" in the graph!";
        } else if (!hasW1) {
            return "No \"" + w1 + "\" in the graph!";
        } else if (!hasW2) {
            return "No \"" + w2 + "\" in the graph!";
        }

        List<String> bridgeWords = new ArrayList<>();
        Map<String, Integer> edgesFromW1 = this.adjList.get(w1);
        
        if (edgesFromW1 != null) {
            for (String w3 : edgesFromW1.keySet()) {
                Map<String, Integer> edgesFromW3 = this.adjList.get(w3);
                if (edgesFromW3 != null && edgesFromW3.containsKey(w2)) {
                    bridgeWords.add(w3);
                }
            }
        }

        if (bridgeWords.isEmpty()) {
            return "No bridge words from \"" + w1 + "\" to \"" + w2 + "\"!";
        } else if (bridgeWords.size() == 1) {
            return "The bridge words from \"" + w1 + "\" to \"" + w2 + "\" is: " + bridgeWords.get(0) + ".";
        } else {
            StringBuilder sb = new StringBuilder("The bridge words from \"" + w1 + "\" to \"" + w2 + "\" are: ");
            for (int i = 0; i < bridgeWords.size(); i++) {
                sb.append(bridgeWords.get(i));
                if (i < bridgeWords.size() - 2) {
                    sb.append(", ");
                } else if (i == bridgeWords.size() - 2) {
                    sb.append(", and ");
                }
            }
            sb.append(".");
            return sb.toString();
        }
    }

    /**
     * 功能需求4：根据桥接词生成新文本
     */
    public String generateNewText(String inputText) {
        if (inputText == null || inputText.trim().isEmpty()) {
            return "";
        }
        
        String cleanedText = inputText.replaceAll("[^a-zA-Z]", " ");
        String[] words = cleanedText.split("\\s+");
        
        if (words.length == 0) return "";
        if (words.length == 1) return words[0];

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < words.length - 1; i++) {
            String w1 = words[i];
            String w2 = words[i + 1];
            
            result.append(w1).append(" ");
            
            String lw1 = w1.toLowerCase();
            String lw2 = w2.toLowerCase();
            List<String> bridgeWords = new ArrayList<>();
            
            if (this.adjList.containsKey(lw1) && this.adjList.containsKey(lw2)) {
                Map<String, Integer> edgesFromW1 = this.adjList.get(lw1);
                if (edgesFromW1 != null) {
                    for (String w3 : edgesFromW1.keySet()) {
                        Map<String, Integer> edgesFromW3 = this.adjList.get(w3);
                        if (edgesFromW3 != null && edgesFromW3.containsKey(lw2)) {
                            bridgeWords.add(w3);
                        }
                    }
                }
            }
            
            if (!bridgeWords.isEmpty()) {
                int randomIndex = random.nextInt(bridgeWords.size());
                result.append(bridgeWords.get(randomIndex)).append(" ");
            }
        }
        
        result.append(words[words.length - 1]);
        
        return result.toString();
    }

    private static class NodeRecord {
        String word;
        int distance;

        NodeRecord(String word, int distance) {
            this.word = word;
            this.distance = distance;
        }
    }

    /**
     * 功能需求5：计算两个单词之间的最短路径
     */
    public String calcShortestPath(String word1, String word2) {
        String w1 = word1.toLowerCase();
        String w2 = word2.toLowerCase();

        if (!this.adjList.containsKey(w1) || !this.adjList.containsKey(w2)) {
            return "Error: One or both words do not exist in the graph.";
        }

        Map<String, Integer> dist = new HashMap<>();
        Map<String, String> prev = new HashMap<>();
        PriorityQueue<NodeRecord> pq = new PriorityQueue<>(Comparator.comparingInt(n -> n.distance));

        for (String node : this.adjList.keySet()) {
            dist.put(node, Integer.MAX_VALUE);
        }

        dist.put(w1, 0);
        pq.add(new NodeRecord(w1, 0));

        while (!pq.isEmpty()) {
            NodeRecord current = pq.poll();

            if (current.word.equals(w2)) {
                break;
            }

            if (current.distance > dist.get(current.word)) {
                continue;
            }

            Map<String, Integer> edges = this.adjList.get(current.word);
            if (edges != null) {
                for (Map.Entry<String, Integer> edge : edges.entrySet()) {
                    String neighbor = edge.getKey();
                    int weight = edge.getValue();
                    int newDist = dist.get(current.word) + weight;

                    if (newDist < dist.get(neighbor)) {
                        dist.put(neighbor, newDist);
                        prev.put(neighbor, current.word);
                        pq.add(new NodeRecord(neighbor, newDist));
                    }
                }
            }
        }

        if (dist.get(w2) == Integer.MAX_VALUE) {
            return "No path exists from \"" + w1 + "\" to \"" + w2 + "\".";
        }

        List<String> path = new ArrayList<>();
        String curr = w2;
        while (curr != null) {
            path.add(curr);
            curr = prev.get(curr);
        }
        Collections.reverse(path);

        StringBuilder sb = new StringBuilder("Shortest Path: ");
        for (int i = 0; i < path.size(); i++) {
            sb.append(path.get(i));
            if (i < path.size() - 1) {
                sb.append(" -> ");
            }
        }
        sb.append(" (Total Weight: ").append(dist.get(w2)).append(")");
        
        return sb.toString();
    }

    /**
     * 功能需求6：计算节点重要度 (PageRank)
     */
    public Double calPageRank(String word) {
        String target = word.toLowerCase();
        if (!this.adjList.containsKey(target)) {
            return null;
        }

        int n = this.adjList.size();
        double d = 0.85;
        double epsilon = 1e-5;
        int maxIterations = 100;

        Map<String, Double> pr = new HashMap<>();
        Map<String, Integer> outDegreeSum = new HashMap<>();
        Map<String, Map<String, Integer>> reverseAdjList = new HashMap<>();

        for (String node : this.adjList.keySet()) {
            pr.put(node, 1.0 / n);
            outDegreeSum.put(node, 0);
            reverseAdjList.put(node, new HashMap<>());
        }

        for (Map.Entry<String, Map<String, Integer>> entry : this.adjList.entrySet()) {
            String src = entry.getKey();
            int currentOutDegree = 0;
            for (Map.Entry<String, Integer> edge : entry.getValue().entrySet()) {
                String dest = edge.getKey();
                int weight = edge.getValue();
                currentOutDegree += weight;
                reverseAdjList.get(dest).put(src, weight);
            }
            outDegreeSum.put(src, currentOutDegree);
        }

        for (int i = 0; i < maxIterations; i++) {
            Map<String, Double> nextPr = new HashMap<>();
            double maxDiff = 0.0;

            for (String node : this.adjList.keySet()) {
                double sum = 0.0;
                Map<String, Integer> inEdges = reverseAdjList.get(node);
                
                for (Map.Entry<String, Integer> inEdge : inEdges.entrySet()) {
                    String src = inEdge.getKey();
                    int weight = inEdge.getValue();
                    sum += pr.get(src) * ((double) weight / outDegreeSum.get(src));
                }

                double newPrValue = (1.0 - d) / n + d * sum;
                nextPr.put(node, newPrValue);
                maxDiff = Math.max(maxDiff, Math.abs(newPrValue - pr.get(node)));
            }

            pr = nextPr;
            if (maxDiff < epsilon) {
                break;
            }
        }

        return pr.get(target);
    }

    /**
     * 功能需求7：基于图结构的随机游走算法
     * @return 游走路径节点的字符串形式
     */
    public String randomWalk() {
        if (this.adjList.isEmpty()) {
            return "Error: Graph is empty.";
        }

        // 1. 获取所有节点集合并随机选择起点
        List<String> nodes = new ArrayList<>(this.adjList.keySet());
        String current = nodes.get(random.nextInt(nodes.size()));

        List<String> path = new ArrayList<>();
        // 用于记录已访问的边，格式设计为 "src->dest"
        Set<String> visitedEdges = new HashSet<>();

        // 2. 开始游走迭代
        while (true) {
            path.add(current);
            Map<String, Integer> edges = this.adjList.get(current);

            // 终止条件1：当前节点没有出边
            if (edges == null || edges.isEmpty()) {
                break;
            }

            // 获取所有相邻节点列表，使用均匀概率随机抽取下一个节点
            List<String> neighbors = new ArrayList<>(edges.keySet());
            String nextNode = neighbors.get(random.nextInt(neighbors.size()));

            String edgeSignature = current + "->" + nextNode;

            // 终止条件2：如果该边已被访问过，则记录终点并终止
            if (visitedEdges.contains(edgeSignature)) {
                path.add(nextNode);
                break;
            }

            // 记录该边并进入下一个节点
            visitedEdges.add(edgeSignature);
            current = nextNode;
        }

        // 3. 格式化输出结果并可选写入文件
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < path.size(); i++) {
            sb.append(path.get(i));
            if (i < path.size() - 1) {
                sb.append(" -> ");
            }
        }
        
        String resultStr = sb.toString();
        
        // 自动将结果持久化至本地文件
        try (PrintWriter out = new PrintWriter(new FileWriter("random_walk_output.txt"))) {
            out.println(resultStr);
            System.out.println("[Notice] The random walk path has been saved to 'random_walk_output.txt'.");
        } catch (IOException e) {
            System.err.println("Failed to write random walk result to file: " + e.getMessage());
        }
        
        return resultStr;
    }

   /**
     * 完整交互式主程序入口 (支持多次手动输入与用例全覆盖)
     */
    public static void main(String[] args) {
        TextGraph graph = new TextGraph();
        Scanner scanner = new Scanner(System.in);
        
        System.out.print("Enter the file path (e.g., Easy Test.txt): ");
        String filePath = scanner.nextLine();
        
        try {
            graph.buildGraph(filePath);
            System.out.println("Graph built successfully!\n");
            
            // 开启交互式测试循环
            while (true) {
                System.out.println("\n========== 功能测试菜单 ==========");
                System.out.println("1. 展示有向图 (showDirectedGraph)");
                System.out.println("2. 查询桥接词 (queryBridgeWords) - 可测试3个用例");
                System.out.println("3. 生成新文本 (generateNewText) - 可测试3个用例");
                System.out.println("4. 计算最短路径 (calcShortestPath)");
                System.out.println("5. 计算PageRank (calPageRank)");
                System.out.println("6. 随机游走 (randomWalk)");
                System.out.println("0. 退出测试");
                System.out.print("请选择要测试的功能编号: ");
                
                String choice = scanner.nextLine();
                if ("0".equals(choice)) {
                    System.out.println("测试结束，退出程序。");
                    break;
                }
                
                switch (choice) {
                    case "1":
                        graph.showDirectedGraph(graph);
                        break;
                    case "2":
                        System.out.print("请输入第一个单词 (word1): ");
                        String w1 = scanner.nextLine();
                        System.out.print("请输入第二个单词 (word2): ");
                        String w2 = scanner.nextLine();
                        System.out.println("结果: " + graph.queryBridgeWords(w1, w2));
                        break;
                    case "3":
                        System.out.print("请输入一段文本: ");
                        String text = scanner.nextLine();
                        System.out.println("结果: " + graph.generateNewText(text));
                        break;
                    case "4":
                        System.out.print("请输入起点单词: ");
                        String start = scanner.nextLine();
                        System.out.print("请输入终点单词: ");
                        String end = scanner.nextLine();
                        System.out.println("结果: " + graph.calcShortestPath(start, end));
                        break;
                    case "5":
                        System.out.print("请输入要查询重要度的单词: ");
                        String prWord = scanner.nextLine();
                        Double pr = graph.calPageRank(prWord);
                        if (pr != null) {
                            System.out.printf("结果: PageRank值为 %.5f%n", pr);
                        } else {
                            System.out.println("结果: 图中不存在该单词。");
                        }
                        break;
                    case "6":
                        System.out.println("结果:\n" + graph.randomWalk());
                        break;
                    default:
                        System.out.println("无效的输入，请重新选择。");
                }
            }
        } catch (Exception e) {
            System.err.println("发生异常: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }
}