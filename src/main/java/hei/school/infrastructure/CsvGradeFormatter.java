package hei.school.infrastructure;

import java.util.List;

import org.springframework.stereotype.Component;

import hei.school.application.GradeExportService;

@Component
public class CsvGradeFormatter {

    public String format(List<GradeExportService.Line> lines) {
        StringBuilder csv = new StringBuilder();
        csv.append("reference;etudiant;email;promotion;exercice;echeance;soumis_le;en_retard;note_sur_20\n");
        for (GradeExportService.Line line : lines) {
            csv.append(line.reference()).append(';')
                    .append(line.student()).append(';')
                    .append(line.email()).append(';')
                    .append(line.cohort()).append(';')
                    .append(line.title()).append(';')
                    .append(line.deadline()).append(';')
                    .append(line.submittedAt()).append(';')
                    .append(line.late()).append(';')
                    .append(line.grade()).append('\n');
        }
        return csv.toString();
    }
}
