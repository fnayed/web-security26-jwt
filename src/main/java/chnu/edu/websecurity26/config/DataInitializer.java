package chnu.edu.websecurity26.config;

import chnu.edu.websecurity26.model.Item;
import chnu.edu.websecurity26.repository.ItemRepository;
import chnu.edu.websecurity26.user.Role;
import chnu.edu.websecurity26.user.User;
import chnu.edu.websecurity26.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            userRepository.save(buildUser("user", "user@chnu.edu.ua", Role.USER));
            userRepository.save(buildUser("admin", "admin@chnu.edu.ua", Role.ADMIN));
            userRepository.save(buildUser("superadmin", "superadmin@chnu.edu.ua", Role.SUPERADMIN));
        }

        if (itemRepository.count() == 0) {
            itemRepository.save(Item.builder().name("Laptop").description("Dell Latitude 7440").build());
            itemRepository.save(Item.builder().name("Monitor").description("LG UltraWide 29").build());
            itemRepository.save(Item.builder().name("Keyboard").description("Keychron K8 Pro").build());
        }
    }

    private User buildUser(String username, String email, Role role) {
        return User.builder()
                .username(username)
                .password(passwordEncoder.encode(username))
                .email(email)
                .role(role)
                .build();
    }
}
