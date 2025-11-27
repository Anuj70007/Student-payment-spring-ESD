package com.student.backend.service;

import com.student.backend.entity.Student;
import com.student.backend.repository.StudentRepository;
import com.student.backend.security.JwtUtil;
import com.student.backend.util.GoogleTokenVerifier;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class AuthService {

    private final GoogleTokenVerifier googleVerifier;
    private final JwtUtil jwtUtil;
    private final StudentRepository studentRepository;

    public AuthService(GoogleTokenVerifier googleVerifier,
                       JwtUtil jwtUtil,
                       StudentRepository studentRepository) {
        this.googleVerifier = googleVerifier;
        this.jwtUtil = jwtUtil;
        this.studentRepository = studentRepository;
    }

    /**
     * Verify idToken using GoogleTokenVerifier (returns map or null).
     * Create student if not present and return a map with token and details.
     */
    public Map<String,Object> verifyGoogleAndCreateJwt(String idToken) throws Exception {
        Map<String,Object> payload = googleVerifier.verify(idToken);
        if (payload == null) throw new Exception("Invalid Google idToken");

        String email = (String) payload.get("email");
        if (email == null) throw new Exception("Google token has no email");

        String givenName = (String) payload.getOrDefault("given_name", payload.getOrDefault("name", "Student"));
        String familyName = (String) payload.getOrDefault("family_name", "");

        Optional<Student> opt = studentRepository.findByEmail(email);
        Student s = opt.orElseGet(() -> {
            Student newS = new Student();
            newS.setEmail(email);
            newS.setFirstName(givenName);
            newS.setLastName(familyName);
            return studentRepository.save(newS);
        });

        // generate JWT using student id (matches your AuthController behavior)
        String token = jwtUtil.generateToken(s.getStudentId(), s.getEmail());
        return Map.of("token", token, "studentId", s.getStudentId(), "email", s.getEmail());
    }
}
