package sn.isi.edugen.service_generation.clients;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.Map;

@Component
public class PedagogiqueClient {

    private static final Logger log = LoggerFactory.getLogger(PedagogiqueClient.class);

    private final RestClient restClient;
    private final String baseUrl;

    public PedagogiqueClient(
            @Value("${edugen.services.pedagogique-url:http://localhost:8083}") String baseUrl) {
        this.baseUrl = baseUrl;
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public void enregistrerCours(
            Integer utilisateurId,
            Integer matiereId,
            String titre,
            String consigne,
            String contenu,
            String niveau) {

        Map<String, Object> payload = new HashMap<>();
        payload.put("utilisateurId", utilisateurId);
        payload.put("matiereId", matiereId);
        payload.put("titre", titre);
        payload.put("consigne", consigne);
        payload.put("contenu", contenu);
        payload.put("niveau", niveau);
        payload.put("typeContenu", "COURS");
        payload.put("statut", "GENERE");

        try {
            restClient.post()
                    .uri("/api/cours")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();

            log.info("Cours '{}' persisté avec succès dans service-pedagogique ({})", titre, baseUrl);
        } catch (Exception ex) {
            log.error("Échec de la persistance du cours '{}' dans service-pedagogique ({}) : {}",
                    titre, baseUrl, ex.getMessage());
        }
    }
}