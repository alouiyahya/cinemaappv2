package com.aflami.config;

import com.aflami.model.FilmRating;
import com.aflami.model.FilmRatingPk;
import com.aflami.entity.User;
import com.aflami.model.*;
import com.aflami.model.Customers.Role;
import com.aflami.model.Personne.TypePersonne;
import com.aflami.repository.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired private FilmRepository filmRepository;
    @Autowired private GenreRepository genreRepository;
    @Autowired private NationaliteRepository nationaliteRepository;
    @Autowired private PersonneRepository personneRepository;
    @Autowired private SalleRepository salleRepository;
    @Autowired private SeanceRepository seanceRepository;
    @Autowired private MediaRepository mediaRepository;
    @Autowired private FilmRatingRepository filmRatingRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private CustomersRepository customersRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {

        // ===== Admin user =====
        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@aflami.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            userRepository.save(admin);
            System.out.println(">>> Compte admin par defaut cree : admin / admin123");
        }

        // ===== Donnees de demonstration (une seule fois) =====
        if (filmRepository.count() > 0) {
            System.out.println(">>> Donnees deja existantes, initialisation ignoree.");
            return;
        }

        System.out.println(">>> Initialisation des donnees de demonstration...");

        // ----- Nationalites -----
        Nationalite american = new Nationalite();
        american.setLibelle("Americaine");
        american = nationaliteRepository.save(american);

        Nationalite british = new Nationalite();
        british.setLibelle("Britannique");
        british = nationaliteRepository.save(british);

        Nationalite french = new Nationalite();
        french.setLibelle("Francaise");
        french = nationaliteRepository.save(french);

        // ----- Genres -----
        Genre action = new Genre();
        action.setLibelle("Action");
        action = genreRepository.save(action);

        Genre drama = new Genre();
        drama.setLibelle("Drama");
        drama = genreRepository.save(drama);

        Genre scienceFiction = new Genre();
        scienceFiction.setLibelle("Science Fiction");
        scienceFiction = genreRepository.save(scienceFiction);

        Genre war = new Genre();
        war.setLibelle("War");
        war = genreRepository.save(war);

        // ----- Realisateurs -----
        Personne nolan = new Personne();
        nolan.setNom("Nolan");
        nolan.setPrenom("Christopher");
        nolan.setTypePersonne(TypePersonne.REALISATEUR);
        nolan.setNationalite(american);

        Personne villeneuve = new Personne();
        villeneuve.setNom("Villeneuve");
        villeneuve.setPrenom("Denis");
        villeneuve.setTypePersonne(TypePersonne.REALISATEUR);
        villeneuve.setNationalite(french);

        personneRepository.saveAll(Arrays.asList(nolan, villeneuve));

        // ----- Acteurs -----
        Personne diCaprio = new Personne();
        diCaprio.setNom("DiCaprio");
        diCaprio.setPrenom("Leonardo");
        diCaprio.setTypePersonne(TypePersonne.ACTEUR);
        diCaprio.setNationalite(american);

        Personne bale = new Personne();
        bale.setNom("Bale");
        bale.setPrenom("Christian");
        bale.setTypePersonne(TypePersonne.ACTEUR);
        bale.setNationalite(british);

        Personne chalamet = new Personne();
        chalamet.setNom("Chalamet");
        chalamet.setPrenom("Timothee");
        chalamet.setTypePersonne(TypePersonne.ACTEUR);
        chalamet.setNationalite(american);

        personneRepository.saveAll(Arrays.asList(diCaprio, bale, chalamet));

        // ----- Films -----
        Film inception = new Film();
        inception.setTitre("Inception");
        inception.setDuree(148);
        inception.setAnnee(2010);
        inception.setGenre(action);
        inception.setNationalite(american);
        inception.setRealisateur(nolan);
        inception.setActeurs(Arrays.asList(diCaprio));
        inception.setMedias(new ArrayList<>());

        Film interstellar = new Film();
        interstellar.setTitre("Interstellar");
        interstellar.setDuree(169);
        interstellar.setAnnee(2014);
        interstellar.setGenre(scienceFiction);
        interstellar.setNationalite(american);
        interstellar.setRealisateur(nolan);
        interstellar.setActeurs(Arrays.asList(diCaprio, chalamet));
        interstellar.setMedias(new ArrayList<>());

        Film dunkirk = new Film();
        dunkirk.setTitre("Dunkirk");
        dunkirk.setDuree(106);
        dunkirk.setAnnee(2017);
        dunkirk.setGenre(war);
        dunkirk.setNationalite(british);
        dunkirk.setRealisateur(nolan);
        dunkirk.setActeurs(Arrays.asList(bale));
        dunkirk.setMedias(new ArrayList<>());

        Film dune = new Film();
        dune.setTitre("Dune");
        dune.setDuree(155);
        dune.setAnnee(2021);
        dune.setGenre(scienceFiction);
        dune.setNationalite(american);
        dune.setRealisateur(villeneuve);
        dune.setActeurs(Arrays.asList(chalamet));
        dune.setMedias(new ArrayList<>());

        filmRepository.saveAll(Arrays.asList(inception, interstellar, dunkirk, dune));

        // ----- Salles -----
        Salle salle1 = new Salle();
        salle1.setNumero(1);
        salle1.setCapacite(150);
        salle1 = salleRepository.save(salle1);

        Salle salle2 = new Salle();
        salle2.setNumero(2);
        salle2.setCapacite(200);
        salle2 = salleRepository.save(salle2);

        Salle salle3 = new Salle();
        salle3.setNumero(3);
        salle3.setCapacite(180);
        salle3 = salleRepository.save(salle3);

        // ----- Seances (dates futures dynamiques) -----
        SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat sdfTime = new SimpleDateFormat("HH:mm");
        long dayMs = 24L * 60 * 60 * 1000;
        long now   = System.currentTimeMillis();

        createSeance(inception,    salle1, sdfDate, sdfTime, now + 1 * dayMs, "18:00", "20:30");
        createSeance(interstellar, salle2, sdfDate, sdfTime, now + 2 * dayMs, "15:00", "17:50");
        createSeance(dunkirk,      salle3, sdfDate, sdfTime, now + 3 * dayMs, "20:00", "21:45");
        createSeance(inception,    salle2, sdfDate, sdfTime, now + 4 * dayMs, "15:00", "17:30");
        createSeance(dunkirk,      salle1, sdfDate, sdfTime, now + 5 * dayMs, "18:00", "19:45");
        createSeance(dune,         salle3, sdfDate, sdfTime, now + 6 * dayMs, "20:00", "22:35");

        // ----- Medias -----
        Media trailer = new Media();
        trailer.setMedia("./media/inception.mp4");
        trailer.setTypeMedia(Media.TypeMedia.VIDEO);
        trailer.setFilm(inception);
        mediaRepository.save(trailer);

        Media poster = new Media();
        poster.setMedia("https://example.com/interstellar.jpg");
        poster.setTypeMedia(Media.TypeMedia.IMAGE);
        poster.setFilm(interstellar);
        mediaRepository.save(poster);

        Media script = new Media();
        script.setMedia("https://example.com/dune_script.pdf");
        script.setTypeMedia(Media.TypeMedia.DOCUMENT);
        script.setFilm(dune);
        mediaRepository.save(script);

        // ----- Clients (Customers) -----
        Customers customer1 = new Customers();
        customer1.setFirstname("John");
        customer1.setLastname("Doe");
        customer1.setEmail("john.doe@example.com");
        customer1.setPassword(passwordEncoder.encode("customer123"));
        customer1.setRole(Role.CUSTOMER);
        customer1 = customersRepository.save(customer1);

        Customers customer2 = new Customers();
        customer2.setFirstname("Jane");
        customer2.setLastname("Smith");
        customer2.setEmail("jane.smith@example.com");
        customer2.setPassword(passwordEncoder.encode("customer123"));
        customer2.setRole(Role.CUSTOMER);
        customer2 = customersRepository.save(customer2);

        // Admin customer (for Angular frontend)
        Customers adminCustomer = new Customers();
        adminCustomer.setFirstname("Admin");
        adminCustomer.setLastname("CineProject");
        adminCustomer.setEmail("admin@cineproject.com");
        adminCustomer.setPassword(passwordEncoder.encode("admin123"));
        adminCustomer.setRole(Role.ADMIN);
        customersRepository.save(adminCustomer);

        System.out.println(">>> Comptes Angular par defaut :");
        System.out.println(">>>   Admin    : admin@cineproject.com / admin123");
        System.out.println(">>>   Customer : john.doe@example.com / customer123");
        System.out.println(">>>   Customer : jane.smith@example.com / customer123");

        // ----- Notes (FilmRating) -----
        if (inception.getId() != null && customer1.getId() != null) {
            FilmRating r1 = new FilmRating();
            r1.setPk(new FilmRatingPk(inception.getId(), customer1.getId()));
            r1.setScore(5);
            filmRatingRepository.save(r1);
        }
        if (interstellar.getId() != null && customer2.getId() != null) {
            FilmRating r2 = new FilmRating();
            r2.setPk(new FilmRatingPk(interstellar.getId(), customer2.getId()));
            r2.setScore(4);
            filmRatingRepository.save(r2);
        }

        System.out.println(">>> Donnees de demonstration creees avec succes !");
        System.out.println(">>> " + filmRepository.count() + " films, "
                + personneRepository.count() + " personnes, "
                + seanceRepository.count() + " seances, "
                + customersRepository.count() + " clients");
    }

    /** Helper : cree et sauvegarde une seance */
    private void createSeance(Film film, Salle salle,
            SimpleDateFormat sdfDate, SimpleDateFormat sdfTime,
            long dateMs, String heureDebut, String heureFin) throws Exception {
        Seance s = new Seance();
        s.setFilm(film);
        s.setSalle(salle);
        s.setDateProjection(sdfDate.parse(sdfDate.format(new java.util.Date(dateMs))));
        s.setHeureDebut(sdfTime.parse(heureDebut));
        s.setHeureFin(sdfTime.parse(heureFin));
        seanceRepository.save(s);
    }
}