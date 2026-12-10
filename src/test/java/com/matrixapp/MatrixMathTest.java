package com.matrixapp;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link MatrixMath}: positive scenarios plus validation
 * checks for incompatible matrix shapes and non-square input.
 */
class MatrixMathTest {

    @Test
    void testAddMatrices_Success() {
        Matrix a = new Matrix(new double[][]{{1, 2}, {3, 4}});
        Matrix b = new Matrix(new double[][]{{5, 6}, {7, 8}});
        Matrix result = MatrixMath.add(a, b);
        assertArrayEquals(new double[][]{{6, 8}, {10, 12}}, result.getData());
    }

    @Test
    void testAddMatrices_DifferentSizes_ThrowsException() {
        Matrix a = new Matrix(new double[][]{{1, 2}});
        Matrix b = new Matrix(new double[][]{{1, 2, 3}});
        assertThrows(IllegalArgumentException.class, () -> {
            MatrixMath.add(a, b);
        });
    }

    @Test
    void testSubtractMatrices_Success() {
        Matrix a = new Matrix(new double[][]{{5, 6}, {7, 8}});
        Matrix b = new Matrix(new double[][]{{1, 2}, {3, 4}});
        Matrix result = MatrixMath.subtract(a, b);
        assertArrayEquals(new double[][]{{4, 4}, {4, 4}}, result.getData());
    }

    @Test
    void testMultiplyMatrices_Success() {
        Matrix a = new Matrix(new double[][]{{1, 2}, {3, 4}});
        Matrix b = new Matrix(new double[][]{{2, 0}, {1, 2}});
        Matrix result = MatrixMath.multiply(a, b);
        assertArrayEquals(new double[][]{{4, 4}, {10, 8}}, result.getData());
    }

    @Test
    void testDeterminant_Success() {
        Matrix matrix = new Matrix(new double[][]{{1, 2}, {3, 4}});
        double result = MatrixMath.determinant(matrix);
        assertEquals(-2.0, result, 0.001);
    }

    @Test
    void testDeterminant_NonSquareMatrix_ThrowsException() {
        Matrix matrix = new Matrix(new double[][]{{1, 2, 3}, {4, 5, 6}});
        assertThrows(IllegalArgumentException.class, () -> {
            MatrixMath.determinant(matrix);
        });
    }

    @Test
    void testMatrix_DefensiveCopy_DataCannotBeModifiedFromOutside() {
        double[][] source = {{1, 2}, {3, 4}};
        Matrix matrix = new Matrix(source);
        source[0][0] = 100;
        double[][] data = matrix.getData();
        data[1][1] = 200;
        assertEquals(1.0, matrix.get(0, 0));
        assertEquals(4.0, matrix.get(1, 1));
    }

    @Test
    void testMatrix_RaggedArray_ThrowsException() {
        double[][] ragged = {{1, 2, 3}, {4, 5}};
        assertThrows(IllegalArgumentException.class, () -> new Matrix(ragged));
    }
}
