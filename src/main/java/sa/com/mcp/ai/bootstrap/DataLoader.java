package sa.com.mcp.ai.bootstrap;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import sa.com.mcp.ai.model.Services;
import sa.com.mcp.ai.model.User;
import sa.com.mcp.ai.repository.UserRepository;
import sa.com.mcp.ai.repository.UserServiceRepository;

/**
 * Seeds demo beneficiaries + their assigned services.
 *
 * <p>Users carry a coarse-grained {@code role} only. The ai-gateway maps
 * {@code role → system prompt} via its own policy file; prompts never live
 * in this service. The set of tools a user can invoke is computed
 * dynamically by {@code GET /api/users/{id}/tools} from their assigned
 * services — it is fully decoupled from {@code role}.
 */
@Component
public class DataLoader implements CommandLineRunner {
    private final UserRepository users;
    private final UserServiceRepository userServiceRepository;

    public DataLoader(UserRepository users, UserServiceRepository userServiceRepository) {
        this.users = users;
        this.userServiceRepository = userServiceRepository;
    }

    @Override
    public void run(String... args) {
        // id, name, disabled, role
        users.save(new User("u100", "Ahmad Ali",   true,  "DISABILITY"));
        users.save(new User("u200", "Sara Noor",   false, "GENERAL"));
        users.save(new User("u300", "Khaled Omar", false, "ELDERLY"));
        users.save(new User("u400", "Mona Salem",  true,  "DISABILITY"));

        // Service assignments — independent of role; determines tool eligibility.
        userServiceRepository.save(new Services("1", "u100", "Disabled Parking Card",  "بطاقة صف السيارة"));
        userServiceRepository.save(new Services("2", "u100", "Medical Device Service", "خدمة الاجهزة الطبية"));
        userServiceRepository.save(new Services("5", "u100", "Vacation Services", "خدمة الاجازات"));

        userServiceRepository.save(new Services("3", "u300", "Maid Service", "مساعدة منزلية"));
        userServiceRepository.save(new Services("4", "u300", "Home Checkup", "فحص منزلي"));
    }
}
