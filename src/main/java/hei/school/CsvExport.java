package hei.school;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import hei.school.application.GradeExportService;
import hei.school.infrastructure.CsvGradeFormatter;

/**
 * Grades export for the registrar's office (opened in Excel, semicolon separator).
 */
@RestController
public class CsvExport {

    private final GradeExportService service;
    private final CsvGradeFormatter formatter;

    public CsvExport(GradeExportService service, CsvGradeFormatter formatter) {
        this.service = service;
        this.formatter = formatter;
    }

    @GetMapping("/exports/grades.csv")
    public ResponseEntity<String> export() {
        return ResponseEntity.ok()
                .header("Content-Type", "text/csv; charset=UTF-8")
                .header("Content-Disposition", "attachment; filename=\"notes-kilasy.csv\"")
                .body(formatter.format(service.export()));
    }
}
