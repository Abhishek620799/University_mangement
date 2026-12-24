package com.university.management.util;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.university.management.dto.response.Responses.MarksResponse;
import com.university.management.dto.response.Responses.SemesterResultResponse;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;

@Component
public class PdfReportUtil {

    public byte[] generateSemesterReportCard(String universityName, SemesterResultResponse result) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, new Color(25, 55, 109));
            Font subFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, Color.DARK_GRAY);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);

            Paragraph title = new Paragraph(universityName, titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            Paragraph subtitle = new Paragraph("Official Semester Report Card", subFont);
            subtitle.setAlignment(Element.ALIGN_CENTER);
            subtitle.setSpacingAfter(16);
            document.add(subtitle);

            document.add(new Paragraph("Student Name: " + result.getStudentName(), bodyFont));
            document.add(new Paragraph("Enrollment Number: " + result.getEnrollmentNumber(), bodyFont));
            document.add(new Paragraph("Semester: " + (result.getSemesterName() != null ? result.getSemesterName() : "All"), bodyFont));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{1.4f, 3.0f, 1.0f, 1.4f, 1.2f, 1.2f});

            String[] headers = {"Code", "Course", "Credits", "Total", "Percent", "Grade"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
                cell.setBackgroundColor(new Color(25, 55, 109));
                cell.setPadding(6);
                table.addCell(cell);
            }

            for (MarksResponse m : result.getCourses()) {
                table.addCell(new Phrase(m.getCourseCode(), bodyFont));
                table.addCell(new Phrase(m.getCourseTitle(), bodyFont));
                table.addCell(new Phrase(String.valueOf(m.getCredits()), bodyFont));
                table.addCell(new Phrase(m.getTotalMarks() + "/" + m.getMaxTotalMarks(), bodyFont));
                table.addCell(new Phrase(m.getPercentage() + "%", bodyFont));
                table.addCell(new Phrase(m.getGrade(), bodyFont));
            }
            document.add(table);

            document.add(new Paragraph(" "));
            document.add(new Paragraph("Overall Percentage: " + result.getOverallPercentage() + "%", subFont));
            document.add(new Paragraph("Overall Grade: " + result.getOverallGrade(), subFont));
            document.add(new Paragraph("Result Status: " + result.getOverallStatus(), subFont));

            document.close();
            return out.toByteArray();
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to generate report card PDF", ex);
        }
    }
}
