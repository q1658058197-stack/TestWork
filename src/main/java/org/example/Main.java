package org.example;

import org.apache.pdfbox.multipdf.PDFMergerUtility;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;

public class Main {
    private static final String DEFAULT_OUTPUT_PATH = "E:\\merged-output.pdf";

    private final JTextArea selectedFilesArea = new JTextArea(10, 50);
    private final JTextField outputPathField = new JTextField();
    private final JLabel statusLabel = new JLabel("\u5c31\u7eea");
    private File[] selectedPdfFiles = new File[0];

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            setSystemLookAndFeel();
            new Main().createAndShowGui();
        });
    }

    private static void setSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }

    private void createAndShowGui() {
        JFrame frame = new JFrame("PDF\u5408\u5e76\u5de5\u5177");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));

        selectedFilesArea.setEditable(false);
        selectedFilesArea.setLineWrap(true);
        selectedFilesArea.setWrapStyleWord(true);

        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.add(new JLabel("\u5df2\u9009\u62e9\u7684 PDF \u6587\u4ef6\uff08\u81f3\u5c11 2 \u4e2a\uff09\uff1a"), BorderLayout.NORTH);
        inputPanel.add(new JScrollPane(selectedFilesArea), BorderLayout.CENTER);

        JPanel inputButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton choosePdfButton = new JButton("\u9009\u62e9 PDF");
        JButton clearButton = new JButton("\u6e05\u7a7a\u5217\u8868");
        inputButtonsPanel.add(choosePdfButton);
        inputButtonsPanel.add(clearButton);
        inputPanel.add(inputButtonsPanel, BorderLayout.SOUTH);

        JPanel outputPanel = new JPanel(new BorderLayout(5, 5));
        outputPanel.add(new JLabel("\u8f93\u51fa PDF \u8def\u5f84\uff1a"), BorderLayout.NORTH);
        outputPathField.setText(DEFAULT_OUTPUT_PATH);
        outputPanel.add(outputPathField, BorderLayout.CENTER);

        JButton chooseOutputButton = new JButton("\u9009\u62e9\u8f93\u51fa\u4f4d\u7f6e");
        JPanel outputButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        outputButtonPanel.add(chooseOutputButton);
        outputPanel.add(outputButtonPanel, BorderLayout.SOUTH);

        JButton mergeButton = new JButton("\u5f00\u59cb\u5408\u5e76");

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        centerPanel.add(inputPanel);
        centerPanel.add(outputPanel);

        JPanel southPanel = new JPanel(new BorderLayout(5, 5));
        southPanel.add(mergeButton, BorderLayout.CENTER);
        southPanel.add(statusLabel, BorderLayout.SOUTH);

        frame.add(centerPanel, BorderLayout.CENTER);
        frame.add(southPanel, BorderLayout.SOUTH);

        choosePdfButton.addActionListener(event -> choosePdfFiles(frame));
        clearButton.addActionListener(event -> clearSelectedFiles());
        chooseOutputButton.addActionListener(event -> chooseOutputFile(frame));
        mergeButton.addActionListener(event -> mergePdfs(frame));

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void choosePdfFiles(JFrame parentFrame) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("\u9009\u62e9\u8981\u5408\u5e76\u7684 PDF \u6587\u4ef6");
        fileChooser.setMultiSelectionEnabled(true);
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);

        int result = fileChooser.showOpenDialog(parentFrame);
        if (result != JFileChooser.APPROVE_OPTION) {
            setStatus("\u53d6\u6d88\u9009\u62e9 PDF");
            return;
        }

        selectedPdfFiles = fileChooser.getSelectedFiles();
        StringBuilder builder = new StringBuilder();
        for (File file : selectedPdfFiles) {
            builder.append(file.getAbsolutePath()).append(System.lineSeparator());
        }
        selectedFilesArea.setText(builder.toString());
        setStatus("\u5df2\u9009\u62e9 " + selectedPdfFiles.length + " \u4e2a PDF \u6587\u4ef6");
    }

    private void clearSelectedFiles() {
        selectedPdfFiles = new File[0];
        selectedFilesArea.setText("");
        setStatus("\u5df2\u6e05\u7a7a\u5217\u8868");
    }

    private void chooseOutputFile(JFrame parentFrame) {
        JFileChooser fileChooser = new JFileChooser(new File("E:\\"));
        fileChooser.setDialogTitle("\u9009\u62e9\u8f93\u51fa PDF \u4fdd\u5b58\u4f4d\u7f6e");
        fileChooser.setSelectedFile(new File(DEFAULT_OUTPUT_PATH));

        int result = fileChooser.showSaveDialog(parentFrame);
        if (result != JFileChooser.APPROVE_OPTION) {
            setStatus("\u53d6\u6d88\u9009\u62e9\u8f93\u51fa\u8def\u5f84");
            return;
        }

        File selectedFile = fileChooser.getSelectedFile();
        String outputPath = selectedFile.getAbsolutePath();
        if (!outputPath.toLowerCase().endsWith(".pdf")) {
            outputPath += ".pdf";
        }
        outputPathField.setText(outputPath);
        setStatus("\u8f93\u51fa\u8def\u5f84\u5df2\u8bbe\u7f6e");
    }

    private void mergePdfs(JFrame parentFrame) {
        setStatus("\u5df2\u70b9\u51fb\u201c\u5f00\u59cb\u5408\u5e76\u201d");
        System.out.println("merge button clicked");

        if (selectedPdfFiles.length < 2) {
            JOptionPane.showMessageDialog(
                    parentFrame,
                    "\u8bf7\u81f3\u5c11\u9009\u62e9 2 \u4e2a PDF \u6587\u4ef6\u3002",
                    "\u63d0\u793a",
                    JOptionPane.WARNING_MESSAGE
            );
            setStatus("\u5408\u5e76\u672a\u6267\u884c\uff1aPDF \u6587\u4ef6\u4e0d\u8db3 2 \u4e2a");
            return;
        }

        String outputPath = outputPathField.getText().trim();
        if (outputPath.isEmpty()) {
            outputPath = DEFAULT_OUTPUT_PATH;
            outputPathField.setText(outputPath);
        }

        if (!outputPath.toLowerCase().endsWith(".pdf")) {
            outputPath += ".pdf";
            outputPathField.setText(outputPath);
        }

        File outputFile = new File(outputPath);
        File parentDirectory = outputFile.getAbsoluteFile().getParentFile();

        if (parentDirectory == null || !parentDirectory.exists() || !parentDirectory.isDirectory()) {
            JOptionPane.showMessageDialog(
                    parentFrame,
                    "\u8f93\u51fa\u76ee\u5f55\u4e0d\u5b58\u5728\uff0c\u8bf7\u68c0\u67e5\u8def\u5f84\uff1a\n" + outputPath,
                    "\u8f93\u51fa\u5931\u8d25",
                    JOptionPane.ERROR_MESSAGE
            );
            setStatus("\u5408\u5e76\u672a\u6267\u884c\uff1a\u8f93\u51fa\u76ee\u5f55\u4e0d\u5b58\u5728");
            return;
        }

        if (!parentDirectory.canWrite()) {
            JOptionPane.showMessageDialog(
                    parentFrame,
                    "\u8f93\u51fa\u76ee\u5f55\u6ca1\u6709\u5199\u5165\u6743\u9650\uff1a\n" + parentDirectory.getAbsolutePath(),
                    "\u8f93\u51fa\u5931\u8d25",
                    JOptionPane.ERROR_MESSAGE
            );
            setStatus("\u5408\u5e76\u672a\u6267\u884c\uff1a\u8f93\u51fa\u76ee\u5f55\u4e0d\u53ef\u5199");
            return;
        }

        PDFMergerUtility mergerUtility = new PDFMergerUtility();
        mergerUtility.setDestinationFileName(outputFile.getAbsolutePath());

        try {
            for (File file : selectedPdfFiles) {
                if (!file.exists() || !file.isFile()) {
                    JOptionPane.showMessageDialog(
                            parentFrame,
                            "\u8f93\u5165\u6587\u4ef6\u4e0d\u5b58\u5728\uff1a\n" + file.getAbsolutePath(),
                            "\u8f93\u5165\u9519\u8bef",
                            JOptionPane.ERROR_MESSAGE
                    );
                    setStatus("\u5408\u5e76\u672a\u6267\u884c\uff1a\u8f93\u5165\u6587\u4ef6\u4e0d\u5b58\u5728");
                    return;
                }
                mergerUtility.addSource(file);
            }

            setStatus("\u6b63\u5728\u5408\u5e76...");
            mergerUtility.mergeDocuments(null);

            if (outputFile.exists() && outputFile.isFile() && outputFile.length() > 0) {
                JOptionPane.showMessageDialog(
                    parentFrame,
                    "\u5408\u5e76\u6210\u529f\u3002\n\u8f93\u51fa\u6587\u4ef6\uff1a\n" + outputFile.getAbsolutePath(),
                    "\u6210\u529f",
                    JOptionPane.INFORMATION_MESSAGE
                );
                setStatus("\u5408\u5e76\u6210\u529f\uff1a" + outputFile.getAbsolutePath());
            } else {
                JOptionPane.showMessageDialog(
                    parentFrame,
                    "\u7a0b\u5e8f\u6267\u884c\u5b8c\u6210\uff0c\u4f46\u6ca1\u6709\u68c0\u6d4b\u5230\u8f93\u51fa\u6587\u4ef6\u3002\n\u8bf7\u68c0\u67e5\u8def\u5f84\uff1a\n" + outputFile.getAbsolutePath(),
                    "\u8f93\u51fa\u5931\u8d25",
                    JOptionPane.ERROR_MESSAGE
                );
                setStatus("\u5408\u5e76\u5931\u8d25\uff1a\u672a\u68c0\u6d4b\u5230\u8f93\u51fa\u6587\u4ef6");
            }
        } catch (IOException exception) {
            JOptionPane.showMessageDialog(
                parentFrame,
                "\u5408\u5e76\u5931\u8d25\uff1a\n" + exception.getMessage(),
                "\u9519\u8bef",
                JOptionPane.ERROR_MESSAGE
            );
            setStatus("\u5408\u5e76\u5931\u8d25\uff1a" + exception.getClass().getSimpleName());
            exception.printStackTrace();
        }
    }

    private void setStatus(String status) {
        statusLabel.setText(status);
        System.out.println(status);
    }
}
