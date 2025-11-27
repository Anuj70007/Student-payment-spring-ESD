package com.student.backend.controller;

import com.student.backend.entity.Student;
import com.student.backend.repository.StudentRepository;
import com.student.backend.security.JwtUtil;
import com.student.backend.util.GoogleTokenVerifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final GoogleTokenVerifier verifier;
    private final StudentRepository studentRepository;
    private final JwtUtil jwtUtil;

    public AuthController(GoogleTokenVerifier verifier,
                          StudentRepository studentRepository,
                          JwtUtil jwtUtil) {
        this.verifier = verifier;
        this.studentRepository = studentRepository;
        this.jwtUtil = jwtUtil;
    }

    public static class IdTokenRequest {
        public String idToken;
        public String getIdToken() { return idToken; }
        public void setIdToken(String idToken) { this.idToken = idToken; }
    }

    @PostMapping("/google")
    public ResponseEntity<?> googleLogin(@RequestBody IdTokenRequest body) {
        if (body == null || body.idToken == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "idToken required"));
        }
// DEBUG
        System.out.println("🔥 /auth/google called with token length: " +
                (body.idToken != null ? body.idToken.length() : "null"));
        Map<String, Object> googleData = verifier.verify(body.idToken);
        // DEBUG
        System.out.println("🔥 Google verifier returned: " + googleData);
        if (googleData == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid Google token"));
        }

        // extract fields from Google response
        String email = (String) googleData.get("email");
        String givenName = (String) googleData.get("given_name");
        String familyName = (String) googleData.get("family_name");

        // find or create user
        Optional<Student> sOpt = studentRepository.findByEmail(email);
        Student student;
        if (sOpt.isPresent()) {
            student = sOpt.get();
        } else {
            student = new Student();
            student.setEmail(email);
            student.setFirstName(givenName);
            student.setLastName(familyName);
            student = studentRepository.save(student);
        }

        // generate JWT (subject set to student id)
        String token = jwtUtil.generateToken(student.getStudentId(), student.getEmail());

        return ResponseEntity.ok(Map.of(
                "token", token,
                "studentId", student.getStudentId(),
                "email", student.getEmail()
        ));
    }
}
