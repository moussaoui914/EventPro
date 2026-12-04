package org.example.eventproo.service;

import org.example.eventproo.dto.request.EvenementCreateRequest;
import org.example.eventproo.entity.CategorieBillet;
import org.example.eventproo.entity.Evenement;
import org.example.eventproo.enums.StatutEvenement;
import org.example.eventproo.repository.EvenementRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EvenementServiceTest {

    @Mock
    private EvenementRepository evenementRepository;

    @InjectMocks
    private EvenementService evenementService;

    // --- Test 1 : Lister tous les événements ---
    @Test
    void testListerTous() {
        Evenement evenement = new Evenement();
        evenement.setTitre("Concert Test");
        when(evenementRepository.findAll()).thenReturn(List.of(evenement));

        List<Evenement> resultat = evenementService.listerTous();

        assertNotNull(resultat);
        assertEquals(1, resultat.size());
        assertEquals("Concert Test", resultat.get(0).getTitre());
        verify(evenementRepository, times(1)).findAll();
    }

    // --- Test 2 : Créer un événement SANS catégories ---
    @Test
    void testCreerEvenementSansCategories() {
        EvenementCreateRequest request = new EvenementCreateRequest();
        request.setTitre("Festival de Musique");
        request.setLieu("Casablanca");
        request.setDateDebut(Instant.now().plusSeconds(86400));
        request.setCapacite(1000);
        request.setCategories(null); // Pas de catégories

        when(evenementRepository.save(any(Evenement.class))).thenAnswer(invocation -> {
            Evenement e = invocation.getArgument(0);
            e.setId(1L);
            return e;
        });

        Evenement resultat = evenementService.creerEvenement(request);

        assertNotNull(resultat);
        assertEquals("Festival de Musique", resultat.getTitre());
        assertEquals(StatutEvenement.DRAFT, resultat.getStatut());
        assertNull(resultat.getCategories()); // Vérifie que les catégories sont nulles
        verify(evenementRepository, times(1)).save(any(Evenement.class));
    }

    // --- Test 3 : Créer un événement AVEC catégories (pour couvrir la boucle) ---
    @Test
    void testCreerEvenementAvecCategories() {
        EvenementCreateRequest request = new EvenementCreateRequest();
        request.setTitre("Concert VIP");
        request.setLieu("Rabat");
        request.setDateDebut(Instant.now().plusSeconds(86400));
        request.setCapacite(500);

        // Création d'une catégorie dans la requête
        EvenementCreateRequest.CategorieRequest catRequest = new EvenementCreateRequest.CategorieRequest();
        catRequest.setNom("VIP");
        catRequest.setPrixUnitaire(BigDecimal.valueOf(500));
        catRequest.setQuantiteTotale(100);

        request.setCategories(List.of(catRequest));

        when(evenementRepository.save(any(Evenement.class))).thenAnswer(invocation -> {
            Evenement e = invocation.getArgument(0);
            e.setId(2L);
            return e;
        });

        Evenement resultat = evenementService.creerEvenement(request);

        assertNotNull(resultat);
        assertEquals("Concert VIP", resultat.getTitre());
        assertNotNull(resultat.getCategories());
        assertEquals(1, resultat.getCategories().size());

        CategorieBillet cat = resultat.getCategories().get(0);
        assertEquals("VIP", cat.getNom());
        assertEquals(BigDecimal.valueOf(500), cat.getPrixUnitaire());
        assertEquals(100, cat.getQuantiteTotale());

        verify(evenementRepository, times(1)).save(any(Evenement.class));
    }
}