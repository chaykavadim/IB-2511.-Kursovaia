package com.matrixapp;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;

/**
 * Graphical user interface of the calculator (Swing).
 * <p>
 * The window is split into three panels: matrix A, matrix B and the result
 * area. Each matrix panel contains a button that opens a standard file
 * chooser, a short description of the loaded file and a read-only text area
 * where the matrix is displayed. Once both matrices are loaded the operation
 * buttons become active; every result is appended to the result area.
 * <p>
 * All mathematical work is delegated to {@link MatrixMath}, file parsing to
 * {@link MatrixLoader}, so the window itself contains no calculations - it
 * only validates input and renders outcomes.
 */
public class MatrixWindow extends JFrame {
    private static final Logger logger = LogManager.getLogger(MatrixWindow.class);
    private static final Font MONO = new Font(Font.MONOSPACED, Font.PLAIN, 14);

    private final JTextArea matrixAText = createReadonlyArea();
    private final JTextArea matrixBText = createReadonlyArea();
    private final JTextArea resultText = createReadonlyArea();
    private final JLabel fileAInfo = new JLabel("Файл не выбран");
    private final JLabel fileBInfo = new JLabel("Файл не выбран");

    private final JButton addBtn = new JButton("Сложение (A + B)");
    private final JButton subtractBtn = new JButton("Вычитание (A - B)");
    private final JButton multiplyBtn = new JButton("Умножение (A x B)");
    private final JButton detABtn = new JButton("Определитель A");
    private final JButton detBBtn = new JButton("Определитель B");
    private final JButton clearBtn = new JButton("Очистить результат");

    private Matrix matrixA;
    private Matrix matrixB;

    /** Creates the window, builds the layout and wires all event handlers. */
    public MatrixWindow() {
        super("Калькулятор матриц");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        add(buildMatrixPanel(), BorderLayout.CENTER);
        add(buildOperationPanel(), BorderLayout.SOUTH);

        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        updateOperationButtons();
        pack();
        setSize(Math.max(getWidth(), 1240), Math.max(getHeight(), 660));
        setLocationRelativeTo(null);

        logger.info("Graphical interface is ready");
    }

    /**
     * Shows the window on the event dispatch thread.
     */
    public static void launch() {
        SwingUtilities.invokeLater(() -> new MatrixWindow().setVisible(true));
    }

