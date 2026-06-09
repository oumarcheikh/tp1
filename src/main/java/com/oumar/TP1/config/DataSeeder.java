package com.oumar.TP1.config;

import java.math.BigDecimal;
import java.util.List;
import java.util.logging.Logger;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.oumar.TP1.model.Product;
import com.oumar.TP1.repository.ProductRepository;

/**
 * Insère quelques produits de démonstration au démarrage.
 *
 * <p>Bonne pratique : limité au profil {@code dev} (annotation {@link Profile})
 * pour ne jamais polluer la base de production.</p>
 */
@Component
@Profile("dev")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = Logger.getLogger(DataSeeder.class.getName());

    private final ProductRepository repository;

    public DataSeeder(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        repository.saveAll(List.of(
                new Product(null, "Clavier mécanique", new BigDecimal("49.90"), "Switches rouges, rétroéclairé"),
                new Product(null, "Souris ergonomique", new BigDecimal("29.50"), "6 boutons, capteur 16000 DPI"),
                new Product(null, "Écran 27\"", new BigDecimal("199.00"), "QHD 165 Hz")
        ));
        log.info("Données de démonstration insérées : " + repository.count() + " produits");
    }
}
