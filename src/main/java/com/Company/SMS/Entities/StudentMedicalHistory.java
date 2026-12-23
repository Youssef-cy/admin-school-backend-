package com.Company.SMS.Entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "STUDENT_MEDICAL_HISTORY")
@AllArgsConstructor
@NoArgsConstructor
public class StudentMedicalHistory {
    @EmbeddedId
    private StudentMedicalHistoryId id;

    @MapsId("studentId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)

    @JoinColumn(name = "STUDENT_ID", nullable = false)
    private Student student;


}