    /** Left/right part of the window: file chooser button, file info, matrix view. */
    private JPanel buildMatrixPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 8, 8));
        panel.add(buildSingleMatrixPanel("Матрица A", "Открыть файл матрицы A...", fileAInfo, matrixAText, true));
        panel.add(buildSingleMatrixPanel("Матрица B", "Открыть файл матрицы B...", fileBInfo, matrixBText, false));

        JPanel resultBlock = new JPanel(new BorderLayout(5, 5));
        resultBlock.setBorder(BorderFactory.createTitledBorder("Результат"));
        resultBlock.add(new JScrollPane(resultText), BorderLayout.CENTER);
        panel.add(resultBlock);
        return panel;
    }

    /** Builds one matrix block with its title, open button and text area. */
    private JPanel buildSingleMatrixPanel(String title, String buttonLabel, JLabel info, JTextArea area, boolean first) {
        JPanel block = new JPanel(new BorderLayout(5, 5));
        block.setBorder(BorderFactory.createTitledBorder(title));

        JButton openBtn = new JButton(buttonLabel);
        openBtn.addActionListener(e -> chooseMatrixFile(first));
        info.setFont(info.getFont().deriveFont(12f));

        JPanel top = new JPanel(new BorderLayout(5, 5));
        top.add(openBtn, BorderLayout.WEST);
        top.add(info, BorderLayout.CENTER);

        block.add(top, BorderLayout.NORTH);
        block.add(new JScrollPane(area), BorderLayout.CENTER);
        return block;
    }

    /** Bottom toolbar with one button per supported operation. */
    private JPanel buildOperationPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 3, 6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Операции"));

        addBtn.addActionListener(e -> runMatrixOperation("Сложение (A + B)", MatrixMath::add));
        subtractBtn.addActionListener(e -> runMatrixOperation("Вычитание (A - B)", MatrixMath::subtract));
        multiplyBtn.addActionListener(e -> runMatrixOperation("Умножение (A x B)", MatrixMath::multiply));
        detABtn.addActionListener(e -> showDeterminant("Определитель матрицы A", matrixA));
        detBBtn.addActionListener(e -> showDeterminant("Определитель матрицы B", matrixB));
        clearBtn.addActionListener(e -> {
            resultText.setText("");
            logger.debug("Result area cleared");
        });

        panel.add(addBtn);
        panel.add(subtractBtn);
        panel.add(multiplyBtn);
        panel.add(detABtn);
        panel.add(detBBtn);
        panel.add(clearBtn);
        return panel;
    }

    /**
     * Opens a file chooser, loads the selected file into matrix A or B and
     * shows its content in the corresponding text area.
     */
    private void chooseMatrixFile(boolean first) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(first ? "Выбор файла матрицы A" : "Выбор файла матрицы B");
        chooser.setFileFilter(new FileNameExtensionFilter("Текстовые файлы (*.txt)", "txt"));
        int choice = chooser.showOpenDialog(this);
        if (choice != JFileChooser.APPROVE_OPTION) {
            logger.debug("File dialog cancelled (matrix {})", first ? "A" : "B");
            return;
        }
        loadMatrixFile(chooser.getSelectedFile(), first);
    }

    /**
     * Loads the given file into matrix A or B, refreshes the view and the
     * state of the operation buttons. Errors are shown in a dialog.
     *
     * @param file  text file with the matrix
     * @param first {@code true} for matrix A, {@code false} for matrix B
     */
    public void loadMatrixFile(File file, boolean first) {
        try {
            Matrix matrix = MatrixLoader.load(file.getAbsolutePath());
            if (first) {
                matrixA = matrix;
                matrixAText.setText(matrix.toString());
                fileAInfo.setText(file.getName() + "  (" + matrix.getRows() + "x" + matrix.getCols() + ")");
            } else {
                matrixB = matrix;
                matrixBText.setText(matrix.toString());
                fileBInfo.setText(file.getName() + "  (" + matrix.getRows() + "x" + matrix.getCols() + ")");
            }
            updateOperationButtons();
            logger.info("Matrix {} loaded from {}", first ? "A" : "B", file.getName());
        } catch (IOException e) {
            logger.error("Cannot read file {}: {}", file.getName(), e.getMessage(), e);
            showError("Не удалось прочитать файл:\n" + e.getMessage());
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid matrix data in {}: {}", file.getName(), e.getMessage());
            showError("Файл не является корректной матрицей:\n" + e.getMessage());
        }
    }

    /**
     * Runs an operation that produces a matrix, appends the outcome to the
     * result area or reports a validation problem in a dialog.
     */
    private void runMatrixOperation(String title, java.util.function.BinaryOperator<Matrix> operation) {
        logger.info("GUI operation requested: {}", title);
        try {
            Matrix result = operation.apply(matrixA, matrixB);
            appendResult(title, result.toString());
            logger.info("GUI operation '{}' finished successfully", title);
        } catch (IllegalArgumentException e) {
            logger.warn("GUI operation '{}' failed: {}", title, e.getMessage());
            showError("Операция '" + title + "' невозможна:\n" + e.getMessage());
        }
    }

    /**
     * Calculates the determinant and appends it to the result area.
     */
    private void showDeterminant(String title, Matrix matrix) {
        logger.info("GUI operation requested: {}", title);
        try {
            double det = MatrixMath.determinant(matrix);
            appendResult(title, String.format("%.4f%n", det));
            logger.info("GUI operation '{}' finished: {}", title, det);
        } catch (IllegalArgumentException e) {
            logger.warn("GUI operation '{}' failed: {}", title, e.getMessage());
            showError("Операция '" + title + "' невозможна:\n" + e.getMessage());
        }
    }

    /** Appends one operation outcome to the shared result area. */
    private void appendResult(String title, String body) {
        resultText.append("=== " + title + " ===\n");
        resultText.append(body);
        resultText.append("\n");
        // Keep the latest result visible.
        resultText.setCaretPosition(resultText.getDocument().getLength());
    }

    /** Enables operation buttons only when the required matrices are loaded. */
    private void updateOperationButtons() {
        boolean bothLoaded = matrixA != null && matrixB != null;
        addBtn.setEnabled(bothLoaded);
        subtractBtn.setEnabled(bothLoaded);
        multiplyBtn.setEnabled(bothLoaded);
        detABtn.setEnabled(matrixA != null);
        detBBtn.setEnabled(matrixB != null);
        clearBtn.setEnabled(true);
    }

    /** Shows a standardized error dialog. */
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    /** Creates an area used to display matrices and results. */
    private static JTextArea createReadonlyArea() {
        JTextArea area = new JTextArea(10, 32);
        area.setEditable(false);
        area.setFont(MONO);
        area.setLineWrap(false);
        return area;
    }
}
