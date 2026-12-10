package com.matrixapp;

/**
 * Immutable representation of a two-dimensional matrix of {@code double} values.
 * <p>
 * The class stores an internal defensive copy of the array passed to the
 * constructor, therefore later modifications of the source array never affect
 * an already created matrix. In the same way {@link #getData()} hands out a
 * copy, so external code cannot change the matrix state behind its back.
 */
public class Matrix {
    private final double[][] data;
    private final int rows;
    private final int cols;

    /**
     * Creates a matrix from a rectangular two-dimensional array.
     * The incoming array is copied, not referenced.
     *
     * @param source two-dimensional array with matrix elements
     * @throws IllegalArgumentException if the array is {@code null}, empty,
     *         contains a {@code null} row or has rows of different length
     */
    public Matrix(double[][] source) {
        if (source == null || source.length == 0) {
            throw new IllegalArgumentException("Matrix data cannot be null or empty");
        }
        this.rows = source.length;
        this.cols = source[0].length;
        this.data = new double[rows][cols];
        for (int i = 0; i < rows; i++) {
            if (source[i] == null || source[i].length != cols) {
                throw new IllegalArgumentException(
                        String.format("Row %d has invalid length: expected %d, got %d",
                                i, cols, source[i] == null ? -1 : source[i].length));
            }
            System.arraycopy(source[i], 0, this.data[i], 0, cols);
        }
    }

    /**
     * Returns the number of rows of the matrix.
     * @return row count
     */
    public int getRows() {
        return rows;
    }

    /**
     * Returns the number of columns of the matrix.
     * @return column count
     */
    public int getCols() {
        return cols;
    }

    /**
     * Returns a copy of the internal data array.
     * Modifying the returned array does not change the matrix itself.
     *
     * @return two-dimensional copy of all matrix elements
     */
    public double[][] getData() {
        double[][] copy = new double[rows][cols];
        for (int i = 0; i < rows; i++) {
            System.arraycopy(data[i], 0, copy[i], 0, cols);
        }
        return copy;
    }

    /**
     * Returns a single matrix element.
     *
     * @param row zero-based row index
     * @param col zero-based column index
     * @return element at the requested position
     * @throws IndexOutOfBoundsException if either index is outside the matrix
     */
    public double get(int row, int col) {
        if (row < 0 || row >= rows || col < 0 || col >= cols) {
            throw new IndexOutOfBoundsException(
                    String.format("Indices [%d,%d] are out of matrix bounds %dx%d",
                            row, col, rows, cols));
        }
        return data[row][col];
    }

    /**
     * Builds a human-readable table where every element is printed
     * with the same fixed width, so columns stay aligned.
     *
     * @return formatted multi-line string representation
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                sb.append(String.format("%10.2f", data[i][j]));
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
