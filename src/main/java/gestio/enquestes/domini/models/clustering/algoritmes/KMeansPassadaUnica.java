package gestio.enquestes.domini.models.clustering.algoritmes;

import gestio.enquestes.domini.models.Enquesta;
import gestio.enquestes.domini.models.clustering.Cluster;
import gestio.enquestes.domini.models.clustering.Clustering;
import gestio.enquestes.domini.models.clustering.distancies.IDistancia;

import java.util.List;

/**
 * Implementació d'un algoritme de clustering amb una sola passada (sense iteracions).
 *
 * <p><strong>NOTA IMPORTANT:</strong> Aquest NO és l'algoritme K-means estàndard.
 * K-means per definició és un algoritme iteratiu que recalcula els medoids fins
 * a la convergència. Aquest algoritme és una variant simplificada que només
 * fa una assignació inicial sense iteracions.</p>
 *
 * <p><strong>Com funciona:</strong>
 * <ol>
 *   <li>Inicialitza k medoids amb l'estratègia seleccionada (aleatòria o K-means++)</li>
 *   <li>Assigna cada individu al cluster del medoid més proper</li>
 *   <li>FI (no recalcula medoids, no itera)</li>
 * </ol>
 * </p>
 *
 * <p><strong>Quan utilitzar:</strong>
 * <ul>
 *   <li>✅ Quan la velocitat és crítica i acceptes una qualitat lleugerament menor</li>
 *   <li>✅ Quan les dades estan ben separades i utilitzes inicialització K-means++</li>
 *   <li>❌ NO per a la majoria de casos: utilitza {@link KMeans} iteratiu per millor qualitat</li>
 * </ul>
 * </p>
 *
 * <p><strong>Comparació amb K-means iteratiu:</strong>
 * <ul>
 *   <li><strong>K-means iteratiu:</strong> Inicialitza → Assigna → Recalcula medoids → Itera fins a convergència</li>
 *   <li><strong>Single Pass:</strong> Inicialitza → Assigna → FI</li>
 * </ul>
 * </p>
 *
 * <p>Aquest algoritme accepta qualsevol estratègia d'inicialització, maximitzant
 * la modularitat del sistema.</p>
 */
public class KMeansPassadaUnica extends KMeansBase {

    /**
     * Constructor amb una estratègia d'inicialització.
     *
     * @param inicialitzacio Estratègia d'inicialització dels medoids
     */
    public KMeansPassadaUnica(IInicialitzacioKMeans inicialitzacio) {
        super(inicialitzacio);
    }

    /**
     * Constructor amb inicialització K-means++ (per compatibilitat).
     */
    public KMeansPassadaUnica() {
        super(new InicialitzacioKMeansPlusPlus());
    }

    @Override
    public Clustering executar(Enquesta enquesta, int k, IDistancia funcioDistancia) {
        validarParametres(enquesta, k, funcioDistancia);

        // Crear l'objecte Clustering
        Clustering clustering = new Clustering(k, enquesta, funcioDistancia);

        // Inicialitzar medoids amb l'estratègia seleccionada
        List<Integer> medoids = inicialitzacio.inicialitzarMedoids(enquesta, k, funcioDistancia);

        // Crear clusters
        List<Cluster> clusters = crearClustersInicials(medoids, clustering);

        // Assignar cada individu al cluster més proper (una sola vegada, sense iteracions)
        int numIndividus = enquesta.getNumRespostes();
        for (int i = 0; i < numIndividus; i++) {
            int clusterMesProper = trobarClusterMesProper(i, clusters, clustering, funcioDistancia);
            clusters.get(clusterMesProper).afegirIndividu(i);
        }

        // Assignar clusters al resultat
        clustering.setClusters(clusters);

        return clustering;
    }

    @Override
    public String getNom() {
        return "K-Means Single Pass (" + inicialitzacio.getNom() + ")";
    }

}

