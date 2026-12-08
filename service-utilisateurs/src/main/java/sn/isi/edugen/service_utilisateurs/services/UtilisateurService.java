package sn.isi.edugen.service_utilisateurs.services;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sn.isi.edugen.service_utilisateurs.dtos.UtilisateurRequestDTO;
import sn.isi.edugen.service_utilisateurs.dtos.UtilisateurResponseDTO;
import sn.isi.edugen.service_utilisateurs.entities.Role;
import sn.isi.edugen.service_utilisateurs.entities.Utilisateur;
import sn.isi.edugen.service_utilisateurs.exceptions.DuplicateResourceException;
import sn.isi.edugen.service_utilisateurs.exceptions.ResourceNotFoundException;
import sn.isi.edugen.service_utilisateurs.mappers.UtilisateurMapper;
import sn.isi.edugen.service_utilisateurs.repositories.RoleRepository;
import sn.isi.edugen.service_utilisateurs.repositories.UtilisateurRepository;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service métier de gestion des utilisateurs et de synchronisation avec les jetons JWT Keycloak.
 */
@Service
@Transactional
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final UtilisateurMapper utilisateurMapper;

    public UtilisateurService(UtilisateurRepository utilisateurRepository,
                              RoleRepository roleRepository,
                              UtilisateurMapper utilisateurMapper) {
        this.utilisateurRepository = utilisateurRepository;
        this.roleRepository = roleRepository;
        this.utilisateurMapper = utilisateurMapper;
    }

    @Transactional(readOnly = true)
    public List<UtilisateurResponseDTO> listerTous() {
        return utilisateurRepository.findAll()
                .stream()
                .map(utilisateurMapper::toResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public UtilisateurResponseDTO trouverParId(Integer id) {
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable avec l'ID : " + id));
        return utilisateurMapper.toResponseDto(utilisateur);
    }

    public UtilisateurResponseDTO creer(UtilisateurRequestDTO dto) {
        if (utilisateurRepository.existsByEmail(dto.email())) {
            throw new DuplicateResourceException("Un utilisateur existe déjà avec l'email : " + dto.email());
        }
        Set<Role> roles = resoudreRoles(dto.roles());
        Utilisateur utilisateur = utilisateurMapper.toEntity(dto, roles);
        return utilisateurMapper.toResponseDto(utilisateurRepository.save(utilisateur));
    }

    public UtilisateurResponseDTO mettreAJour(Integer id, UtilisateurRequestDTO dto) {
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable avec l'ID : " + id));

        utilisateurRepository.findByEmail(dto.email())
                .filter(existant -> !existant.getId().equals(id))
                .ifPresent(existant -> {
                    throw new DuplicateResourceException("L'adresse email est déjà utilisée : " + dto.email());
                });

        Set<Role> roles = resoudreRoles(dto.roles());
        utilisateurMapper.updateEntityFromDto(dto, utilisateur, roles);
        return utilisateurMapper.toResponseDto(utilisateurRepository.save(utilisateur));
    }

    public void supprimer(Integer id) {
        if (!utilisateurRepository.existsById(id)) {
            throw new ResourceNotFoundException("Utilisateur introuvable avec l'ID : " + id);
        }
        utilisateurRepository.deleteById(id);
    }

    /**
     * Synchronise automatiquement l'utilisateur connecté dans PostgreSQL à partir des claims de son JWT Keycloak.
     */
    public UtilisateurResponseDTO synchroniserDepuisJwt(Jwt jwt) {
        String keycloakId = jwt.getSubject();
        String email = jwt.getClaimAsString("email");
        String nom = jwt.getClaimAsString("family_name") != null ? jwt.getClaimAsString("family_name") : "Utilisateur";
        String prenom = jwt.getClaimAsString("given_name") != null ? jwt.getClaimAsString("given_name") : "EduGen";

        Utilisateur utilisateur = utilisateurRepository.findByKeycloakId(keycloakId)
                .or(() -> email != null ? utilisateurRepository.findByEmail(email) : Optional.empty())
                .orElseGet(() -> {
                    Utilisateur nouveau = new Utilisateur();
                    nouveau.setKeycloakId(keycloakId);
                    nouveau.setEmail(email != null ? email : keycloakId + "@edugen.local");
                    nouveau.setNom(nom);
                    nouveau.setPrenom(prenom);
                    nouveau.setStatut("ACTIF");
                    return nouveau;
                });

        utilisateur.setKeycloakId(keycloakId);
        if (email != null) utilisateur.setEmail(email);
        if (jwt.getClaimAsString("family_name") != null) utilisateur.setNom(nom);
        if (jwt.getClaimAsString("given_name") != null) utilisateur.setPrenom(prenom);

        Set<Role> rolesJwt = extraireRolesDepuisJwt(jwt);
        if (!rolesJwt.isEmpty()) {
            utilisateur.setRoles(rolesJwt);
        } else if (utilisateur.getRoles().isEmpty()) {
            utilisateur.setRoles(resoudreRoles(Set.of("ROLE_APPRENANT")));
        }

        return utilisateurMapper.toResponseDto(utilisateurRepository.save(utilisateur));
    }

    private Set<Role> resoudreRoles(Set<String> libelles) {
        if (libelles == null || libelles.isEmpty()) {
            return resoudreRoles(Set.of("ROLE_APPRENANT"));
        }
        return libelles.stream()
                .map(libelle -> roleRepository.findByLibelle(libelle)
                        .orElseGet(() -> roleRepository.save(new Role(libelle))))
                .collect(Collectors.toSet());
    }

    @SuppressWarnings("unchecked")
    private Set<Role> extraireRolesDepuisJwt(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess == null || !(realmAccess.get("roles") instanceof Collection<?> rawRoles)) {
            return Collections.emptySet();
        }
        Set<String> libelles = rawRoles.stream()
                .map(Object::toString)
                .filter(r -> r.startsWith("ROLE_") || r.equals("ADMIN") || r.equals("ENSEIGNANT") || r.equals("APPRENANT"))
                .map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r)
                .collect(Collectors.toSet());
        return libelles.isEmpty() ? Collections.emptySet() : resoudreRoles(libelles);
    }
}