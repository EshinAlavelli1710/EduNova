
package com.EduNova.EduNova;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EnrollmentRepository
        extends JpaRepository<Enrollment, Long> {

  boolean existsByStudent_IdAndCourse_Id(
        Long studentId, Long courseId);

List<Enrollment> findByStudent_Id(Long studentId);

boolean existsByCourse_Id(Long courseId);
}
