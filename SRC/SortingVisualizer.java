import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class SortingVisualizer extends JPanel {

    private int[] array;
    private final int BAR_WIDTH = 35;
    private final int PANEL_HEIGHT = 350;

    // highlight indices
    private int highlight1 = -1;
    private int highlight2 = -1;

    // control animation speed
    private int delay = 250;

    public SortingVisualizer() {
        randomizeArray();
        setBackground(new Color(30, 30, 30)); // dark background
    }

    // generate random array
    public void randomizeArray() {
        Random rand = new Random();
        array = new int[12];
        for (int i = 0; i < array.length; i++) {
            array[i] = rand.nextInt(PANEL_HEIGHT - 50) + 50;
        }
        repaint();
    }

    // draw bars with values
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int x = 40;
        for (int i = 0; i < array.length; i++) {
            int value = array[i];

            // highlights
            if (i == highlight1) g.setColor(Color.RED);
            else if (i == highlight2) g.setColor(Color.GREEN);
            else g.setColor(new Color(100, 149, 237));

            g.fillRoundRect(x, PANEL_HEIGHT - value, BAR_WIDTH, value, 10, 10);

            // border
            g.setColor(Color.WHITE);
            g.drawRoundRect(x, PANEL_HEIGHT - value, BAR_WIDTH, value, 10, 10);

            // value on top
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 14));
            g.drawString(String.valueOf(value), x + 5, PANEL_HEIGHT - value - 5);

            x += BAR_WIDTH + 15;
        }
    }

    // highlight helper
    private void highlight(int i, int j) throws InterruptedException {
        highlight1 = i;
        highlight2 = j;
        repaint();
        Thread.sleep(delay);
        highlight1 = highlight2 = -1;
        repaint();
    }

    // ---------------- Sorting Algorithms ----------------

    public void bubbleSort() throws InterruptedException {
        for (int i = 0; i < array.length - 1; i++) {
            for (int j = 0; j < array.length - i - 1; j++) {
                highlight(j, j + 1);
                if (array[j] > array[j + 1]) {
                    int temp = array[j];
                    array[j] = array[j + 1];
                    array[j + 1] = temp;
                }
                repaint();
                Thread.sleep(delay);
            }
        }
    }

    public void selectionSort() throws InterruptedException {
        for (int i = 0; i < array.length - 1; i++) {
            int minIndex = i;
            for (int j = i + 1; j < array.length; j++) {
                highlight(minIndex, j);
                if (array[j] < array[minIndex]) {
                    minIndex = j;
                }
            }
            int temp = array[i];
            array[i] = array[minIndex];
            array[minIndex] = temp;
            repaint();
            Thread.sleep(delay);
        }
    }

    public void insertionSort() throws InterruptedException {
        for (int i = 1; i < array.length; i++) {
            int key = array[i];
            int j = i - 1;
            while (j >= 0 && array[j] > key) {
                highlight(j, j + 1);
                array[j + 1] = array[j];
                j--;
                repaint();
                Thread.sleep(delay);
            }
            array[j + 1] = key;
            repaint();
            Thread.sleep(delay);
        }
    }

    public void mergeSort(int left, int right) throws InterruptedException {
        if (left < right) {
            int mid = (left + right) / 2;
            mergeSort(left, mid);
            mergeSort(mid + 1, right);
            merge(left, mid, right);
        }
    }

    private void merge(int left, int mid, int right) throws InterruptedException {
        int n1 = mid - left + 1;
        int n2 = right - mid;

        int[] L = new int[n1];
        int[] R = new int[n2];

        System.arraycopy(array, left, L, 0, n1);
        System.arraycopy(array, mid + 1, R, 0, n2);

        int i = 0, j = 0, k = left;
        while (i < n1 && j < n2) {
            highlight(left + i, mid + 1 + j);
            if (L[i] <= R[j]) {
                array[k++] = L[i++];
            } else {
                array[k++] = R[j++];
            }
            repaint();
            Thread.sleep(delay);
        }
        while (i < n1) {
            array[k++] = L[i++];
            repaint();
            Thread.sleep(delay);
        }
        while (j < n2) {
            array[k++] = R[j++];
            repaint();
            Thread.sleep(delay);
        }
    }

    public void quickSort(int low, int high) throws InterruptedException {
        if (low < high) {
            int pi = partition(low, high);
            quickSort(low, pi - 1);
            quickSort(pi + 1, high);
        }
    }

    private int partition(int low, int high) throws InterruptedException {
        int pivot = array[high];
        int i = (low - 1);

        for (int j = low; j < high; j++) {
            highlight(j, high);
            if (array[j] < pivot) {
                i++;
                int temp = array[i];
                array[i] = array[j];
                array[j] = temp;
            }
            repaint();
            Thread.sleep(delay);
        }
        int temp = array[i + 1];
        array[i + 1] = array[high];
        array[high] = temp;
        repaint();
        Thread.sleep(delay);

        return i + 1;
    }

    // ---------------- Main UI ----------------
    public static void main(String[] args) {
        JFrame frame = new JFrame("Sorting Visualizer");
        SortingVisualizer panel = new SortingVisualizer();

        // buttons panel
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setBackground(new Color(45, 45, 45));

        JButton randomizeBtn = new JButton("🎲 Randomize");
        JButton bubbleBtn = new JButton("🔵 Bubble Sort");
        JButton selectionBtn = new JButton("🟢 Selection Sort");
        JButton insertionBtn = new JButton("🟠 Insertion Sort");
        JButton mergeBtn = new JButton("🟣 Merge Sort");
        JButton quickBtn = new JButton("🔴 Quick Sort");

        Font btnFont = new Font("Arial", Font.BOLD, 14);
        for (JButton btn : new JButton[]{randomizeBtn, bubbleBtn, selectionBtn, insertionBtn, mergeBtn, quickBtn}) {
            btn.setFont(btnFont);
            buttonsPanel.add(btn);
        }

        // description area
        JTextArea descriptionArea = new JTextArea(6, 80);
        descriptionArea.setEditable(false);
        descriptionArea.setFont(new Font("Arial", Font.PLAIN, 14));
        descriptionArea.setBackground(new Color(20, 20, 20));
        descriptionArea.setForeground(Color.WHITE);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(descriptionArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("📘 Algorithm Explanation"));

        frame.setLayout(new BorderLayout());
        frame.add(buttonsPanel, BorderLayout.NORTH);
        frame.add(panel, BorderLayout.CENTER);
        frame.add(scrollPane, BorderLayout.SOUTH);

        frame.setSize(950, 600);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);

        // button actions
        randomizeBtn.addActionListener(e -> panel.randomizeArray());

        bubbleBtn.addActionListener(e -> {
            descriptionArea.setText("🔵 Bubble Sort:\n"
                    + "• Repeatedly compare adjacent elements.\n"
                    + "• Swap if they are in the wrong order.\n"
                    + "• Largest element 'bubbles up' each pass.\n");
            new Thread(() -> {
                try { panel.bubbleSort(); } catch (InterruptedException ex) { ex.printStackTrace(); }
            }).start();
        });

        selectionBtn.addActionListener(e -> {
            descriptionArea.setText("🟢 Selection Sort:\n"
                    + "• Find the smallest element in the unsorted part.\n"
                    + "• Swap it with the first unsorted element.\n"
                    + "• Move boundary of sorted/unsorted section.\n");
            new Thread(() -> {
                try { panel.selectionSort(); } catch (InterruptedException ex) { ex.printStackTrace(); }
            }).start();
        });

        insertionBtn.addActionListener(e -> {
            descriptionArea.setText("🟠 Insertion Sort:\n"
                    + "• Take one element from unsorted part.\n"
                    + "• Insert it into the correct position in the sorted part.\n"
                    + "• Repeat until all elements are sorted.\n");
            new Thread(() -> {
                try { panel.insertionSort(); } catch (InterruptedException ex) { ex.printStackTrace(); }
            }).start();
        });

        mergeBtn.addActionListener(e -> {
            descriptionArea.setText("🟣 Merge Sort:\n"
                    + "• Divide array into two halves.\n"
                    + "• Recursively sort each half.\n"
                    + "• Merge the two sorted halves together.\n");
            new Thread(() -> {
                try { panel.mergeSort(0, panel.array.length - 1); } catch (InterruptedException ex) { ex.printStackTrace(); }
            }).start();
        });

        quickBtn.addActionListener(e -> {
            descriptionArea.setText("🔴 Quick Sort:\n"
                    + "• Pick a pivot element.\n"
                    + "• Partition array around pivot.\n"
                    + "• Recursively apply quick sort to partitions.\n");
            new Thread(() -> {
                try { panel.quickSort(0, panel.array.length - 1); } catch (InterruptedException ex) { ex.printStackTrace(); }
            }).start();
        });
    }
}




