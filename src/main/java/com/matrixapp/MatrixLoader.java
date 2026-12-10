package com.matrixapp;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads a matrix from a plain text file.
 * <p>
 * Every non-empty line of the file is treated as one matrix row, values inside
 * a row are separated by arbitrary whitespace. The loader validates that all
 * values are valid numbers and that every row contains the same amount of
 * columns; otherwise a descriptive exception is thrown.
 */
public class MatrixLoader {
    private static final Logger logger = LogManager.getLogger(MatrixLoader.class);

    /**
     * Reads a matrix from the given text file.
     *
     * @param filePath path of the file to read
     * @return a {@link Matrix} filled with the parsed values
     * @throws IOException when the file cannot be opened or read
     * @throws IllegalArgumentException when the file content is not a valid
     *         matrix (bad numbers, ragged rows or no data at all)
     */
    public static Matrix load(String filePath) throws IOException {
        logger.info("Loading matrix from file: {}", filePath);

        List<double[]> rowsList = new ArrayList<>();
        int expectedCols = -1;

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                if (line.isEmpty()) {
                    logger.trace("Line {} is empty, skipped", lineNumber);
                    continue;
                }

                String[] tokens = line.split("\\s+");
                logger.trace("Line {}: {} tokens found", lineNumber, tokens.length);

                double[] row = parseRow(tokens, lineNumber, filePath);

                if (expectedCols == -1) {
                    expectedCols = row.length;
                    logger.debug("First row defines column count: {}", expectedCols);
                } else if (row.length != expectedCols) {
                    logger.error("Row {} has {} columns while {} were expected",
                            lineNumber, row.length, expectedCols);
                    throw new IllegalArgumentException(
                            String.format("Inconsistent number of columns in line %d. Expected: %d, got: %d",
                                    lineNumber, expectedCols, row.length));
                }

                rowsList.add(row);
            }
        } catch (IOException e) {
            logger.error("IO error while reading {}: {}", filePath, e.getMessage(), e);
            throw e;
        }

        if (rowsList.isEmpty()) {
            logger.error("No matrix data found in {}", filePath);
            throw new IllegalArgumentException("File contains no valid matrix data: " + filePath);
        }

        double[][] matrixData = rowsList.toArray(new double[0][]);
        logger.info("Loaded a {}x{} matrix from {}",
                matrixData.length, matrixData[0].length, filePath);

        return new Matrix(matrixData);
    }

    /**
     * Converts the whitespace-separated tokens of one line into a row of
     * {@code double} values.
     *
     * @param tokens tokenized line content
     * @param lineNumber line number, used only for error messages
     * @param filePath file path, used only for error messages
     * @return parsed row
     * @throws IllegalArgumentException when any token is not a valid number
     */
    private static double[] parseRow(String[] tokens, int lineNumber, String filePath) {
        double[] row = new double[tokens.length];
        for (int i = 0; i < tokens.length; i++) {
            try {
                row[i] = Double.parseDouble(tokens[i]);
            } catch (NumberFormatException e) {
                logger.error("Not a number '{}' in file {} at line {}, column {}",
                        tokens[i], filePath, lineNumber, i + 1);
                throw new IllegalArgumentException(
                        String.format("Invalid number format in line %d, column %d: '%s'",
                                lineNumber, i + 1, tokens[i]));
            }
        }
        return row;
    }
}
