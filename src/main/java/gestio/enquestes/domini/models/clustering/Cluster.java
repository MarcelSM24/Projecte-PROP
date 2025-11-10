package gestio.enquestes.domini.models.clustering;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa un cluster (agrupació) de vectors de respostes.
 * 
 * Un cluster conté:
 * - Un conjunt d'índexs que identifiquen els individus (respostes) que pertanyen al cluster
 * - Un centroide que representa el punt central del cluster
 */
public class Cluster {
    
    private int id;
    private Centroide centroide;
    private List<Integer> indexsIndividus;
    // Índex de l'individu representant (medoide) del cluster per a algoritmes basats en distància
    private Integer representantIndex;
    
    /**
     * Constructor que crea un cluster buit amb un centroide inicial.
     * 
     * @param id Identificador únic del cluster
     * @param centroide Centroide inicial del cluster
     * @throws IllegalArgumentException si el centroide és null o l'id és negatiu
     */
    public Cluster(int id, Centroide centroide) {
        if (id < 0) {
            throw new IllegalArgumentException("L'ID del cluster no pot ser negatiu");
        }
        if (centroide == null) {
            throw new IllegalArgumentException("El centroide no pot ser null");
        }
        this.id = id;
        this.centroide = centroide;
        this.indexsIndividus = new ArrayList<>();
        this.representantIndex = null;
    }
    
    /**
     * Retorna l'ID del cluster.
     * 
     * @return Identificador del cluster
     */
    public int getId() {
        return id;
    }
    
    /**
     * Retorna el centroide del cluster.
     * 
     * @return Centroide del cluster
     */
    public Centroide getCentroide() {
        return centroide;
    }
    
    /**
     * Actualitza el centroide del cluster.
     * 
     * @param nouCentroide Nou centroide
     * @throws IllegalArgumentException si el centroide és null
     */
    public void setCentroide(Centroide nouCentroide) {
        if (nouCentroide == null) {
            throw new IllegalArgumentException("El centroide no pot ser null");
        }
        this.centroide = nouCentroide;
    }
    
    /**
     * Defineix l'índex de l'individu representant (medoide) del cluster.
     */
    public void setRepresentantIndex(Integer index) {
        this.representantIndex = index;
    }
    
    /**
     * Retorna l'índex del representant (medoide) o null si no està definit.
     */
    public Integer getRepresentantIndex() {
        return representantIndex;
    }
    
    /**
     * Retorna la llista d'índexs dels individus que pertanyen al cluster.
     * 
     * @return Llista immutable d'índexs
     */
    public List<Integer> getIndexsIndividus() {
        return Collections.unmodifiableList(indexsIndividus);
    }
    
    /**
     * Afegeix un individu al cluster.
     * 
     * @param indexIndividu Índex de l'individu a afegir
     * @throws IllegalArgumentException si l'índex és negatiu
     */
    public void afegirIndividu(int indexIndividu) {
        if (indexIndividu < 0) {
            throw new IllegalArgumentException("L'índex de l'individu no pot ser negatiu");
        }
        indexsIndividus.add(indexIndividu);
    }
    
    /**
     * Esborra un individu del cluster.
     * 
     * @param indexIndividu Índex de l'individu a esborrar
     * @return true si s'ha esborrat, false si no existia
     */
    public boolean esborrarIndividu(int indexIndividu) {
        return indexsIndividus.remove(Integer.valueOf(indexIndividu));
    }
    
    /**
     * Esborra tots els individus del cluster.
     */
    public void buidar() {
        indexsIndividus.clear();
    }
    
    /**
     * Retorna el nombre d'individus en el cluster.
     * 
     * @return Mida del cluster
     */
    public int getMida() {
        return indexsIndividus.size();
    }
    
    /**
     * Comprova si el cluster està buit.
     * 
     * @return true si el cluster no conté cap individu
     */
    public boolean esBuit() {
        return indexsIndividus.isEmpty();
    }
    
    /**
     * Comprova si un individu pertany al cluster.
     * 
     * @param indexIndividu Índex de l'individu
     * @return true si l'individu pertany al cluster
     */
    public boolean conteIndividu(int indexIndividu) {
        return indexsIndividus.contains(indexIndividu);
    }
    
    @Override
    public String toString() {
        return "Cluster{id=" + id + 
               ", mida=" + getMida() + 
               ", centroide=" + centroide + "}";
    }
}
