package gestio.enquestes.domini.models.clustering;

import gestio.enquestes.domini.models.*;
import gestio.enquestes.domini.models.clustering.avaluacio.CoeficientSilhouette;
import gestio.enquestes.domini.models.clustering.avaluacio.IAvaluacioClustering;
import gestio.enquestes.domini.models.clustering.distancies.DistanciaHeterogenia;
import gestio.enquestes.domini.models.clustering.distancies.TipusDistancia;
import gestio.enquestes.domini.models.clustering.distancies.distanciesLocals.IDistanciaLocal;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa el resultat d'un procés de clustering.
 *
 * Conté:
 * - El conjunt de clusters obtinguts
 * - Les dades originals (enquestes resoltes)
 * - La funció de distància utilitzada
 * - Mètriques d'avaluació (coeficient de silhouette, etc.)
 * 
 * @author Marcel Sanz Magnusson
 */
public class Clustering {

    private List<Cluster> clusters; /** Llista de clusters */   
    private Enquesta enquesta; /** Enquesta */
    private DistanciaHeterogenia funcioDistancia; /** Funció de distància */
    private int k; /** Nombre de clusters */
    private Double coeficientSilhouette; /** Coeficient de silhouette */

    /**
     * Constructor que crea un clustering amb els paràmetres especificats.
     *
     * @param k Nombre de clusters
     * @param enquesta Enquestes resoltes originals
     * @param funcioDistancia Funció de distància a utilitzar
     */
    public Clustering(int k, Enquesta enquesta, DistanciaHeterogenia funcioDistancia) {
        if (k <= 0) {
            throw new IllegalArgumentException("El nombre de clusters (k) ha de ser positiu");
        }
        if (enquesta == null) {
            throw new IllegalArgumentException("Les dades originals no poden ser null");
        }
        int numIndividus = enquesta.getNumRespostes();
        if (numIndividus == 0) {
            throw new IllegalArgumentException("Les dades originals no poden estar buides");
        }
        if (k > numIndividus) {
            throw new IllegalArgumentException(
                    "El nombre de clusters (k=" + k + ") no pot ser superior al nombre d'individus (" +
                            numIndividus + ")"
            );
        }
        if (funcioDistancia == null) {
            throw new IllegalArgumentException("La funció de distància no pot ser null");
        }

        this.k = k;
        this.enquesta = enquesta;
        this.funcioDistancia = funcioDistancia;
        this.clusters = new ArrayList<>();
        this.coeficientSilhouette = null;
    }


    public void afegirCluster(Cluster cluster) {
        if (cluster == null) {
            throw new IllegalArgumentException("El cluster no pot ser null");
        }
        clusters.add(cluster);
    }

    /**
     * Avalua aquest clustering amb el Coeficient de Silhouette i actualitza el coeficient.
     * 
     * @return Coeficient de Silhouette calculat
     */
    public double avaluarAmbSilhouette() {
        CoeficientSilhouette silhouette = new CoeficientSilhouette();
        double coeficient = silhouette.avaluar(this);
        this.setCoeficientSilhouette(coeficient);
        return coeficient;
    }
    
    /**
     * Avalua aquest clustering amb una mètrica específica.
     * 
     * @param metrica Mètrica a utilitzar
     * @return Valor de la mètrica
     */
    public double avaluar(IAvaluacioClustering metrica) {
        return metrica.avaluar(this);
    }

    /**
     * Calcula el centroide d'un cluster com a mitjana aritmètica dels vectors
     * dels individus que pertanyen al cluster.
     * 
     * @param cluster Cluster per al qual calcular el centroide
     * @return Vector del centroide calculat
     */
    public double[] calcularCentroideCluster(Cluster cluster) {
        List<Integer> membres = cluster.getIndexsIndividus();
        if (membres == null || membres.isEmpty()) {
            // Si el cluster està buit, retornem les coordenades del representant actual
            return cluster.getRepresentant().getCoordenades();
        }
        
        int dimensio = enquesta.getPreguntes().size();
        double[] suma = new double[dimensio];
        int nombreValid = 0;
        
        // Sumar tots els vectors dels membres del cluster
        for (int indexIndividu : membres) {
            double[] vector = getVectorIndividu(indexIndividu);
            for (int i = 0; i < dimensio; i++) {
                suma[i] += vector[i];
            }
            nombreValid++;
        }
        
        // Calcular la mitjana
        if (nombreValid == 0) {
            return cluster.getRepresentant().getCoordenades();
        }
        
        double[] centroide = new double[dimensio];
        for (int i = 0; i < dimensio; i++) {
            centroide[i] = suma[i] / nombreValid;
        }
        
        return centroide;
    }
    
    /**
     * Calcula la distància entre un individu i un centroide.
     * 
     * @param indexIndividu Índex de l'individu
     * @param centroideCoordenades Coordenades del centroide
     * @return Distància calculada
     */
    public double calcularDistanciaACentroide(int indexIndividu, double[] centroideCoordenades) {
        double[] vectorIndividu = getVectorIndividu(indexIndividu);
        
        if (vectorIndividu.length != centroideCoordenades.length) {
            throw new IllegalArgumentException("Les dimensions no coincideixen");
        }
        
        // Utilitzem la distància euclidiana normalitzada
        double sumaQuadrats = 0.0;
        for (int i = 0; i < vectorIndividu.length; i++) {
            double diferencia = vectorIndividu[i] - centroideCoordenades[i];
            sumaQuadrats += diferencia * diferencia;
        }
        
        return Math.sqrt(sumaQuadrats);
    }


