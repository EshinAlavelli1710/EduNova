
package com.EduNova.EduNova;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final StudentRepository repository;

    @Value("${edunova.admin.email}")
    private String adminEmail;

    @Value("${edunova.admin.password}")
    private String adminPassword;

    public AdminController(StudentRepository repository) {
        this.repository = repository;
    }

    private boolean isAdmin(HttpSession session) {
        return "ADMIN".equals(session.getAttribute("role"));
    }

    // ADMIN LOGIN
    @PostMapping("/login")
    public ResponseEntity<String> login(
            @RequestBody Map<String, String> data,
            HttpSession session) {

        if (adminEmail.equals(data.get("email")) &&
            adminPassword.equals(data.get("password"))) {

            session.setAttribute("role", "ADMIN");
            session.removeAttribute("studentId");

            return ResponseEntity.ok("Admin login successful!");
        }

        return ResponseEntity.status(401)
                .body("Invalid admin credentials!");
    }

    // VIEW ALL STUDENTS
    @GetMapping("/students")
    public ResponseEntity<?> getStudents(HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(403)
                    .body("Admin access required!");
        }

        List<Map<String, Object>> students =
                repository.findAll().stream()
                .map(student -> Map.<String, Object>of(
                    "id", student.getId(),
                    "name", student.getName(),
                    "email", student.getEmail(),
                    "course", student.getCourse()
                ))
                .toList();

        return ResponseEntity.ok(students);
    }

    // UPDATE STUDENT
    @PutMapping("/students/{id}")
    public ResponseEntity<String> updateStudent(
            @PathVariable Long id,
            @RequestBody Map<String, String> data,
            HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(403)
                    .body("Admin access required!");
        }

        return repository.findById(id)
                .map(student -> {

                    student.setName(data.get("name"));
                    student.setEmail(data.get("email"));
                    student.setCourse(data.get("course"));

                    repository.save(student);

                    return ResponseEntity.ok(
                            "Student updated successfully!");
                })
                .orElseGet(() ->
                        ResponseEntity.notFound().build());
    }

    // DELETE STUDENT
    @DeleteMapping("/students/{id}")
    public ResponseEntity<String> deleteStudent(
            @PathVariable Long id,
            HttpSession session) {

        if (!isAdmin(session)) {
            return ResponseEntity.status(403)
                    .body("Admin access required!");
        }

        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repository.deleteById(id);

        return ResponseEntity.ok(
                "Student deleted successfully!");
    }

    // ADMIN LOGOUT
    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpSession session) {

        session.invalidate();

        return ResponseEntity.ok("Admin logged out!");
    }
}
