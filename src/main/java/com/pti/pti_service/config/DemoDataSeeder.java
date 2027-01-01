package com.pti.pti_service.config;

import com.pti.pti_service.dao.DeviceCategoryRepository;
import com.pti.pti_service.dao.UserRepository;
import com.pti.pti_service.model.Role;
import com.pti.pti_service.model.User;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DemoDataSeeder implements CommandLineRunner {

    private static final Logger log = LogManager.getLogger(DemoDataSeeder.class);

    private final UserRepository userRepository;
    private final DeviceCategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataSeeder(
            UserRepository userRepository,
            DeviceCategoryRepository categoryRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        createIfMissing("admin", "admin@pti.local", "Георги Администраторов", "0888000001",
                "Admin123!", Role.ADMIN, List.of());
        createIfMissing("reception", "reception@pti.local", "Мария Приемчикова", "0888000002",
                "Rec123!", Role.RECEPTIONIST, List.of());
        createIfMissing("tech1", "tech1@pti.local", "Иван Техников", "0888000003",
                "Tech123!", Role.TECHNICIAN, List.of("Смартфон", "Таблет"));
        createIfMissing("tech2", "tech2@pti.local", "Петър Хардуеров", "0888000004",
                "Tech123!", Role.TECHNICIAN, List.of("Лаптоп", "Монитор", "Телевизор"));
        createIfMissing("client1", "client1@pti.local", "Елена Клиентова", "0888000005",
                "Client123!", Role.CLIENT, List.of());
    }

    private void createIfMissing(
            String username,
            String email,
            String fullName,
            String phone,
            String rawPassword,
            Role role,
            List<String> categoryNames
    ) {
        if (userRepository.findByUsername(username).isPresent()) {
            return;
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setFullName(fullName);
        user.setPhone(phone);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setEnabled(true);

        for (String name : categoryNames) {
            categoryRepository.findByNameIgnoreCase(name)
                    .ifPresent(cat -> user.getSpecializations().add(cat));
        }

        userRepository.save(user);
        log.info("Seeded demo user '{}' with role {} ({} specializations)",
                username, role, user.getSpecializations().size());
    }
}