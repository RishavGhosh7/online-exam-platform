package com.exam.platform.service;

import com.exam.platform.model.Result;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExportService {

    @Autowired
    private ResultService resultService;

    public byte[] exportResultsToExcel(Long examId) throws IOException {
        List<Result> results = examId != null 
            ? resultService.getResultsByExamId(examId)
            : resultService.getAllResults();

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Exam Results");

        // Create header style
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 12);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.LIGHT_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);

        // Create data style
        CellStyle dataStyle = workbook.createCellStyle();
        dataStyle.setBorderBottom(BorderStyle.THIN);
        dataStyle.setBorderTop(BorderStyle.THIN);
        dataStyle.setBorderLeft(BorderStyle.THIN);
        dataStyle.setBorderRight(BorderStyle.THIN);

        // Create header row
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "Student Username", "Exam Title", "Attempt", "Total Questions", 
                           "Attempted", "Correct", "Wrong", "Obtained Marks", "Total Marks", 
                           "Percentage", "Status", "Time Taken (min)", "Submitted At"};
        
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // Create data rows
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        int rowNum = 1;
        
        for (Result result : results) {
            Row row = sheet.createRow(rowNum++);
            
            int colNum = 0;
            row.createCell(colNum++).setCellValue(result.getId());
            
            String userName = result.getUser() != null 
                ? (result.getUser().getUsername() != null ? result.getUser().getUsername() : "User " + result.getUserId())
                : "User " + result.getUserId();
            row.createCell(colNum++).setCellValue(userName);
            
            String examTitle = result.getExam() != null 
                ? (result.getExam().getTitle() != null ? result.getExam().getTitle() : "Exam " + result.getExamId())
                : "Exam " + result.getExamId();
            row.createCell(colNum++).setCellValue(examTitle);
            
            row.createCell(colNum++).setCellValue(result.getAttemptNumber());
            row.createCell(colNum++).setCellValue(result.getTotalQuestions());
            row.createCell(colNum++).setCellValue(result.getAttemptedQuestions());
            row.createCell(colNum++).setCellValue(result.getCorrectAnswers());
            row.createCell(colNum++).setCellValue(result.getWrongAnswers());
            row.createCell(colNum++).setCellValue(result.getObtainedMarks());
            row.createCell(colNum++).setCellValue(result.getTotalMarks());
            row.createCell(colNum++).setCellValue(result.getPercentage());
            row.createCell(colNum++).setCellValue(result.getStatus().toString());
            
            String timeTaken = result.getTimeTaken() != null 
                ? String.format("%.2f", result.getTimeTaken() / 60.0)
                : "N/A";
            row.createCell(colNum++).setCellValue(timeTaken);
            
            row.createCell(colNum++).setCellValue(result.getSubmittedAt().format(formatter));
            
            // Apply data style to all cells
            for (int i = 0; i < colNum; i++) {
                row.getCell(i).setCellStyle(dataStyle);
            }
        }

        // Auto-size columns
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }

        // Write to byte array
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();
        
        return outputStream.toByteArray();
    }

    public byte[] exportResultsToCSV(Long examId) throws IOException {
        List<Result> results = examId != null 
            ? resultService.getResultsByExamId(examId)
            : resultService.getAllResults();

        StringBuilder csv = new StringBuilder();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        // Header
        csv.append("ID,Student Username,Exam Title,Attempt,Total Questions,Attempted,Correct,Wrong,")
           .append("Obtained Marks,Total Marks,Percentage,Status,Time Taken (min),Submitted At\n");

        // Data rows
        for (Result result : results) {
            String userName = result.getUser() != null 
                ? (result.getUser().getUsername() != null ? result.getUser().getUsername() : "User " + result.getUserId())
                : "User " + result.getUserId();
            
            String examTitle = result.getExam() != null 
                ? (result.getExam().getTitle() != null ? result.getExam().getTitle() : "Exam " + result.getExamId())
                : "Exam " + result.getExamId();
            
            String timeTaken = result.getTimeTaken() != null 
                ? String.format("%.2f", result.getTimeTaken() / 60.0)
                : "N/A";
            
            csv.append(result.getId()).append(",")
               .append(escapeCSV(userName)).append(",")
               .append(escapeCSV(examTitle)).append(",")
               .append(result.getAttemptNumber()).append(",")
               .append(result.getTotalQuestions()).append(",")
               .append(result.getAttemptedQuestions()).append(",")
               .append(result.getCorrectAnswers()).append(",")
               .append(result.getWrongAnswers()).append(",")
               .append(result.getObtainedMarks()).append(",")
               .append(result.getTotalMarks()).append(",")
               .append(result.getPercentage()).append(",")
               .append(result.getStatus().toString()).append(",")
               .append(timeTaken).append(",")
               .append(result.getSubmittedAt().format(formatter)).append("\n");
        }

        return csv.toString().getBytes("UTF-8");
    }

    private String escapeCSV(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
