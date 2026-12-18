package sn.isi.edugen.service_pedagogique;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Point d'entrée principal du microservice {@code service-pedagogique} (Port 8083).
 * <p>
 * Selon le Tableau 27 et la Figure 12 du mémoire EduGen, ce microservice assure :
 * </p>
 * <ul>
 *     <li><b>F3</b> : Gestion des ressources pédagogiques (ajout, mise à jour, suppression) ;</li>
 *     <li><b>F10</b> : Validation pédagogique des contenus générés par l'enseignant ;</li>
 *     <li><b>F11</b> : Consultation des contenus pédagogiques générés et publiés ;</li>
 *     <li><b>F12</b> : Enregistrement et consultation des résultats de quiz/évaluations ;</li>
 *     <li><b>F17</b> : Publication des contenus validés par l'administrateur.</li>
 * </ul>
 */
@SpringBootApplication // Active l'auto-configuration Spring Boot, le scan des composants et la config Java
@EnableDiscoveryClient // Permet à ce microservice de s'enregistrer auprès d'Eureka Server (service-registration)
public class ServicePedagogiqueApplication {

	/**
	 * Méthode principale qui démarre le contexte Spring Boot du microservice.
	 *
	 * @param args arguments éventuels passés en ligne de commande
	 */
	public static void main(String[] args) {
		// Lance l'application, charge la configuration depuis service-config (port 8888),
		// initialise la connexion PostgreSQL (edugen_db), Kafka et s'enregistre dans Eureka.
		SpringApplication.run(ServicePedagogiqueApplication.class, args);
	}
}