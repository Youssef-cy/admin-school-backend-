package com.Company.SMS.Marks.Service;

import com.Company.SMS.Marks.DTO.MarksRes;
import com.Company.SMS.Repository.MarkRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MarksService {


    @Autowired
    MarkRepo markRepo;


    public List<MarksRes> getMarks() {
        return markRepo.getStudentsOrderedByGrade();
    }

    public Long countOfBestStudents() {
        return getMarks().stream().count();
    }

    public Long getFailedStudentsCount() {
        return (long) markRepo.getFailedStudents().size();
    }

}

