import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Font;

public class MainVisualizer extends JFrame {

    public MainVisualizer() {
        setTitle("Algorithm Visualizer");
        setSize(420, 280);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Panel with title
        JPanel panel = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Choose an Algorithm Visualizer", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(title, BorderLayout.NORTH);

        // Buttons
        JButton sortingBtn = new JButton("Sorting Visualizer");
        JButton graphBtn = new JButton("Graph Traversal Visualizer");

        sortingBtn.setFont(new Font("Arial", Font.PLAIN, 16));
        graphBtn.setFont(new Font("Arial", Font.PLAIN, 16));

        // Button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(sortingBtn);
        buttonPanel.add(graphBtn);

        panel.add(buttonPanel, BorderLayout.CENTER);
        add(panel);

        // Actions: call the other classes' main methods to open their UIs
        sortingBtn.addActionListener(e -> {
            SwingUtilities.invokeLater(() -> SortingVisualizer.main(new String[0]));
            dispose(); // close main menu
        });

        graphBtn.addActionListener(e -> {
            SwingUtilities.invokeLater(() -> GraphTraversalVisualizer.main(new String[0]));
            dispose(); // close main menu
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainVisualizer().setVisible(true));
    }
}
