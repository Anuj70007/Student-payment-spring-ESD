package com.student.backend.security;

import com.student.backend.entity.Student;
import com.student.backend.repository.StudentRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;

@Component
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final StudentRepository studentRepository;
    private final JwtUtil jwtUtil;

    public OAuth2SuccessHandler(StudentRepository studentRepository, JwtUtil jwtUtil) {
        this.studentRepository = studentRepository;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {

        DefaultOAuth2User oauthUser = (DefaultOAuth2User) authentication.getPrincipal();
        Map<String, Object> attributes = oauthUser.getAttributes();

        String email = (String) attributes.get("email");
        String name = (String) attributes.getOrDefault("name", "Student");
        String picture = (String) attributes.getOrDefault("picture", null);

        // Find or create student (adjust fields as per your Student entity)
        Student student = studentRepository.findByEmail(email)
                .orElseGet(() -> {
                    Student s = new Student();
                    s.setEmail(email);
                    s.setFirstName(name);
                    s.setPhotographPath(picture);
                    s.setPassword("OAUTH"); // non-usable placeholder
                    return studentRepository.save(s);
                });

        // IMPORTANT: call generateToken(studentId, email)
        String token = jwtUtil.generateToken(student.getStudentId(), student.getEmail());

        // return token as a JSON response (simple)
        response.setContentType("application/json");
        response.getWriter().write("{\"token\":\"" + token + "\"}");
        response.getWriter().flush();
    }
}
