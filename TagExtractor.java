import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.*;

public class TagExtractor extends JFrame {

    private JLabel fileLabel;
    private JTextArea outputArea;
    private TreeMap<String, Integer> tagMap;
    private TreeSet<String> stopWords;

    public TagExtractor() {
        tagMap = new TreeMap<>();
        stopWords = new TreeSet<>();

        setTitle("Tag Extractor");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 500);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new GridLayout(3, 1));

        fileLabel = new JLabel("No file selected.");
        topPanel.add(fileLabel);

        JButton loadStopWords = new JButton("Load Stop Words File");
        loadStopWords.addActionListener(e -> loadStopWords());
        topPanel.add(loadStopWords);

        JButton loadText = new JButton("Load Text File and Extract Tags");
        loadText.addActionListener(e -> loadTextFile());
        topPanel.add(loadText);

        add(topPanel, BorderLayout.NORTH);

        outputArea = new JTextArea();
        outputArea.setEditable(false);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        JButton saveButton = new JButton("Save Tags to File");
        saveButton.addActionListener(e -> saveTagsToFile());
        add(saveButton, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void loadStopWords() {
        JFileChooser chooser = new JFileChooser(System.getProperty("user.dir"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            stopWords.clear();
            try (Scanner scanner = new Scanner(file)) {
                while (scanner.hasNextLine()) {
                    stopWords.add(scanner.nextLine().trim().toLowerCase());
                }
                JOptionPane.showMessageDialog(this, "Stop words loaded: " + stopWords.size());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error reading stop words file.");
            }
        }
    }

    private void loadTextFile() {
        JFileChooser chooser = new JFileChooser(System.getProperty("user.dir"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            fileLabel.setText("File: " + file.getName());
            tagMap.clear();
            try (Scanner scanner = new Scanner(file)) {
                while (scanner.hasNext()) {
                    String word = scanner.next().replaceAll("[^a-zA-Z]", "").toLowerCase();
                    if (!word.isEmpty() && !stopWords.contains(word)) {
                        tagMap.put(word, tagMap.getOrDefault(word, 0) + 1);
                    }
                }
                displayTags();
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error reading text file.");
            }
        }
    }

    private void displayTags() {
        outputArea.setText("");
        for (Map.Entry<String, Integer> entry : tagMap.entrySet()) {
            outputArea.append(entry.getKey() + ": " + entry.getValue() + "\n");
        }
    }

    private void saveTagsToFile() {
        if (tagMap.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No tags to save.");
            return;
        }
        JFileChooser chooser = new JFileChooser(System.getProperty("user.dir"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try (PrintWriter writer = new PrintWriter(file)) {
                for (Map.Entry<String, Integer> entry : tagMap.entrySet()) {
                    writer.println(entry.getKey() + ": " + entry.getValue());
                }
                JOptionPane.showMessageDialog(this, "Tags saved to " + file.getName());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error saving file.");
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TagExtractor::new);
    }
}