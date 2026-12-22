package ca.uqam.info.inf5153;

import ca.uqam.info.inf5153.api.CoursResource;
import ca.uqam.info.inf5153.api.DependencyBinder;
import ca.uqam.info.inf5153.api.EnseignantResource;
import ca.uqam.info.inf5153.api.EtudiantResource;
import ca.uqam.info.inf5153.api.FacturationResource;
import ca.uqam.info.inf5153.api.GroupeCoursResource;
import ca.uqam.info.inf5153.api.InscriptionResource;
import ca.uqam.info.inf5153.api.SessionResource;
import ca.uqam.info.inf5153.api.erreur.JsonMappingExceptionMapper;
import ca.uqam.info.inf5153.api.erreur.JsonParseExceptionMapper;
import java.io.IOException;
import java.net.URI;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

/**
 * Classe principale de l'API REST des inscriptions.
 */
public class InscriptionsAPI {

    /** URI de base sur laquelle le serveur HTTP Grizzly ecoutera. */
    public static final String BASE_URI = "http://localhost:9090/api/";

    /**
     * Constructeur prive : classe utilitaire, non instanciable.
     */
    private InscriptionsAPI() {
    }

    /**
     * Demarrer le serveur HTTP Grizzly pour exposer les ressources JAX-RS definies
     * dans cette application.
     *
     * @return serveur HTTP Grizzly
     */
    public static HttpServer startServer() {
        // Creer une configuration de ressources
        ResourceConfig rc = new ResourceConfig();
        rc.register(new DependencyBinder());

        // Ressources de l'API (une ligne par classe *Resource)
        rc.register(CoursResource.class);
        rc.register(EnseignantResource.class);
        rc.register(EtudiantResource.class);
        rc.register(GroupeCoursResource.class);
        rc.register(InscriptionResource.class);
        rc.register(SessionResource.class);
        rc.register(FacturationResource.class);

        // Gestion des erreurs de syntaxe et de conversion JSON pour toutes les ressources.
        rc.register(JsonParseExceptionMapper.class);
        rc.register(JsonMappingExceptionMapper.class);

        // Creer et demarrer une nouvelle instance du serveur HTTP Grizzly
        // et exposer l'application Jersey a l'URI de base
        return GrizzlyHttpServerFactory.createHttpServer(URI.create(BASE_URI), rc);
    }

    /**
     * Demarrer l'API et l'arreter quand l'utilisateur appuie sur Entree.
     *
     * @param args arguments de la ligne de commande (ignores)
     * @throws IOException si la lecture du clavier echoue
     */
    public static void main(String[] args) throws IOException {
        // Demarrer le serveur Grizzly
        final HttpServer server = startServer();
        System.out.println("L'API Jersey des inscriptions demarre a cette URI : " + BASE_URI);
        System.out.println("Appuyez sur Entree pour l'arreter...");
        System.in.read();
        server.shutdownNow();
    }
}
