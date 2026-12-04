package chnu.edu.websecurity26.controller;

import chnu.edu.websecurity26.user.User;
import chnu.edu.websecurity26.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;

    @GetMapping("/users")
    @PreAuthorize("hasAuthority('user:manage')")
    public List<Map<String, Object>> users() {
        return userRepository.findAll().stream().map(this::toView).toList();
    }

    @GetMapping("/stats")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
    public Map<String, Object> stats() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("users", userRepository.count());
        body.put("note", "visible to ADMIN and SUPERADMIN");
        return body;
    }

    private Map<String, Object> toView(User user) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", user.getId());
        view.put("username", user.getUsername());
        view.put("email", user.getEmail());
        view.put("role", user.getRole());
        view.put("authorities", user.getRole().getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .toList());
        return view;
    }
}
