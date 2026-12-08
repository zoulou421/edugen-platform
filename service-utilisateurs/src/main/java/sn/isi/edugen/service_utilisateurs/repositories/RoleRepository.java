package sn.isi.edugen.service_utilisateurs.repositories;


import org.springframework.data.jpa.repository.JpaRepository;
import sn.isi.edugen.service_utilisateurs.entities.Role;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Integer> {
    Optional<Role> findByLibelle(String libelle);
}