package org.example.eventproo.repository;
import org.example.eventproo.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    @Query("""
    SELECT DISTINCT r
    FROM Reservation r
    JOIN r.client cl
    JOIN r.lignes l
    JOIN l.categorie c
    JOIN c.evenement e
    WHERE r.statut = 'CONFIRMED'
      AND cl.email = :email
      AND c.nom = :nomCategorie
      AND l.quantite >= :quantiteMin
      AND e.titre = :titreEvenement
""")
    List<Reservation> findReservationsConfirmees(
            @Param("email") String email,
            @Param("nomCategorie") String nomCategorie,
            @Param("quantiteMin") int quantiteMin,
            @Param("titreEvenement") String titreEvenement
    );
}