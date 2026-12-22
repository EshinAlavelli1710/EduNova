
package com.EduNova.EduNova;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Map;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentRepository repository;

    private final BCryptPasswordEncoder encoder =
            new BCryptPasswordEncoder();

    public StudentController(StudentRepository repository) {
        this.repository = repository;
    }

    // STUDENT REGISTRATION
    @PostMapping("/register")
    public ResponseEntity<String> register(
            @RequestBody Student student) {

        if (student.getName() == null ||
            student.getEmail() == null ||
            student.getPassword() == null ||
            student.getCourse() == null ||
            student.getName().isBlank() ||
            student.getEmail().isBlank() ||
            student.getPassword().isBlank() ||
            student.getCourse().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Please fill all fields!");
        }

        if (repository.existsByEmail(student.getEmail())) {
            return ResponseEntity.badRequest()
                    .body("Email already registered!");
        }

        student.setPassword(
                encoder.encode(student.getPassword()));

        repository.save(student);

        return ResponseEntity.ok(
                "Registration successful!");
    }

    // STUDENT LOGIN
    @PostMapping("/login")
    public ResponseEntity<String> login(
            @RequestBody Map<String, String> data,
            HttpSession session) {

        String email = data.get("email");
        String password = data.get("password");

        if (email == null || password == null) {
            return ResponseEntity.badRequest()
                    .body("Enter email and password!");
        }

        return repository.findByEmail(email)
                .filter(student ->
                        encoder.matches(
                                password,
                                student.getPassword()))
                .map(student -> {
                    session.setAttribute("studentId", student.getId());
session.setAttribute("role", "STUDENT");
                    return ResponseEntity.ok(
                            "Login successful!");
                })
                .orElseGet(() ->
                        ResponseEntity
                                .status(HttpStatus.UNAUTHORIZED)
                                .body("Invalid email or password!"));
    }

    // GET LOGGED-IN STUDENT DETAILS
    @GetMapping("/me")
    public ResponseEntity<?> getStudent(
            HttpSession session) {

        Long studentId =
                (Long) session.getAttribute("studentId");

        if (studentId == null) {
            return ResponseEntity.status(
                    HttpStatus.UNAUTHORIZED)
                    .body("Please login first!");
        }

        return repository.findById(studentId)
                .map(student -> ResponseEntity.ok(
                        Map.of(
                            "name", student.getName(),
                            "email", student.getEmail(),
                            "course", student.getCourse()
                        )))
                .orElseGet(() ->
                        ResponseEntity.notFound().build());
    }

    // STUDENT LOGOUT
    @PostMapping("/logout")
    public ResponseEntity<String> logout(
            HttpSession session) {

        session.invalidate();

        return ResponseEntity.ok(
                "Logged out successfully!");
    }
}
