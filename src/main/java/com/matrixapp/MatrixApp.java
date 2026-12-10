package com.matrixapp;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.IOException;

/**
 * Entry point of the matrix application.
 * <p>
 * The application supports two modes:
 * <ul>
 *     <li>no arguments - the graphical window opens (Swing);</li>
 *     <li>two arguments - console mode: paths to two text files holding the
 *     matrices. The program loads them, performs all supported operations and
 *     prints the report to the console and log files.</li>
 * </ul>
 */
public class MatrixApp {
    private static final Logger logger = LogManager.getLogger(MatrixApp.class);

    /**
     * Application entry point.
     *
     * @param args optional: two file paths for console mode
     */
    public static void main(String[] args) {
        logger.info("Application is starting");
        logger.debug("Arguments: {}", (Object) args);

        if (args.length == 2) {
            runConsole(args[0], args[1]);
        } else if (args.length == 0) {
            logger.info("No arguments provided, opening graphical interface");
            MatrixWindow.launch();
        } else {
            logger.error("Expected 0 or 2 arguments but got {}", args.length);
            logger.info("Window mode: java -jar matrix-calculator.jar (no arguments)");
            logger.info("Console mode: java -jar matrix-calculator.jar <file1> <file2>");
        }
    }

    /**
     * Console mode: loads both matrices and runs the full operations report.
     */
    private static void runConsole(String filePath1, String filePath2) {
        logger.info("Processing files: {} and {}", filePath1, filePath2);

        try {
            Matrix matrixA = MatrixLoader.load(filePath1);
            Matrix matrixB = MatrixLoader.load(filePath2);

            logger.info("Matrices are ready: A={}x{}, B={}x{}",
                    matrixA.getRows(), matrixA.getCols(),
                    matrixB.getRows(), matrixB.getCols());

            printSummary(matrixA, matrixB);
            runAllOperations(matrixA, matrixB);

        } catch (IOException e) {
            logger.error("File reading error for files {} or {}: {}", filePath1, filePath2, e.getMessage(), e);
        } catch (IllegalArgumentException e) {
            logger.warn("Data format error: {}", e.getMessage());
        }
    }

    /**
     * Prints a short header with the dimensions of both matrices.
     */
    private static void printSummary(Matrix a, Matrix b) {
        StringBuilder info = new StringBuilder();
        info.append("=".repeat(50)).append("\n");
        info.append("MATRIX INFORMATION:\n");
        info.append(String.format("Matrix A: %d x %d%n", a.getRows(), a.getCols()));
        info.append(String.format("Matrix B: %d x %d%n", b.getRows(), b.getCols()));
        info.append("=".repeat(50)).append("\n");
        logger.info("\n{}", info.toString());
    }

    /**
     * Runs every supported operation in a fixed order, catching shape
     * validation errors so one failing operation does not stop the others.
     */
    private static void runAllOperations(Matrix a, Matrix b) {
        logger.info("\nCALCULATION RESULTS:");

        executeOperation("ADDITION", () -> MatrixMath.add(a, b));
        executeOperation("SUBTRACTION (A - B)", () -> MatrixMath.subtract(a, b));
        executeOperation("MULTIPLICATION", () -> MatrixMath.multiply(a, b));
        executeDeterminant("DETERMINANT OF MATRIX A", a);
        executeDeterminant("DETERMINANT OF MATRIX B", b);
    }

    /**
     * Executes a matrix-matrix operation and logs the resulting matrix.
     */
    private static void executeOperation(String operationName, MatrixOperation operation) {
        logger.debug("About to execute: {}", operationName);
        logger.info("\n{}:", operationName);
        try {
            Matrix result = operation.execute();
            logger.info("{}", result.toString());
            logger.info("Operation '{}' completed successfully", operationName);
        } catch (IllegalArgumentException e) {
            logger.warn("Cannot perform operation '{}': {}", operationName, e.getMessage());
        }
    }

    /**
     * Calculates the determinant and logs it with two decimal digits.
     */
    private static void executeDeterminant(String operationName, Matrix matrix) {
        logger.info("\n{}:", operationName);
        try {
            double determinant = MatrixMath.determinant(matrix);
            // Log4j2 has no "%.2f" template support, so the value is
            // formatted explicitly through String.format.
            logger.info("Result: {}", String.format("%.2f", determinant));
        } catch (IllegalArgumentException e) {
            logger.warn("Cannot calculate {}: {}", operationName, e.getMessage());
        }
    }

    /**
     * Functional interface describing any operation that produces a matrix.
     */
    @FunctionalInterface
    private interface MatrixOperation {
        Matrix execute();
    }
}
