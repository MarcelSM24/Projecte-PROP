package gestio.enquestes.drivers;

import gestio.enquestes.domini.controladors.CtrlClustering;
import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.Pregunta;
import gestio.enquestes.domini.models.PreguntaConjuntsNoOrdenada;
import gestio.enquestes.domini.models.PreguntaLliure;
import gestio.enquestes.domini.models.PreguntaNumerica;
import gestio.enquestes.domini.models.PreguntaUnicaNoOrdenada;
import gestio.enquestes.domini.models.PreguntaUnicaOrdenada;
import gestio.enquestes.domini.models.RespostaAEnquesta;
import gestio.enquestes.domini.models.RespostaAPregunta;
import gestio.enquestes.domini.models.RespostaConjuntsNoOrdenada;
import gestio.enquestes.domini.models.RespostaLliure;
import gestio.enquestes.domini.models.RespostaNumerica;
import gestio.enquestes.domini.models.RespostaUnicaNoOrdenada;
import gestio.enquestes.domini.models.RespostaUnicaOrdenada;
import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.distancies.TipusDistancia;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Driver de consola per provar funcionalitats de clustering.
 *
 * <p>Executar amb Gradle:
 * <pre>
 *   ./gradlew run --args='clustering [k] [algoritme] [distancia]'
 * </pre>
 * Paràmetres opcionals:
 * <ul>
 *   <li>k: nombre de clusters (per defecte 2)</li>
 *   <li>algoritme: {kmeans-random, kmeans-plusplus, kmeans-singlepass-random, kmeans-singlepass-plusplus}</li>
 *   <li>distancia: {MANHATTAN, EUCLIDIANA}</li>
 * </ul>
 * 
 * <p>Algoritmes disponibles:
 * <ul>
 *   <li>kmeans-random: K-means iteratiu amb inicialització aleatòria</li>
 *   <li>kmeans-plusplus: K-means iteratiu amb inicialització K-means++</li>
 *   <li>kmeans-singlepass-random: K-means d'una sola passada (sense iteracions) amb inicialització aleatòria</li>
 *   <li>kmeans-singlepass-plusplus: K-means d'una sola passada (sense iteracions) amb inicialització K-means++</li>
 * </ul>
 * </p>
 */
public class ClusteringDriver {

    public static void main(String[] args) {
        int k = args.length > 0 ? Integer.parseInt(args[0]) : 2;
        String algoritme = args.length > 1 ? args[1] : "kmeans-plusplus";
        TipusDistancia distancia = args.length > 2
                ? TipusDistancia.valueOf(args[2].toUpperCase(Locale.ROOT))
                : TipusDistancia.MANHATTAN;

        Enquesta enquesta = crearEnquestaDeProva();

        CtrlClustering ctrlClustering = new CtrlClustering();
        String clusteringId = ctrlClustering.executarClustering(enquesta, k, algoritme, distancia);
        Clustering clustering = ctrlClustering.getClustering(clusteringId);

        System.out.println("=== DRIVER CLUSTERING ===");
        System.out.println("Enquesta: " + enquesta.getTitol());
        System.out.println("Algoritme: " + algoritme);
        System.out.println("Distància global: " + distancia);
        System.out.println("k: " + k);
        System.out.printf(Locale.ROOT, "Coeficient de Silhouette: %.4f%n",
                clustering.getCoeficientSilhouette());
        System.out.println();

        List<RespostaAEnquesta> respostes = enquesta.getRespostes();

        for (Cluster cluster : clustering.getClusters()) {
            System.out.println("-- Cluster " + cluster.getId() + " --");
            Integer medoid = cluster.getRepresentantIndex();
            if (medoid != null) {
                System.out.println("Medoide: #" + medoid + " (" + respostes.get(medoid).getContestador() + ")");
            } else {
                System.out.println("Medoide: <no definit>");
            }

            if (cluster.esBuit()) {
                System.out.println("Cluster buit");
            } else {
                System.out.println("Membres:");
                for (int index : cluster.getIndexsIndividus()) {
                    RespostaAEnquesta resposta = respostes.get(index);
                    System.out.println("  #" + index + " -> " + resposta.getContestador());
                }
            }
            System.out.println();
        }
    }

    /**
     * Construeix una enquesta sintètica amb respostes per provar el clustering.
     */
    private static Enquesta crearEnquestaDeProva() {
        Enquesta enquesta = new Enquesta(
                "Enquesta de prova",
                "Respostes sintètiques per validar el clustering",
                "Demo",
                "Driver"
        );

        // Definir preguntes
        PreguntaNumerica pEdat = new PreguntaNumerica("Edat", enquesta, 18, 80);
        PreguntaUnicaOrdenada pFreq = new PreguntaUnicaOrdenada(
                "Freqüència d'ús del transport públic",
                enquesta,
                Arrays.asList("Mai", "Poc", "Normal", "Sovint", "Cada dia")
        );
        PreguntaUnicaNoOrdenada pColor = new PreguntaUnicaNoOrdenada(
                "Color preferit",
                enquesta,
                Arrays.asList("Blau", "Vermell", "Verd", "Groc")
        );
        PreguntaConjuntsNoOrdenada pAficions = new PreguntaConjuntsNoOrdenada(
                "Aficions",
                enquesta,
                Arrays.asList("Esport", "Lectura", "Música", "Cuina", "Videojocs")
        );
        Pregunta pComentari = new PreguntaLliure("Comentari lliure", enquesta);

        enquesta.afegirPregunta(pEdat);
        enquesta.afegirPregunta(pFreq);
        enquesta.afegirPregunta(pColor);
        enquesta.afegirPregunta(pAficions);
        enquesta.afegirPregunta(pComentari);

        // Respostes per dos perfils diferenciats
        afegirResposta(enquesta, "Anna", 24, 3, 0, Arrays.asList(0, 1), "M'agrada la ciutat.");
        afegirResposta(enquesta, "Bernat", 27, 4, 0, Arrays.asList(0, 2), "Sempre en moviment.");
        afegirResposta(enquesta, "Carla", 22, 3, 1, Arrays.asList(1, 2), "Sóc fan de concerts.");

        afegirResposta(enquesta, "David", 55, 1, 2, Arrays.asList(3), "Prefereixo la tranquil·litat.");
        afegirResposta(enquesta, "Eva", 52, 0, 2, Arrays.asList(3, 4), "M'agrada llegir a casa.");
        afegirResposta(enquesta, "Francesc", 48, 1, 3, Arrays.asList(1, 4), "Gaudeixo cuinant.");

        return enquesta;
    }

    private static void afegirResposta(Enquesta enquesta,
                                       String contestador,
                                       int edat,
                                       int freqTransport,
                                       int colorPreferit,
                                       List<Integer> aficions,
                                       String comentari) {

        List<RespostaAPregunta> respostes = new ArrayList<>();
        // Pregunta numerica: min i max segons construcció
        respostes.add(new RespostaNumerica(edat, 80, 18));
        // Ordinal (0..4)
        respostes.add(new RespostaUnicaOrdenada(freqTransport, 5));
        // Nominal (0..3)
        respostes.add(new RespostaUnicaNoOrdenada(colorPreferit));
        // Conjunt (indices aficions)
        respostes.add(new RespostaConjuntsNoOrdenada(new ArrayList<>(aficions), 5));
        // String lliure
        respostes.add(new RespostaLliure(comentari));

        RespostaAEnquesta resposta = new RespostaAEnquesta(contestador, enquesta, respostes);
        enquesta.afegirResposta(resposta);
    }
}

