package gestio.enquestes.domini.models.clustering;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa un cluster (agrupació) de vectors de respostes.
 * 
 * Un cluster conté:
 * - Un conjunt d'índexs que identifiquen els individus (respostes) que pertanyen al cluster
 * - Un representant (IClusterRepresentant) que pot ser un Centroide o un Medoid
 * 
 * @author Marcel Sanz Magnusson
 */
public class Cluster {
    
    private int id; /** Identificador únic del cluster */
    private IClusterRepresentant representant; /** Representant del cluster (Centroide o Medoid) */
    private List<Integer> indexsIndividus; /** Llista d'índexs dels individus que pertanyen al cluster */
    
    /**
     * Constructor que crea un cluster buit amb un representant inicial.
     * 
     * @param id Identificador únic del cluster
     * @param representant Representant inicial del cluster (Centroide o Medoid)
     */
    public Cluster(int id, IClusterRepresentant representant) {
        if (id < 0) {
            throw new IllegalArgumentException("L'ID del cluster no pot ser negatiu");
        }
        if (representant == null) {
            throw new IllegalArgumentException("El representant no pot ser null");
        }
        this.id = id;
        this.representant = representant;
        this.indexsIndividus = new ArrayList<>();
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

    // Getters i setters
    
    public int getId() {
        return id;
    }
    
    /**
     * Retorna el representant del cluster (Centroide o Medoid).
     * 
     * @return El representant del cluster
     */
    public IClusterRepresentant getRepresentant() {
        return representant;
    }

    /**
     * Retorna l'índex de l'individu si el representant és un Medoid.
     * 
     * @return Índex de l'individu o null si el representant és un Centroide
     */
    public Integer getRepresentantIndex() {
        return representant.getIndexIndividu();
    }

    public List<Integer> getIndexsIndividus() {
        return Collections.unmodifiableList(indexsIndividus);
    }

    public int getMida() {
        return indexsIndividus.size();
    }
    
    /**
     * Actualitza el representant del cluster.
     * 
     * @param nouRepresentant Nou representant (Centroide o Medoid)
     */
    public void setRepresentant(IClusterRepresentant nouRepresentant) {
        if (nouRepresentant == null) {
            throw new IllegalArgumentException("El representant no pot ser null");
        }
        this.representant = nouRepresentant;
    }
}
