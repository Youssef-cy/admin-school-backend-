package com.Company.SMS.Grades.Service;

import com.Company.SMS.Grades.DTO.GradeAverageRES;
import com.Company.SMS.Grades.DTO.GradeREQ;
import com.Company.SMS.Grades.DTO.GradeRES;
import com.Company.SMS.Repository.GradeRepo;
import com.Company.SMS.Repository.MarkRepo;
import com.Company.SMS.Repository.TermRepo;
import com.Company.SMS.Entities.Grade;
import com.Company.SMS.Entities.Term;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class GradeService {

    @Autowired
    TermRepo termRepo;
    @Autowired
    MarkRepo markRepo;
    @Autowired
    private GradeRepo gradeRepo;

    public List<GradeRES> findAll() {
        return gradeRepo.findAllGrade();
    }


    public void addGrade(GradeREQ gradeREQ) {

        Set<Term> terms = termRepo.findAllById(gradeREQ.getTermIds())
                .stream()
                .collect(Collectors.toSet());

        Grade grade = new Grade();
        grade.setName(gradeREQ.getGradeName());
        grade.setYear(gradeREQ.getYear());
        grade.setTerms(terms);
        gradeRepo.save(grade);
    }


    public List<GradeAverageRES> getAverageGradesByGrade() {
        return markRepo.getAverageGradesByGrade();
    }

}

