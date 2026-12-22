
package com.EduNova.EduNova;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;

    public CourseController(
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository,
            StudentRepository studentRepository) {

        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
    }

    // VIEW ALL COURSES
    @GetMapping
    public List<Course> getCourses() {
        return courseRepository.findAll();
    }

    // ADD COURSE - ADMIN ONLY
    @PostMapping
    public ResponseEntity<?> addCourse(
            @RequestBody Course course,
            HttpSession session) {

        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return ResponseEntity.status(403)
                    .body("Admin access required!");
        }

        if (course.getTitle() == null ||
            course.getTitle().isBlank() ||
            course.getDescription() == null ||
            course.getDescription().isBlank() ||
            course.getDuration() == null ||
            course.getDuration().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Please fill all course fields!");
        }

        course.setTitle(course.getTitle().trim());
        course.setDescription(course.getDescription().trim());
        course.setDuration(course.getDuration().trim());

        return ResponseEntity.ok(
                courseRepository.save(course));
    }

    // DELETE COURSE - ADMIN ONLY
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCourse(
            @PathVariable Long id,
            HttpSession session) {

        if (!"ADMIN".equals(session.getAttribute("role"))) {
            return ResponseEntity.status(403)
                    .body("Admin access required!");
        }

        if (!courseRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        if (enrollmentRepository.existsByCourse_Id(id)) {
            return ResponseEntity.badRequest()
                    .body("Cannot delete a course with existing enrollments!");
        }

        courseRepository.deleteById(id);

        return ResponseEntity.ok("Course deleted successfully!");
    }

    // ENROLL STUDENT
    @PostMapping("/{id}/enroll")
    public ResponseEntity<?> enroll(
            @PathVariable Long id,
            HttpSession session) {

        if (!"STUDENT".equals(session.getAttribute("role"))) {
            return ResponseEntity.status(401)
                    .body("Please login as a student!");
        }

        Long studentId =
                (Long) session.getAttribute("studentId");

        var student = studentRepository.findById(studentId);
        var course = courseRepository.findById(id);

        if (student.isEmpty() || course.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        if (enrollmentRepository
                .existsByStudent_IdAndCourse_Id(studentId, id)) {
            return ResponseEntity.badRequest()
                    .body("You are already enrolled!");
        }

        Enrollment enrollment = new Enrollment(
                student.get(), course.get());

        enrollmentRepository.save(enrollment);

        return ResponseEntity.ok("Enrollment successful!");
    }

    // VIEW MY ENROLLED COURSES
    @GetMapping("/my")
    public ResponseEntity<?> myCourses(HttpSession session) {

        if (!"STUDENT".equals(session.getAttribute("role"))) {
            return ResponseEntity.status(401)
                    .body("Please login first!");
        }

        Long studentId =
                (Long) session.getAttribute("studentId");

        List<Map<String, Object>> result =
                enrollmentRepository.findByStudent_Id(studentId)
                .stream()
                .map(enrollment -> Map.<String, Object>of(
                    "id", enrollment.getCourse().getId(),
                    "title", enrollment.getCourse().getTitle(),
                    "description",
                        enrollment.getCourse().getDescription(),
                    "duration", enrollment.getCourse().getDuration(),
                    "enrolledAt",
                        enrollment.getEnrolledAt().toString()
                ))
                .toList();

        return ResponseEntity.ok(result);
    }
}
