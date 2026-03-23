package org.example;

import com.aspose.words.Document;
import com.aspose.words.SaveFormat;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;

public class MainWord {
    private static final String DEFAULT_OUTPUT_PATH = "E:\\word-output.pdf";

    private final JTextField inputPathField = new JTextField();
    private final JTextField outputPathField = new JTextField();
    private final JLabel statusLabel = new JLabel("就绪");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            setSystemLookAndFeel();
            new MainWord().createAndShowGui();
        });
    }

    private static void setSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }

    private void createAndShowGui() {
        JFrame frame = new JFrame("Word 转 PDF 工具");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout(10, 10));

        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.add(new JLabel("Word 文件路径："), BorderLayout.NORTH);
        inputPanel.add(inputPathField, BorderLayout.CENTER);
        JButton chooseWordButton = new JButton("选择 Word");
        JPanel inputButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        inputButtonPanel.add(chooseWordButton);
        inputPanel.add(inputButtonPanel, BorderLayout.SOUTH);

        JPanel outputPanel = new JPanel(new BorderLayout(5, 5));
        outputPanel.add(new JLabel("输出 PDF 路径："), BorderLayout.NORTH);
        outputPathField.setText(DEFAULT_OUTPUT_PATH);
        outputPanel.add(outputPathField, BorderLayout.CENTER);
        JButton chooseOutputButton = new JButton("选择输出位置");
        JPanel outputButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        outputButtonPanel.add(chooseOutputButton);
        outputPanel.add(outputButtonPanel, BorderLayout.SOUTH);

        JButton convertButton = new JButton("开始转换");

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        centerPanel.add(inputPanel);
        centerPanel.add(outputPanel);

        JPanel southPanel = new JPanel(new BorderLayout(5, 5));
        southPanel.add(convertButton, BorderLayout.CENTER);
        southPanel.add(statusLabel, BorderLayout.SOUTH);

        frame.add(centerPanel, BorderLayout.CENTER);
        frame.add(southPanel, BorderLayout.SOUTH);

        chooseWordButton.addActionListener(event -> chooseWordFile(frame));
        chooseOutputButton.addActionListener(event -> chooseOutputFile(frame));
        convertButton.addActionListener(event -> convertWordToPdf(frame));

        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void chooseWordFile(JFrame parentFrame) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("选择要转换的 Word 文件");
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setFileFilter(new FileNameExtensionFilter("Word 文件 (*.doc; *.docx)", "doc", "docx"));

        int result = fileChooser.showOpenDialog(parentFrame);
        if (result != JFileChooser.APPROVE_OPTION) {
            setStatus("取消选择 Word 文件");
            return;
        }

        File selectedFile = fileChooser.getSelectedFile();
        inputPathField.setText(selectedFile.getAbsolutePath());
        setStatus("已选择 Word 文件");
    }

    private void chooseOutputFile(JFrame parentFrame) {
        JFileChooser fileChooser = new JFileChooser(new File("E:\\"));
        fileChooser.setDialogTitle("选择输出 PDF 保存位置");
        fileChooser.setSelectedFile(new File(DEFAULT_OUTPUT_PATH));

        int result = fileChooser.showSaveDialog(parentFrame);
        if (result != JFileChooser.APPROVE_OPTION) {
            setStatus("取消选择输出路径");
            return;
        }

        File selectedFile = fileChooser.getSelectedFile();
        String outputPath = selectedFile.getAbsolutePath();
        if (!outputPath.toLowerCase().endsWith(".pdf")) {
            outputPath += ".pdf";
        }
        outputPathField.setText(outputPath);
        setStatus("输出路径已设置");
    }

    private void convertWordToPdf(JFrame parentFrame) {
        String inputPath = inputPathField.getText().trim();
        String outputPath = outputPathField.getText().trim();

        if (inputPath.isEmpty()) {
            JOptionPane.showMessageDialog(
                    parentFrame,
                    "请选择要转换的 Word 文件。",
                    "提示",
                    JOptionPane.WARNING_MESSAGE
            );
            setStatus("转换未执行：未选择 Word 文件");
            return;
        }

        File inputFile = new File(inputPath);
        if (!inputFile.exists() || !inputFile.isFile()) {
            JOptionPane.showMessageDialog(
                    parentFrame,
                    "输入文件不存在：\n" + inputFile.getAbsolutePath(),
                    "输入错误",
                    JOptionPane.ERROR_MESSAGE
            );
            setStatus("转换未执行：输入文件不存在");
            return;
        }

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
                    "输出目录不存在，请检查路径：\n" + outputPath,
                    "输出失败",
                    JOptionPane.ERROR_MESSAGE
            );
            setStatus("转换未执行：输出目录不存在");
            return;
        }

        if (!parentDirectory.canWrite()) {
            JOptionPane.showMessageDialog(
                    parentFrame,
                    "输出目录没有写入权限：\n" + parentDirectory.getAbsolutePath(),
                    "输出失败",
                    JOptionPane.ERROR_MESSAGE
            );
            setStatus("转换未执行：输出目录不可写");
            return;
        }

        try {
            setStatus("正在转换...");
            Document document = new Document(inputFile.getAbsolutePath());
            document.save(outputFile.getAbsolutePath(), SaveFormat.PDF);

            if (outputFile.exists() && outputFile.isFile() && outputFile.length() > 0) {
                JOptionPane.showMessageDialog(
                        parentFrame,
                        "转换成功。\n输出文件：\n" + outputFile.getAbsolutePath(),
                        "成功",
                        JOptionPane.INFORMATION_MESSAGE
                );
                setStatus("转换成功：" + outputFile.getAbsolutePath());
            } else {
                JOptionPane.showMessageDialog(
                        parentFrame,
                        "程序执行完成，但没有检测到输出文件。\n请检查路径：\n" + outputFile.getAbsolutePath(),
                        "输出失败",
                        JOptionPane.ERROR_MESSAGE
                );
                setStatus("转换失败：未检测到输出文件");
            }
        } catch (Exception exception) {
            JOptionPane.showMessageDialog(
                    parentFrame,
                    "转换失败：\n" + exception.getMessage(),
                    "错误",
                    JOptionPane.ERROR_MESSAGE
            );
            setStatus("转换失败：" + exception.getClass().getSimpleName());
            exception.printStackTrace();
        }
    }

    private void setStatus(String status) {
        statusLabel.setText(status);
        System.out.println(status);
    }
}
