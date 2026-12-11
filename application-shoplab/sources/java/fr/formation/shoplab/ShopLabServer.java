package fr.formation.shoplab;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.net.BindException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * ShopLab, l'application de démonstration testée pendant la formation.
 *
 * <p>Mini serveur HTTP (JDK uniquement, aucune dépendance) qui sert les pages HTML/CSS/JS
 * embarquées dans le jar. Lancement : {@code java -jar shoplab.jar [port]}, port 8765 par défaut.</p>
 */
public final class ShopLabServer {

    private static final int PORT_PAR_DEFAUT = 8765;
    private static final String RACINE = "/shoplab";
    private static final Map<String, String> TYPES_MIME = Map.of(
            "html", "text/html; charset=utf-8",
            "css", "text/css; charset=utf-8",
            "js", "text/javascript; charset=utf-8",
            "svg", "image/svg+xml",
            "json", "application/json; charset=utf-8",
            "png", "image/png",
            "ico", "image/x-icon");

    private ShopLabServer() {
    }

    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : PORT_PAR_DEFAUT;
        ExecutorService executeur = Executors.newFixedThreadPool(8);
        List<HttpServer> serveurs = new ArrayList<>();
        try {
            serveurs.add(creer("127.0.0.1", port, executeur));
        } catch (BindException e) {
            System.err.println();
            System.err.println("  Le port " + port + " est déjà utilisé.");
            System.err.println("  ShopLab est peut-être déjà démarrée : ouvrez http://localhost:" + port);
            System.err.println("  Sinon, choisissez un autre port : java -jar shoplab.jar 9000");
            System.err.println("  (et lancez alors les tests avec -Dbase.url=http://localhost:9000)");
            System.exit(1);
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de démarrer ShopLab", e);
        }
        try {
            // « localhost » peut désigner l'adresse IPv6 : on écoute aussi dessus quand elle existe.
            serveurs.add(creer("::1", port, executeur));
        } catch (IOException ipv6Indisponible) {
            // pas d'IPv6 sur ce poste : 127.0.0.1 suffit
        }
        serveurs.forEach(HttpServer::start);

        System.out.println();
        System.out.println("  ShopLab est démarrée : http://localhost:" + port);
        System.out.println("  Comptes : alice / bob.lent / charlie.bloque - mot de passe : Selenium2026!");
        System.out.println("  Laissez cette fenêtre ouverte pendant les tests. Ctrl+C pour arrêter.");
        System.out.println();
    }

    private static HttpServer creer(String hote, int port, ExecutorService executeur) throws IOException {
        HttpServer serveur = HttpServer.create(new InetSocketAddress(hote, port), 0);
        serveur.createContext("/", ShopLabServer::servir);
        serveur.setExecutor(executeur);
        return serveur;
    }

    private static void servir(HttpExchange echange) throws IOException {
        try {
            String chemin = echange.getRequestURI().getPath();
            if ("/".equals(chemin)) {
                echange.getResponseHeaders().add("Location", "/login.html");
                echange.sendResponseHeaders(302, -1);
                return;
            }
            String dernierSegment = chemin.substring(chemin.lastIndexOf('/') + 1);
            if (chemin.contains("..") || !dernierSegment.contains(".")) {
                introuvable(echange, chemin);
                return;
            }
            try (InputStream ressource = ShopLabServer.class.getResourceAsStream(RACINE + chemin)) {
                if (ressource == null) {
                    introuvable(echange, chemin);
                    return;
                }
                String extension = dernierSegment.substring(dernierSegment.lastIndexOf('.') + 1);
                envoyer(echange, 200, TYPES_MIME.getOrDefault(extension, "application/octet-stream"), ressource.readAllBytes());
            }
        } finally {
            echange.close();
        }
    }

    private static void introuvable(HttpExchange echange, String chemin) throws IOException {
        envoyer(echange, 404, "text/plain; charset=utf-8", ("Introuvable : " + chemin).getBytes(StandardCharsets.UTF_8));
    }

    private static void envoyer(HttpExchange echange, int statut, String type, byte[] corps) throws IOException {
        echange.getResponseHeaders().set("Content-Type", type);
        echange.getResponseHeaders().set("Cache-Control", "no-store");
        if ("HEAD".equalsIgnoreCase(echange.getRequestMethod())) {
            echange.sendResponseHeaders(statut, -1);
            return;
        }
        echange.sendResponseHeaders(statut, corps.length);
        echange.getResponseBody().write(corps);
    }
}
