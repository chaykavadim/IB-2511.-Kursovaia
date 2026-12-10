package com.matrixapp;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Stateless utility class with all mathematical operations of the application.
 * <p>
 * Every method is static and takes already created {@link Matrix} instances.
 * Operations that require equal shapes validate their arguments first and
 * throw {@link IllegalArgumentException} with a readable description when the
 * matrices do not fit together.
 */
public class MatrixMath {
    private static final Logger logger = LogManager.getLogger(MatrixMath.class);

    /**
     * Performs element-wise addition of two matrices.
     *
     * @param a first matrix
     * @param b second matrix
     * @return a new matrix where every element equals {@code a[i][j] + b[i][j]}
     * @throws IllegalArgumentException when the shapes of the matrices differ
     */
    public static Matrix add(Matrix a, Matrix b) {
        logger.info("Addition requested");
        logger.debug("Shapes: A {}x{}, B {}x{}",
                a.getRows(), a.getCols(), b.getRows(), b.getCols());

        requireSameDimensions(a, b, "addition");

        double[][] result = new double[a.getRows()][a.getCols()];
        for (int i = 0; i < a.getRows(); i++) {
            for (int j = 0; j < a.getCols(); j++) {
                result[i][j] = a.get(i, j) + b.get(i, j);
            }
        }

        logger.debug("Addition finished");
        return new Matrix(result);
    }

    /**
     * Performs element-wise subtraction: {@code a - b}.
     *
     * @param a minuend matrix
     * @param b subtrahend matrix
     * @return a new matrix where every element equals {@code a[i][j] - b[i][j]}
     * @throws IllegalArgumentException when the shapes of the matrices differ
     */
    public static Matrix subtract(Matrix a, Matrix b) {
        logger.info("Subtraction requested");
        logger.debug("Shapes: A {}x{}, B {}x{}",
                a.getRows(), a.getCols(), b.getRows(), b.getCols());

        requireSameDimensions(a, b, "subtraction");

        double[][] result = new double[a.getRows()][a.getCols()];
        for (int i = 0; i < a.getRows(); i++) {
            for (int j = 0; j < a.getCols(); j++) {
                result[i][j] = a.get(i, j) - b.get(i, j);
            }
        }

        logger.debug("Subtraction finished");
        return new Matrix(result);
    }

    /**
     * Performs standard matrix multiplication {@code a * b}.
     * <p>
     * The number of columns of {@code a} must match the number of rows of
     * {@code b}; the result then has the shape {@code a.rows x b.cols}.
     *
     * @param a left factor
     * @param b right factor
     * @return product of the two matrices
     * @throws IllegalArgumentException when inner dimensions do not match
     */
    public static Matrix multiply(Matrix a, Matrix b) {
        logger.info("Multiplication requested");
        logger.debug("Shapes: A {}x{}, B {}x{}",
                a.getRows(), a.getCols(), b.getRows(), b.getCols());

        if (a.getCols() != b.getRows()) {
            String errorMsg = String.format(
                    "Incompatible sizes for multiplication: %dx%d and %dx%d",
                    a.getRows(), a.getCols(), b.getRows(), b.getCols());
            logger.error(errorMsg);
            throw new IllegalArgumentException(errorMsg);
        }

        double[][] result = new double[a.getRows()][b.getCols()];
        for (int i = 0; i < a.getRows(); i++) {
            for (int j = 0; j < b.getCols(); j++) {
                double sum = 0;
                for (int k = 0; k < a.getCols(); k++) {
                    sum += a.get(i, k) * b.get(k, j);
                }
                result[i][j] = sum;
            }
        }

        logger.debug("Multiplication finished");
        return new Matrix(result);
    }

    /**
     * Calculates the determinant of a square matrix.
     * <p>
     * The computation uses the Laplace expansion along the first row
     * (see {@link #laplaceDeterminant}), which is easy to read and perfectly
     * suitable for the small matrices processed by this application.
     *
     * @param matrix square matrix
     * @return determinant value
     * @throws IllegalArgumentException when the matrix is not square
     */
    public static double determinant(Matrix matrix) {
        logger.info("Determinant requested");
        logger.debug("Matrix size: {}x{}", matrix.getRows(), matrix.getCols());

        if (matrix.getRows() != matrix.getCols()) {
            logger.error("Determinant needs a square matrix, got {}x{}",
                    matrix.getRows(), matrix.getCols());
            throw new IllegalArgumentException("Matrix must be square for determinant calculation");
        }

        double det = laplaceDeterminant(matrix.getData());
        logger.info("Determinant calculated: {}", det);
        return det;
    }

    /**
     * Recursive Laplace expansion along the first row. Base cases are the
     * 1x1 matrix (the element itself) and the 2x2 matrix (cross rule).
     */
    private static double laplaceDeterminant(double[][] matrix) {
        int n = matrix.length;
        logger.trace("Determinant of a {}x{} sub-matrix", n, n);

        if (n == 1) {
            return matrix[0][0];
        }
        if (n == 2) {
            return matrix[0][0] * matrix[1][1] - matrix[0][1] * matrix[1][0];
        }

        double det = 0;
        for (int i = 0; i < n; i++) {
            double[][] minor = buildMinor(matrix, 0, i);
            double minorDet = laplaceDeterminant(minor);
            // Sign alternates with the column position: +, -, +, -, ...
            double term = Math.pow(-1, i) * matrix[0][i] * minorDet;
            det += term;
            logger.trace("Column {}: sign factor {} * element {} * minor {} = {}",
                    i, Math.pow(-1, i), matrix[0][i], minorDet, term);
        }

        logger.trace("Sub-determinant result: {}", det);
        return det;
    }

    /**
     * Builds the minor of the matrix: a copy without the given row and column.
     */
    private static double[][] buildMinor(double[][] matrix, int excludedRow, int excludedCol) {
        int n = matrix.length;
        double[][] minor = new double[n - 1][n - 1];

        int rowIndex = 0;
        for (int i = 0; i < n; i++) {
            if (i == excludedRow) {
                continue;
            }

            int colIndex = 0;
            for (int j = 0; j < n; j++) {
                if (j == excludedCol) {
                    continue;
                }
                minor[rowIndex][colIndex++] = matrix[i][j];
            }
            rowIndex++;
        }

        logger.trace("Minor for ({}, {}) is a {}x{} matrix",
                excludedRow, excludedCol, minor.length, minor[0].length);
        return minor;
    }

    /**
     * Validates that both matrices have identical shapes.
     */
    private static void requireSameDimensions(Matrix a, Matrix b, String operation) {
        if (a.getRows() != b.getRows() || a.getCols() != b.getCols()) {
            String errorMsg = String.format(
                    "Incompatible sizes for %s: %dx%d and %dx%d",
                    operation, a.getRows(), a.getCols(), b.getRows(), b.getCols());
            logger.error(errorMsg);
            throw new IllegalArgumentException(errorMsg);
        }
        logger.debug("Shapes match for {}: {}x{}", operation, a.getRows(), a.getCols());
    }
}
