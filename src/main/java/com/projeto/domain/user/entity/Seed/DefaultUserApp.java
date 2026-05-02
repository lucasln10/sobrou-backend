package com.projeto.domain.user.entity.Seed;

import com.projeto.domain.user.entity.Role;
import com.projeto.domain.user.entity.User;
import com.projeto.domain.transaction.repository.TransactionRepository;
import com.projeto.domain.user.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DefaultUserApp implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TransactionRepository transactionRepository;

    public DefaultUserApp(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            TransactionRepository transactionRepository
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.transactionRepository = transactionRepository;
    }

    @Override
    public void run(String... args) {

        User user = userRepository
                .findByEmail("sobrou@admin.com")
                .orElseGet(this::createDefaultUser);

//        createTransactionsIfNotExists(user);
    }

    // =============================
    // CRIA USUÁRIO PADRÃO
    // =============================
    private User createDefaultUser() {
        User user = new User();
        user.setName("Default Sobrou");
        user.setEmail("sobrou@admin.com");
        user.setPassword(passwordEncoder.encode("1234"));
        user.setRole(Role.ADMIN);

        userRepository.save(user);

        System.out.println(">>> Usuário administrador padrão criado com sucesso!");
        return user;
    }

    // =============================
    // CRIA TRANSAÇÕES MOCK
    // =============================
//    private void createTransactionsIfNotExists(User user) {
//
//        if (transactionRepository.count() > 0) {
//            System.out.println(">>> Transações já existem no banco.");
//            return;
//        }
//
//        List<String> establishments = List.of(
//                "Supermercado Extra",
//                "Amazon",
//                "iFood",
//                "Netflix",
//                "Spotify",
//                "Uber",
//                "Posto Shell"
//        );
//
//        Random random = new Random();
//
//        for (int i = 0; i < 15; i++) {
//            Transaction transaction = new Transaction();
//
//            transaction.setExtract("");
//            transaction.setDate(LocalDate.now());
//            transaction.setLocalTransfer(
//                    establishments.get(random.nextInt(establishments.size()))
//            );
//            transaction.setAmount(
//                    BigDecimal.valueOf(10 + random.nextInt(490))
//            );
//
//            transactionRepository.save(transaction);
//        }
//
//        System.out.println(">>> Seed de transações criado com sucesso!");
//    }
}
