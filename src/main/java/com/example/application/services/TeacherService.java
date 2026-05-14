package com.example.application.services;

import com.example.application.data.entity.Office;
import com.example.application.data.entity.Teacher;
import com.example.application.data.repository.TeacherRepository;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.criteria.Predicate;

@Service
public class TeacherService {

    private final TeacherRepository repository;

    public TeacherService(TeacherRepository repository) {
        this.repository = repository;
    }

    public List<Teacher> findTeachersByComplexCriteria(String searchTerm, LocalDate startDate, LocalDate endDate, String officeBuilding) {
        return repository.findAll((root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 1. TEKSTIHAKU (Etunimi TAI Sukunimi) - OR-ehto
            if (searchTerm != null && !searchTerm.trim().isEmpty()) {
                String ilikeTerm = "%" + searchTerm.toLowerCase() + "%";
                Predicate firstNameLike = cb.like(cb.lower(root.get("firstName")), ilikeTerm);
                Predicate lastNameLike = cb.like(cb.lower(root.get("lastName")), ilikeTerm);
                predicates.add(cb.or(firstNameLike, lastNameLike));
            }

            // 2. PÄIVÄMÄÄRÄHAKU (Väli)
            // Huom: Jos vain toinen on annettu, käytetään vähintään/enintään -ehtoa
            if (startDate != null && endDate != null) {
                predicates.add(cb.between(root.get("hireDate"), startDate, endDate));
            } else if (startDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("hireDate"), startDate));
            } else if (endDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("hireDate"), endDate));
            }

            // 3. JOIN & SUODATUS RELAATION PERUSTEELLA (Office)
            if (officeBuilding != null && !officeBuilding.trim().isEmpty()) {
                // Tehdään JOIN Office-entiteettiin
                Join<Teacher, Office> officeJoin = root.join("office", JoinType.LEFT);
                String buildingLike = "%" + officeBuilding.toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(officeJoin.get("buildingName")), buildingLike));
            }

            // Jos ei ole ehtoja, palautetaan kaikki (and tyhjällä listalla on aina tosi)
            return cb.and(predicates.toArray(new Predicate[0]));
        });
    }

    // Muut CRUD-metodit (save, delete, jne.) tulevat tähän alle
    public void deleteTeacher(Teacher teacher) {
        repository.delete(teacher);
    }

    public void saveTeacher(Teacher teacher) {
        if (teacher == null) {
            return;
        }
        repository.save(teacher);
    }
}
