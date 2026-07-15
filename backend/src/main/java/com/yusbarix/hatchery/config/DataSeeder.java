package com.yusbarix.hatchery.config;

import com.yusbarix.hatchery.model.EggType;
import com.yusbarix.hatchery.model.Role;
import com.yusbarix.hatchery.model.User;
import com.yusbarix.hatchery.repository.EggTypeRepository;
import com.yusbarix.hatchery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Seeds a default administrator account and the standard egg types on first startup. */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final EggTypeRepository eggTypeRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.default-admin-username}")
    private String defaultAdminUsername;

    @Value("${app.seed.default-admin-password}")
    private String defaultAdminPassword;

    private static final String[][] DEFAULT_EGG_TYPES = {
            {"TURKEY", "1500"},
            {"NOILER", "500"},
            {"LOCAL CHICK", "300"},
            {"GEESE", "3000"},
            {"PEACOCK (DAWISU)", "5000"},
            {"GUINEA FOWL (ZABO)", "600"},
            {"OSTRICH (JIMINA)", "50000"},
            {"QUAIL (SALWA)", "200"},
            {"BIRDS (TANTABARA)", "200"},
            {"BRAMA", "0"}
    };

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setUsername(defaultAdminUsername);
            admin.setPasswordHash(passwordEncoder.encode(defaultAdminPassword));
            admin.setFullName("System Administrator");
            admin.setRole(Role.ADMIN);
            admin.setActive(true);
            userRepository.save(admin);
        }

        if (eggTypeRepository.count() == 0) {
            for (String[] d : DEFAULT_EGG_TYPES) {
                EggType eggType = new EggType();
                eggType.setName(d[0]);
                eggType.setPrice(new BigDecimal(d[1]));
                eggType.setActive(true);
                eggTypeRepository.save(eggType);
            }
        }
    }
}
