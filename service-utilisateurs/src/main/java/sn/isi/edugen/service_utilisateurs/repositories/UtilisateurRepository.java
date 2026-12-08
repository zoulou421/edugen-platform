package sn.isi.edugen.service_utilisateurs.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sn.isi.edugen.service_utilisateurs.entities.Utilisateur;
import java.util.Optional;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Integer> {
    Optional<Utilisateur> findByEmail(String email);
    Optional<Utilisateur> findByKeycloakId(String keycloakId);
    boolean existsByEmail(String email);
}
