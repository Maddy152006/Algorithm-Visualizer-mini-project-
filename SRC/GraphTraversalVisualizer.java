import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class GraphTraversalVisualizer extends JPanel {
    private Map<Integer, List<Integer>> graph;
    private Set<Integer> visited;
    private Queue<Integer> bfsQueue;
    private Stack<Integer> dfsStack;
    private int currentNode = -1;
    private boolean isBFS = true;

    public GraphTraversalVisualizer(Map<Integer, List<Integer>> graph) {
        this.graph = graph;
        this.visited = new HashSet<>();
        this.bfsQueue = new LinkedList<>();
        this.dfsStack = new Stack<>();
        setPreferredSize(new Dimension(800, 600));
        setBackground(new Color(30, 30, 40)); // dark background
    }

    public void setGraph(Map<Integer, List<Integer>> newGraph) {
        this.graph = newGraph;
        visited.clear();
        repaint();
    }

    public void startTraversal(boolean bfs) {
        this.isBFS = bfs;
        visited.clear();
        bfsQueue.clear();
        dfsStack.clear();
        currentNode = -1;

        if (bfs) bfsQueue.add(0); // start BFS at root
        else dfsStack.push(0);    // start DFS at root

        javax.swing.Timer timer = new javax.swing.Timer(1000, e -> {
            if (isBFS && !bfsQueue.isEmpty()) {
                currentNode = bfsQueue.poll();
                if (!visited.contains(currentNode)) {
                    visited.add(currentNode);
                    bfsQueue.addAll(graph.get(currentNode));
                }
            } else if (!isBFS && !dfsStack.isEmpty()) {
                currentNode = dfsStack.pop();
                if (!visited.contains(currentNode)) {
                    visited.add(currentNode);
                    List<Integer> neighbors = graph.get(currentNode);
                    Collections.reverse(neighbors); // so order looks natural
                    for (int neighbor : neighbors) {
                        dfsStack.push(neighbor);
                    }
                }
            } else {
                ((javax.swing.Timer) e.getSource()).stop(); // traversal finished
            }
            repaint();
        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int radius = 250;
        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;

        int n = graph.size();
        Point[] positions = new Point[n];

        // place nodes in a circle
        for (int i = 0; i < n; i++) {
            double angle = 2 * Math.PI * i / n;
            int x = (int) (centerX + radius * Math.cos(angle));
            int y = (int) (centerY + radius * Math.sin(angle));
            positions[i] = new Point(x, y);
        }

        // draw edges
        g2d.setStroke(new BasicStroke(2));
        g2d.setColor(Color.LIGHT_GRAY);
        for (int u = 0; u < n; u++) {
            for (int v : graph.get(u)) {
                g2d.drawLine(positions[u].x, positions[u].y, positions[v].x, positions[v].y);
            }
        }

        // draw nodes
        for (int i = 0; i < n; i++) {
            if (visited.contains(i)) g2d.setColor(new Color(0, 180, 100));
            else g2d.setColor(new Color(200, 50, 50));
            if (i == currentNode) g2d.setColor(new Color(50, 150, 250)); // highlight current

            g2d.fillOval(positions[i].x - 20, positions[i].y - 20, 40, 40);
            g2d.setColor(Color.WHITE);
            g2d.drawString(String.valueOf(i), positions[i].x - 5, positions[i].y + 5);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Default Tree Graph (1 root node with children)
            Map<Integer, List<Integer>> treeGraph = new HashMap<>();
            treeGraph.put(0, Arrays.asList(1, 2, 3)); // root
            treeGraph.put(1, Arrays.asList(0, 4, 5));
            treeGraph.put(2, Arrays.asList(0, 6));
            treeGraph.put(3, Arrays.asList(0));
            treeGraph.put(4, Arrays.asList(1));
            treeGraph.put(5, Arrays.asList(1));
            treeGraph.put(6, Arrays.asList(2));

            GraphTraversalVisualizer panel = new GraphTraversalVisualizer(treeGraph);

            JFrame frame = new JFrame("Graph Traversal Visualizer");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(panel, BorderLayout.CENTER);

            JPanel controls = new JPanel();
            JButton bfsBtn = new JButton("Start BFS");
            JButton dfsBtn = new JButton("Start DFS");

            // Graph selector (only 2 options now)
            String[] graphOptions = {"Tree Graph", "Cyclic Graph"};
            JComboBox<String> graphSelector = new JComboBox<>(graphOptions);

            // Explanation text area
            JTextArea explanationArea = new JTextArea(7, 60);
            explanationArea.setEditable(false);
            explanationArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
            explanationArea.setBackground(new Color(240, 240, 240));
            JScrollPane scrollPane = new JScrollPane(explanationArea);

            // Button actions
            bfsBtn.addActionListener(e -> {
                explanationArea.setText("🔹 Breadth-First Search (BFS):\n"
                        + "• Start at the root node.\n"
                        + "• Visit all neighbors before going deeper.\n"
                        + "• Uses a Queue (FIFO).\n"
                        + "• Finds shortest paths in unweighted graphs.");
                panel.startTraversal(true);
            });

            dfsBtn.addActionListener(e -> {
                explanationArea.setText("🔹 Depth-First Search (DFS):\n"
                        + "• Start at the root node.\n"
                        + "• Go as deep as possible before backtracking.\n"
                        + "• Uses a Stack (LIFO).\n"
                        + "• Explores all paths fully.");
                panel.startTraversal(false);
            });

            // Graph selection action
            graphSelector.addActionListener(e -> {
                String choice = (String) graphSelector.getSelectedItem();
                Map<Integer, List<Integer>> newGraph = new HashMap<>();

                if (choice.equals("Tree Graph")) {
                    newGraph.put(0, Arrays.asList(1, 2, 3)); // root
                    newGraph.put(1, Arrays.asList(0, 4, 5));
                    newGraph.put(2, Arrays.asList(0, 6));
                    newGraph.put(3, Arrays.asList(0));
                    newGraph.put(4, Arrays.asList(1));
                    newGraph.put(5, Arrays.asList(1));
                    newGraph.put(6, Arrays.asList(2));
                } else if (choice.equals("Cyclic Graph")) {
                    newGraph.put(0, Arrays.asList(1, 2));
                    newGraph.put(1, Arrays.asList(0, 3, 4));
                    newGraph.put(2, Arrays.asList(0, 5, 6));
                    newGraph.put(3, Arrays.asList(1, 6));
                    newGraph.put(4, Arrays.asList(1, 5));
                    newGraph.put(5, Arrays.asList(2, 4, 6));
                    newGraph.put(6, Arrays.asList(2, 3, 5)); // cycle connections
                }

                panel.setGraph(newGraph);
            });

            controls.add(bfsBtn);
            controls.add(dfsBtn);
            controls.add(new JLabel("Choose Graph:"));
            controls.add(graphSelector);

            frame.add(controls, BorderLayout.NORTH);
            frame.add(scrollPane, BorderLayout.SOUTH);

            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}


