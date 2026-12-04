package org.example.eventproo.service;

import org.example.eventproo.dto.request.EvenementCreateRequest;
import org.example.eventproo.entity.Evenement;
import org.example.eventproo.enums.StatutEvenement;
import org.example.eventproo.repository.EvenementRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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

    @Test
    void testCreerEvenement() {
        EvenementCreateRequest request = new EvenementCreateRequest();
        request.setTitre("Festival de Musique");
        request.setLieu("Casablanca");
        request.setDateDebut(Instant.now().plusSeconds(86400));
        request.setCapacite(1000);

        when(evenementRepository.save(any(Evenement.class))).thenAnswer(invocation -> {
            Evenement evenementSauvegarde = invocation.getArgument(0);
            evenementSauvegarde.setId(1L);
            return evenementSauvegarde;
        });

        Evenement resultat = evenementService.creerEvenement(request);

        assertNotNull(resultat);
        assertEquals("Festival de Musique", resultat.getTitre());
        assertEquals("Casablanca", resultat.getLieu());
        assertEquals(1000, resultat.getCapacite());
        assertEquals(StatutEvenement.DRAFT, resultat.getStatut());
        verify(evenementRepository, times(1)).save(any(Evenement.class));
    }
}