package com.foundry.config;

import com.foundry.model.Item;
import com.foundry.model.ItemStatus;
import com.foundry.model.ItemType;
import com.foundry.model.User;
import com.foundry.repository.ItemRepository;
import com.foundry.repository.UserRepository;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Inserts a demo account and the same four sample notices the React app shows on first run,
 * but only into an empty database. Turn it off with SEED_DATA=false.
 */
@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, ItemRepository itemRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.itemRepository = itemRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        User demo = userRepository.save(new User(
                "Demo User", "demo@foundry.app", passwordEncoder.encode("demo1234"), "+91 90000 00000"));

        seed(demo, ItemType.LOST, "Grey tabby cat, blue collar", "Pets", "Maple Street Park", 2, ItemStatus.OPEN,
                "Our cat Biscuit slipped out through the balcony door. Very friendly, answers to his name, "
                        + "wearing a blue collar with a bell.");
        seed(demo, ItemType.FOUND, "Set of keys with a red keychain", "Keys", "Central Library", 1, ItemStatus.OPEN,
                "Found a set of four keys with a red rubber keychain shaped like a star, near the library entrance steps.");
        seed(demo, ItemType.LOST, "Black leather wallet", "Bags & Wallets", "5th Avenue Bus Stop", 4, ItemStatus.RESOLVED,
                "Lost my wallet somewhere between the bus stop on 5th Ave and the coffee shop. "
                        + "Has my ID and a couple of cards inside.");
        seed(demo, ItemType.FOUND, "Blue hardshell suitcase", "Other", "Airport Terminal 2", 6, ItemStatus.OPEN,
                "A blue hardshell suitcase was left in the taxi rank outside Terminal 2. "
                        + "Turned in to the lost property desk.");

        log.info("Seeded demo data. Log in with demo@foundry.app / demo1234");
    }

    private void seed(User owner, ItemType type, String title, String category, String location,
                      int daysAgo, ItemStatus status, String description) {
        Item item = new Item(owner);
        item.setType(type);
        item.setTitle(title);
        item.setCategory(category);
        item.setLocation(location);
        item.setDescription(description);
        item.setEventDate(LocalDate.now().minusDays(daysAgo));
        item.setStatus(status);
        itemRepository.save(item);
    }
}
