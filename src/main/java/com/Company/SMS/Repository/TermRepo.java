package com.Company.SMS.Repository;

import com.Company.SMS.Entities.Term;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TermRepo extends JpaRepository<Term, Long> {
}
