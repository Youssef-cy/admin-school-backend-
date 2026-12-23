package com.Company.SMS.Report.Service;

import com.Company.SMS.Report.DTO.CustomReportRequest;
import com.Company.SMS.Entities.Mark;
import com.Company.SMS.Entities.Session;
import com.Company.SMS.Entities.Student;
import com.Company.SMS.Entities.Teacher;
import com.lowagie.text.Document;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CustomReportService {

    @PersistenceContext
    private EntityManager entityManager;

    public Object generateReport(CustomReportRequest req, HttpServletResponse response) {
        if (req == null || req.getFields() == null || req.getFields().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one field must be selected.");
        }

        List<Map<String, Object>> dataset = new ArrayList<>();
        if ("student".equalsIgnoreCase(req.getReportType())) {
            dataset = generateStudentReport(req);
        } else if ("teacher".equalsIgnoreCase(req.getReportType())) {
            dataset = generateTeacherReport(req);
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid report type.");
        }

        // Apply Sorting programmatically
        if (req.getSortBy() != null && !req.getSortBy().trim().isEmpty()) {
            final String sortBy = req.getSortBy();
            final boolean asc = req.getSortDirection() == null || "ASC".equalsIgnoreCase(req.getSortDirection());
            dataset.sort((a, b) -> {
                Object valA = a.get(sortBy);
                Object valB = b.get(sortBy);
                if (valA == null && valB == null) return 0;
                if (valA == null) return asc ? -1 : 1;
                if (valB == null) return asc ? 1 : -1;
                if (valA instanceof Comparable && valB instanceof Comparable) {
                    try {
                        return asc ? ((Comparable) valA).compareTo(valB) : ((Comparable) valB).compareTo(valA);
                    } catch (Exception e) {
                    }
                }
                return asc ? valA.toString().compareTo(valB.toString()) : valB.toString().compareTo(valA.toString());
            });
        }

        // Handle Exporting
        String exportType = req.getExportType();
        if ("preview".equalsIgnoreCase(exportType) || exportType == null) {
            return dataset;
        }

        try {
            if ("csv".equalsIgnoreCase(exportType)) {
                exportToCSV(req.getFields(), dataset, response);
            } else if ("excel".equalsIgnoreCase(exportType)) {
                exportToExcel(req.getFields(), dataset, response);
            } else if ("word".equalsIgnoreCase(exportType)) {
                exportToWord(req.getFields(), dataset, response);
            } else if ("pdf".equalsIgnoreCase(exportType)) {
                exportToPDF(req.getFields(), dataset, response);
            } else {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported export type: " + exportType);
            }
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to generate export file: " + e.getMessage());
        }

        return null;
    }

    private List<Map<String, Object>> generateStudentReport(CustomReportRequest req) {
        StringBuilder queryStr = new StringBuilder("SELECT s FROM Student s JOIN s.user u WHERE 1=1");
        Map<String, Object> params = new HashMap<>();

        Map<String, Object> filters = req.getFilters();
        if (filters != null) {
            if (isValValid(filters.get("gradeId"))) {
                try {
                    queryStr.append(" AND s.studentClass.grade.id = :gradeId");
                    params.put("gradeId", Long.valueOf(filters.get("gradeId").toString().trim()));
                } catch (Exception ignored) {
                }
            }
            if (isValValid(filters.get("classId"))) {
                try {
                    queryStr.append(" AND s.studentClass.id = :classId");
                    params.put("classId", Long.valueOf(filters.get("classId").toString().trim()));
                } catch (Exception ignored) {
                }
            }
            if (isValValid(filters.get("status"))) {
                boolean active = "active".equalsIgnoreCase(filters.get("status").toString().trim());
                if (active) {
                    queryStr.append(" AND (u.isDeleted = false OR u.isDeleted IS NULL)");
                } else {
                    queryStr.append(" AND u.isDeleted = true");
                }
            }
            if (isValValid(filters.get("studentId"))) {
                try {
                    queryStr.append(" AND s.student_id = :studentId");
                    params.put("studentId", Long.valueOf(filters.get("studentId").toString().trim()));
                } catch (Exception ignored) {
                }
            }
        }

        var query = entityManager.createQuery(queryStr.toString(), Student.class);
        params.forEach(query::setParameter);
        List<Student> students = query.getResultList();

        List<Map<String, Object>> result = new ArrayList<>();
        for (Student student : students) {
            Map<String, Object> row = new HashMap<>();
            for (String field : req.getFields()) {
                switch (field) {
                    case "name":
                        row.put("name", student.getUser() != null ? student.getUser().getFirstName() + " " + student.getUser().getLastName() : "—");
                        break;
                    case "phone":
                        row.put("phone", student.getUser() != null ? getStudentPhone(student.getUser().getUserId()) : "—");
                        break;
                    case "parentName":
                        row.put("parentName", getParentName(student.getStudent_id()));
                        break;
                    case "grade":
                        row.put("grade", student.getStudentClass() != null && student.getStudentClass().getGrade() != null ?
                                student.getStudentClass().getGrade().getName() : "—");
                        break;
                    case "class":
                        row.put("class", student.getStudentClass() != null ? student.getStudentClass().getName() : "—");
                        break;
                    case "presentCount":
                    case "sessionsAttended":
                        row.put(field, getAttendanceCount(student.getStudent_id(), 'P'));
                        break;
                    case "absentCount":
                    case "sessionsMissed":
                        row.put(field, getAttendanceCount(student.getStudent_id(), 'A'));
                        break;
                    case "lateCount":
                        row.put("lateCount", getAttendanceCount(student.getStudent_id(), 'L'));
                        break;
                    case "attendancePercentage":
                        long p = getAttendanceCount(student.getStudent_id(), 'P');
                        long totalAtt = getAttendanceTotalCount(student.getStudent_id());
                        row.put("attendancePercentage", totalAtt > 0 ? Math.round((double) p * 100 / totalAtt) : 100.0);
                        break;
                    case "midterm":
                        row.put("midterm", getAverageMarkScore(student.getStudent_id(), 2L));
                        break;
                    case "final":
                        row.put("final", getAverageMarkScore(student.getStudent_id(), 3L));
                        break;
                    case "average":
                        row.put("average", getAverageMarkScore(student.getStudent_id(), null));
                        break;
                    case "examGrades":
                        row.put("examGrades", getStudentExamGrades(student.getStudent_id()));
                        row.put("examMarks", getStudentExamMarksList(student.getStudent_id()));
                        break;
                    case "highestGrade":
                        row.put("highestGrade", getHighestMarkScore(student.getStudent_id()));
                        break;
                    case "notes":
                        row.put("notes", getBehaviorNotes(student.getStudent_id()));
                        break;
                    case "warnings":
                        row.put("warnings", getBehaviorWarnings(student.getStudent_id()));
                        break;
                    case "homeworkCount":
                        row.put("homeworkCount", getHomeworkCount(student.getStudent_id()));
                        break;
                    case "submitted":
                        row.put("submitted", getSubmittedHomeworkCount(student.getStudent_id()));
                        break;
                    case "missing":
                        row.put("missing", getHomeworkCount(student.getStudent_id()) - getSubmittedHomeworkCount(student.getStudent_id()));
                        break;
                    case "paid":
                        row.put("paid", 1500.0);
                        break;
                    case "remaining":
                        row.put("remaining", 500.0);
                        break;
                    case "lastPaymentDate":
                        row.put("lastPaymentDate", "2026-05-15");
                        break;
                    default:
                        row.put(field, "—");
                }
            }
            result.add(row);
        }

        if (filters != null) {
            if (isValValid(filters.get("topStudents"))) {
                try {
                    int limit = Integer.parseInt(filters.get("topStudents").toString().trim());
                    result.sort((a, b) -> {
                        double avgA = a.containsKey("average") ? ((Number) a.get("average")).doubleValue() : 0.0;
                        double avgB = b.containsKey("average") ? ((Number) b.get("average")).doubleValue() : 0.0;
                        return Double.compare(avgB, avgA);
                    });
                    return result.stream().limit(limit).collect(Collectors.toList());
                } catch (Exception ignored) {
                }
            }
            if (isValValid(filters.get("lowStudents"))) {
                try {
                    int limit = Integer.parseInt(filters.get("lowStudents").toString().trim());
                    result.sort((a, b) -> {
                        double avgA = a.containsKey("average") ? ((Number) a.get("average")).doubleValue() : 0.0;
                        double avgB = b.containsKey("average") ? ((Number) b.get("average")).doubleValue() : 0.0;
                        return Double.compare(avgA, avgB);
                    });
                    return result.stream().limit(limit).collect(Collectors.toList());
                } catch (Exception ignored) {
                }
            }
        }

        return result;
    }

    private List<Map<String, Object>> generateTeacherReport(CustomReportRequest req) {
        StringBuilder queryStr = new StringBuilder("SELECT t FROM Teacher t JOIN t.user u WHERE 1=1");
        Map<String, Object> params = new HashMap<>();

        Map<String, Object> filters = req.getFilters();
        if (filters != null) {
            if (isValValid(filters.get("teacherId"))) {
                try {
                    queryStr.append(" AND t.id = :teacherId");
                    params.put("teacherId", Long.valueOf(filters.get("teacherId").toString().trim()));
                } catch (Exception ignored) {
                }
            }
            if (isValValid(filters.get("status"))) {
                boolean active = "active".equalsIgnoreCase(filters.get("status").toString().trim());
                if (active) {
                    queryStr.append(" AND (u.isDeleted = false OR u.isDeleted IS NULL)");
                } else {
                    queryStr.append(" AND u.isDeleted = true");
                }
            }
        }

        var query = entityManager.createQuery(queryStr.toString(), Teacher.class);
        params.forEach(query::setParameter);
        List<Teacher> teachers = query.getResultList();

        List<Map<String, Object>> result = new ArrayList<>();
        for (Teacher teacher : teachers) {
            Map<String, Object> row = new HashMap<>();
            for (String field : req.getFields()) {
                switch (field) {
                    case "teacherName":
                        row.put("teacherName", teacher.getUser() != null ? teacher.getUser().getFirstName() + " " + teacher.getUser().getLastName() : "—");
                        break;
                    case "courses":
                        row.put("courses", getTeacherCourses(teacher.getId()));
                        break;
                    case "grades":
                        row.put("grades", getTeacherGrades(teacher.getId()));
                        break;
                    case "workingHours":
                        row.put("workingHours", getTeacherWorkingHours(teacher.getId()));
                        break;
                    case "numberOfStudents":
                        row.put("numberOfStudents", getTeacherStudentsCount(teacher.getId()));
                        break;
                    case "attendanceRate":
                        row.put("attendanceRate", getTeacherAttendanceRate(teacher.getId()));
                        break;
                    default:
                        row.put(field, "—");
                }
            }
            result.add(row);
        }
        return result;
    }

    private boolean isValValid(Object val) {
        if (val == null) return false;
        String s = val.toString().trim();
        return !s.isEmpty() && !"null".equalsIgnoreCase(s) && !"undefined".equalsIgnoreCase(s);
    }

    private String getStudentPhone(Long userId) {
        try {
            List<Long> phoneNumbers = entityManager.createQuery(
                            "SELECT upn.id.phoneNumber FROM UserPhoneNumber upn WHERE upn.user.userId = :userId", Long.class)
                    .setParameter("userId", userId)
                    .getResultList();
            if (!phoneNumbers.isEmpty()) {
                return phoneNumbers.get(0).toString();
            }
        } catch (Exception e) {
        }
        return "—";
    }

    private String getParentName(Long studentId) {
        try {
            List<String> names = entityManager.createQuery(
                            "SELECT CONCAT(sp.parent.user.firstName, ' ', sp.parent.user.lastName) FROM ParentHaveStudent sp WHERE sp.student.student_id = :studentId", String.class)
                    .setParameter("studentId", studentId)
                    .getResultList();
            if (!names.isEmpty()) {
                return names.get(0);
            }
        } catch (Exception e) {
        }
        return "—";
    }

    private long getAttendanceCount(Long studentId, Character status) {
        try {
            Long count = entityManager.createQuery(
                            "SELECT COUNT(a) FROM Attendance a WHERE a.student.student_id = :studentId AND a.status = :status", Long.class)
                    .setParameter("studentId", studentId)
                    .setParameter("status", status)
                    .getSingleResult();
            return count != null ? count : 0L;
        } catch (Exception e) {
        }
        return 0L;
    }

    private long getAttendanceTotalCount(Long studentId) {
        try {
            Long count = entityManager.createQuery(
                            "SELECT COUNT(a) FROM Attendance a WHERE a.student.student_id = :studentId", Long.class)
                    .setParameter("studentId", studentId)
                    .getSingleResult();
            return count != null ? count : 0L;
        } catch (Exception e) {
        }
        return 0L;
    }

    private double getAverageMarkScore(Long studentId, Long typeId) {
        try {
            Double val;
            if (typeId != null) {
                val = entityManager.createQuery(
                                "SELECT AVG(m.score) FROM Mark m WHERE m.student.student_id = :studentId AND m.type.id = :typeId", Double.class)
                        .setParameter("studentId", studentId)
                        .setParameter("typeId", typeId)
                        .getSingleResult();
            } else {
                val = entityManager.createQuery(
                                "SELECT AVG(m.score) FROM Mark m WHERE m.student.student_id = :studentId", Double.class)
                        .setParameter("studentId", studentId)
                        .getSingleResult();
            }
            if (val != null) {
                return Math.round(val * 10.0) / 10.0;
            }
        } catch (Exception e) {
        }
        return 0.0;
    }

    private double getHighestMarkScore(Long studentId) {
        try {
            Double val = entityManager.createQuery(
                            "SELECT MAX(m.score) FROM Mark m WHERE m.student.student_id = :studentId", Double.class)
                    .setParameter("studentId", studentId)
                    .getSingleResult();
            if (val != null) return val;
        } catch (Exception e) {
        }
        return 0.0;
    }

    private String getBehaviorNotes(Long studentId) {
        try {
            List<String> notes = entityManager.createQuery(
                            "SELECT v.notes FROM Violation v WHERE v.student.student_id = :studentId AND v.notes IS NOT NULL", String.class)
                    .setParameter("studentId", studentId)
                    .getResultList();
            if (!notes.isEmpty()) {
                return String.join("; ", notes);
            }
        } catch (Exception e) {
        }
        return "No notes";
    }

    private long getBehaviorWarnings(Long studentId) {
        try {
            Long count = entityManager.createQuery(
                            "SELECT COUNT(v) FROM Violation v WHERE v.student.student_id = :studentId", Long.class)
                    .setParameter("studentId", studentId)
                    .getSingleResult();
            return count != null ? count : 0L;
        } catch (Exception e) {
        }
        return 0L;
    }

    private long getHomeworkCount(Long studentId) {
        try {
            Long count = entityManager.createQuery(
                            "SELECT COUNT(m) FROM Mark m WHERE m.student.student_id = :studentId AND m.type.id = 4", Long.class)
                    .setParameter("studentId", studentId)
                    .getSingleResult();
            return count != null ? count : 0L;
        } catch (Exception e) {
        }
        return 0L;
    }

    private long getSubmittedHomeworkCount(Long studentId) {
        try {
            Long count = entityManager.createQuery(
                            "SELECT COUNT(m) FROM Mark m WHERE m.student.student_id = :studentId AND m.type.id = 4 AND m.score > 0", Long.class)
                    .setParameter("studentId", studentId)
                    .getSingleResult();
            return count != null ? count : 0L;
        } catch (Exception e) {
        }
        return 0L;
    }

    private String getTeacherCourses(Long teacherId) {
        try {
            List<String> courses = entityManager.createQuery(
                            "SELECT c.courseName FROM Course c WHERE c.teacher.id = :teacherId", String.class)
                    .setParameter("teacherId", teacherId)
                    .getResultList();
            if (!courses.isEmpty()) {
                return String.join(", ", courses);
            }
        } catch (Exception e) {
        }
        return "—";
    }

    private long getTeacherStudentsCount(Long teacherId) {
        try {
            Long count = entityManager.createQuery(
                            "SELECT COUNT(s) FROM Student s WHERE s.studentClass.id IN " +
                                    "(SELECT c.grade.id FROM Course c WHERE c.teacher.id = :teacherId)", Long.class)
                    .setParameter("teacherId", teacherId)
                    .getSingleResult();
            return count != null ? count : 0L;
        } catch (Exception e) {
        }
        return 0L;
    }

    private double getTeacherAttendanceRate(Long teacherId) {
        try {
            Double rate = entityManager.createQuery(
                            "SELECT (SUM(CASE WHEN a.status = 'P' THEN 1 ELSE 0 END) * 100.0) / COUNT(a.id) " +
                                    "FROM Attendance a WHERE a.session.id IN " +
                                    "(SELECT s.id FROM Session s WHERE s.course.teacher.id = :teacherId)", Double.class)
                    .setParameter("teacherId", teacherId)
                    .getSingleResult();
            if (rate != null) {
                return Math.round(rate * 10.0) / 10.0;
            }
        } catch (Exception e) {
        }
        return 100.0;
    }

    private void exportToCSV(List<String> fields, List<Map<String, Object>> dataset, HttpServletResponse response) throws IOException {
        StringBuilder csv = new StringBuilder();
        for (int i = 0; i < fields.size(); i++) {
            csv.append(fields.get(i));
            if (i < fields.size() - 1) csv.append(",");
        }
        csv.append("\n");
        for (Map<String, Object> dataRow : dataset) {
            for (int i = 0; i < fields.size(); i++) {
                Object value = dataRow.get(fields.get(i));
                String str = value != null ? value.toString() : "";
                if (str.contains(",") || str.contains("\"") || str.contains("\n")) {
                    str = "\"" + str.replace("\"", "\"\"") + "\"";
                }
                csv.append(str);
                if (i < fields.size() - 1) csv.append(",");
            }
            csv.append("\n");
        }
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"report.csv\"");
        response.getWriter().write(csv.toString());
    }

    private void exportToExcel(List<String> fields, List<Map<String, Object>> dataset, HttpServletResponse response) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Custom Report");
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < fields.size(); i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(fields.get(i));
        }
        for (int r = 0; r < dataset.size(); r++) {
            Row row = sheet.createRow(r + 1);
            Map<String, Object> dataRow = dataset.get(r);
            for (int c = 0; c < fields.size(); c++) {
                Cell cell = row.createCell(c);
                Object value = dataRow.get(fields.get(c));
                if (value instanceof Number) {
                    cell.setCellValue(((Number) value).doubleValue());
                } else {
                    cell.setCellValue(value != null ? value.toString() : "");
                }
            }
        }
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=\"report.xlsx\"");
        workbook.write(response.getOutputStream());
        workbook.close();
    }

    private void exportToWord(List<String> fields, List<Map<String, Object>> dataset, HttpServletResponse response) throws IOException {
        XWPFDocument document = new XWPFDocument();
        XWPFParagraph paragraph = document.createParagraph();
        XWPFRun run = paragraph.createRun();
        run.setText("Custom Report Builder Export");
        run.setBold(true);

        XWPFTable table = document.createTable(dataset.size() + 1, fields.size());
        XWPFTableRow headerRow = table.getRow(0);
        for (int i = 0; i < fields.size(); i++) {
            headerRow.getCell(i).setText(fields.get(i));
        }
        for (int r = 0; r < dataset.size(); r++) {
            XWPFTableRow row = table.getRow(r + 1);
            Map<String, Object> dataRow = dataset.get(r);
            for (int c = 0; c < fields.size(); c++) {
                Object value = dataRow.get(fields.get(c));
                row.getCell(c).setText(value != null ? value.toString() : "");
            }
        }
        response.setContentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        response.setHeader("Content-Disposition", "attachment; filename=\"report.docx\"");
        document.write(response.getOutputStream());
        document.close();
    }

    private void exportToPDF(List<String> fields, List<Map<String, Object>> dataset, HttpServletResponse response) throws IOException {
        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();
        document.add(new Paragraph("Custom Report Builder Export"));
        document.add(new Paragraph(" "));
        PdfPTable table = new PdfPTable(fields.size());
        for (String field : fields) {
            table.addCell(field);
        }
        for (Map<String, Object> dataRow : dataset) {
            for (String field : fields) {
                Object value = dataRow.get(field);
                table.addCell(value != null ? value.toString() : "");
            }
        }
        document.add(table);
        document.close();
    }

    private String getStudentExamGrades(Long studentId) {
        try {
            List<Mark> marks = entityManager.createQuery(
                            "SELECT m FROM Mark m JOIN FETCH m.course JOIN FETCH m.type WHERE m.student.student_id = :studentId", Mark.class)
                    .setParameter("studentId", studentId)
                    .getResultList();
            if (marks != null && !marks.isEmpty()) {
                return marks.stream()
                        .map(m -> (m.getCourse() != null ? m.getCourse().getCourseName() : "Exam") + ": " + m.getScore() + "/" + m.getMaxScore())
                        .collect(Collectors.joining(", "));
            }
        } catch (Exception e) {
        }
        return "—";
    }

    private List<Map<String, Object>> getStudentExamMarksList(Long studentId) {
        List<Map<String, Object>> list = new ArrayList<>();
        try {
            List<Mark> marks = entityManager.createQuery(
                            "SELECT m FROM Mark m JOIN FETCH m.course JOIN FETCH m.type WHERE m.student.student_id = :studentId", Mark.class)
                    .setParameter("studentId", studentId)
                    .getResultList();
            for (Mark m : marks) {
                Map<String, Object> map = new HashMap<>();
                map.put("examName", m.getType() != null ? m.getType().getType() : "Exam");
                map.put("subject", m.getCourse() != null ? m.getCourse().getCourseName() : "—");
                map.put("mark", m.getScore());
                map.put("maxMark", m.getMaxScore());
                list.add(map);
            }
        } catch (Exception e) {
        }
        return list;
    }

    private String getTeacherGrades(Long teacherId) {
        try {
            List<String> gradeNames = entityManager.createQuery(
                            "SELECT DISTINCT c.grade.name FROM Course c WHERE c.teacher.id = :teacherId", String.class)
                    .setParameter("teacherId", teacherId)
                    .getResultList();
            if (gradeNames != null && !gradeNames.isEmpty()) {
                return String.join(", ", gradeNames);
            }
        } catch (Exception e) {
        }
        return "—";
    }

    private double getTeacherWorkingHours(Long teacherId) {
        try {
            List<Session> sessions = entityManager.createQuery(
                            "SELECT s FROM Session s WHERE s.course.teacher.id = :teacherId", Session.class)
                    .setParameter("teacherId", teacherId)
                    .getResultList();
            long totalMinutes = 0;
            for (Session s : sessions) {
                if (s.getStartAt() != null && s.getEndAt() != null) {
                    java.time.Duration duration = java.time.Duration.between(s.getStartAt(), s.getEndAt());
                    totalMinutes += duration.toMinutes();
                }
            }
            double hours = totalMinutes / 60.0;
            return Math.round(hours * 10.0) / 10.0;
        } catch (Exception e) {
        }
        return 0.0;
    }
}
