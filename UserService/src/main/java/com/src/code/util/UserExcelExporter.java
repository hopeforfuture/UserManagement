
package com.src.code.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import com.src.code.model.User;

public class UserExcelExporter {

    private UserExcelExporter() {
        // Utility class
    }

    public static byte[] export(
            List<User> users,
            Map<Integer, String> stateMap,
            Map<Integer, String> cityMap,
            Map<Integer, String> occupationMap) {

        try (
                Workbook workbook = new XSSFWorkbook();
                ByteArrayOutputStream output = new ByteArrayOutputStream()
        ) {

            Sheet sheet = workbook.createSheet("Users");

            // Header style
            CellStyle headerStyle = createHeaderStyle(workbook);

            // Excel columns
            String[] columns = {
                    "ID",
                    "Name",
                    "Email",
                    "Gender",
                    "State ID",
                    "State Name",
                    "City ID",
                    "City Name",
                    "Occupation ID",
                    "Occupation Name",
                    "Date of Birth",
                    "Role",
                    "Active",
                    "Created At"
            };

            // Create header
            Row header = sheet.createRow(0);

            for (int i = 0; i < columns.length; i++) {

                Cell cell = header.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            // Populate user records
            int rowNum = 1;

            for (User user : users) {

                Row row = sheet.createRow(rowNum++);

                // Basic information
                setNumericCell(row, 0, user.getId());

                setStringCell(row, 1, user.getName());

                setStringCell(row, 2, user.getEmail());

                setStringCell(
                        row,
                        3,
                        user.getGender() != null
                                ? user.getGender().name()
                                : ""
                );

                // State information
                setNumericCell(row, 4, user.getStateId());

                setStringCell(
                        row,
                        5,
                        getLookupValue(stateMap, user.getStateId())
                );

                // City information
                setNumericCell(row, 6, user.getCityId());

                setStringCell(
                        row,
                        7,
                        getLookupValue(cityMap, user.getCityId())
                );

                // Occupation information
                setNumericCell(row, 8, user.getOccupationId());

                setStringCell(
                        row,
                        9,
                        getLookupValue(
                                occupationMap,
                                user.getOccupationId()
                        )
                );

                // Additional information
                setStringCell(
                        row,
                        10,
                        user.getDob() != null
                                ? user.getDob().toString()
                                : ""
                );

                setStringCell(
                        row,
                        11,
                        user.getRole() == 1 ? "ADMIN" : "USER"
                );

                setStringCell(
                        row,
                        12,
                        user.getIsActive() == 1
                                ? "Active"
                                : "Inactive"
                );

                setStringCell(
                        row,
                        13,
                        user.getCreatedAt() != null
                                ? user.getCreatedAt().toString()
                                : ""
                );
            }

            // Adjust column widths
            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(output);

            return output.toByteArray();

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to generate Excel file",
                    e
            );
        }
    }

    private static CellStyle createHeaderStyle(Workbook workbook) {

        CellStyle style = workbook.createCellStyle();

        Font font = workbook.createFont();

        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());

        style.setFont(font);

        style.setFillForegroundColor(
                IndexedColors.DARK_BLUE.getIndex()
        );

        style.setFillPattern(
                FillPatternType.SOLID_FOREGROUND
        );

        return style;
    }

    private static void setStringCell(
            Row row,
            int column,
            String value) {

        row.createCell(column).setCellValue(
                value != null ? value : ""
        );
    }

    private static void setNumericCell(
            Row row,
            int column,
            Number value) {

        if (value != null) {
            row.createCell(column).setCellValue(value.doubleValue());
        } else {
            row.createCell(column).setCellValue("");
        }
    }

    private static String getLookupValue(
            Map<Integer, String> lookupMap,
            Integer id) {

        if (id == null) {
            return "";
        }

        return lookupMap.getOrDefault(id, "Not Available");
    }
}