    //Getters i setters

    public List<Cluster> getClusters() {
        return Collections.unmodifiableList(clusters);
    }

    public void setClusters(List<Cluster> clusters) {
        if (clusters == null) {
            throw new IllegalArgumentException("La llista de clusters no pot ser null");
        }
        if (clusters.size() != k) {
            throw new IllegalArgumentException(
                    "La llista ha de contenir exactament " + k + " clusters"
            );
        }
        this.clusters = new ArrayList<>(clusters);
    }

    public int getK() {
        return k;
    }

    public Enquesta getEnquesta() { return enquesta; }

    /**
     * Retorna el vector numèric normalitzat d'un individu.
     * 
     * @param index Índex de l'individu
     * @return Vector numèric amb les coordenades normalitzades
     */
    public double[] getVectorIndividu(int index) {
        int numIndividus = enquesta.getNumRespostes();
        if (index < 0 || index >= numIndividus) {
            throw new IndexOutOfBoundsException(
                "Índex invàlid: " + index + ". Rang vàlid: [0, " + (numIndividus - 1) + "]"
            );
        }
        
        List<RespostaAEnquesta> respostes = enquesta.getRespostes();
        RespostaAEnquesta resposta = respostes.get(index);
        
        return convertirRespostaAEnquestaAVector(resposta, enquesta);
    }
    
    /**
     * Converteix una resposta completa d'enquesta a un vector numèric.
     * Cada component del vector correspon a una pregunta de l'enquesta.
     * 
     * @param respostaEnquesta Resposta completa a l'enquesta
     * @param enquesta Enquesta de referència amb les preguntes
     * @return Vector numèric amb les coordenades normalitzades
     */
    private double[] convertirRespostaAEnquestaAVector(RespostaAEnquesta respostaEnquesta, Enquesta enquesta) {
        if (respostaEnquesta == null || enquesta == null) {
            throw new IllegalArgumentException("La resposta i l'enquesta no poden ser null");
        }
        
        List<RespostaAPregunta> respostesPreguntes = respostaEnquesta.getRespostes();
        List<Pregunta> preguntes = enquesta.getPreguntes();
        
        if (respostesPreguntes.size() != preguntes.size()) {
            throw new IllegalArgumentException(
                "El nombre de respostes (" + respostesPreguntes.size() + 
                ") no coincideix amb el nombre de preguntes (" + preguntes.size() + ")"
            );
        }
        
        int dimensio = preguntes.size();
        double[] vector = new double[dimensio];
        
        for (int i = 0; i < dimensio; i++) {
            RespostaAPregunta resp = respostesPreguntes.get(i);
            Pregunta preg = preguntes.get(i);
            vector[i] = convertirRespostaANumero(resp, preg);
        }
        
        return vector;
    }
    
    /**
     * Converteix una resposta a un valor numèric normalitzat (entre 0 i 1).
     * Utilitza les classes de distància local per reutilitzar la lògica existent.
     * 
     * @param resposta Resposta a convertir
     * @param pregunta Pregunta associada (per tenir context, especialment per RespostaUnicaNoOrdenada)
     * @return Valor numèric entre 0 i 1
     */
    private double convertirRespostaANumero(RespostaAPregunta resposta, Pregunta pregunta) {
        if (resposta == null) {
            return 0.0;
        }
        
        // Utilitzar les classes de distància local per reutilitzar la lògica
        IDistanciaLocal calculador = funcioDistancia.obtenirCalculadorDistanciaLocal(resposta);
        
        if (calculador != null) {
            double valor = calculador.convertirANumero(resposta);
            
            // Cas especial: RespostaUnicaNoOrdenada necessita normalització amb el nombre d'opcions de la pregunta
            if (resposta instanceof RespostaUnicaNoOrdenada && pregunta instanceof PreguntaUnicaNoOrdenada) {
                PreguntaUnicaNoOrdenada pNoOrd = (PreguntaUnicaNoOrdenada) pregunta;
                int numOpcions = pNoOrd.getOpcions().size();
                if (numOpcions <= 1) return 0.0;
                // Normalitzar l'índex retornat pel calculador
                return valor / (numOpcions - 1);
            }
            
            return valor;
        }
        
        return 0.0; // Valor per defecte per a tipus desconeguts
    }
    
    public int getNumIndividus() {
        return enquesta.getNumRespostes();
    }

    public DistanciaHeterogenia getFuncioDistancia() {
        return funcioDistancia;
    }

    public TipusDistancia getTipusDistancia() {
        return funcioDistancia.getTipus();
    }

    public Double getCoeficientSilhouette() {
        return coeficientSilhouette;
    }

    public void setCoeficientSilhouette(double coeficient) {
        if (coeficient < -1.0 || coeficient > 1.0) {
            throw new IllegalArgumentException(
                    "El coeficient de silhouette ha d'estar entre -1 i 1. Valor: " + coeficient
            );
        }
        this.coeficientSilhouette = coeficient;
    }

    public Cluster getClusterDeIndividu(int indexIndividu) {
        for (Cluster cluster : clusters) {
            if (cluster.conteIndividu(indexIndividu)) {
                return cluster;
            }
        }
        return null;
    }
    
}