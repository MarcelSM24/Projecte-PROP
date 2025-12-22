package gestio.enquestes.domini.models.clustering;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa un clúster (agrupació) de respostes similars.
 * 
 * Un clúster està definit per:
 * - Un identificador únic dins del clustering.
 * - Un representant (Centroide o Medoid) que defineix el "centre" del clúster.
 * - Un conjunt d'índexs que fan referència als individus (respostes) assignats
 * a aquest grup.
 * 
 * @author Marcel Sanz Magnusson
 */
public class Cluster {

    /** Identificador únic del clúster. */
    private int id;

    /** Representant actual del clúster (polimòrfic). */
    private IClusterRepresentant representant;

    /** Llista d'índexs dels individus assignats a aquest clúster. */
    private List<Integer> indexsIndividus;

    /**
     * Constructor que inicialitza un clúster.
     * 
     * @param id           Identificador únic del clúster.
     * @param representant Representant inicial (no pot ser null).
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
     * Afegeix un individu al clúster.
     * 
     * @param indexIndividu Índex de l'individu a la llista de respostes.
     * @throws IllegalArgumentException si l'índex és negatiu.
     */
    public void afegirIndividu(int indexIndividu) {
        if (indexIndividu < 0) {
            throw new IllegalArgumentException("L'índex de l'individu no pot ser negatiu");
        }
        indexsIndividus.add(indexIndividu);
    }

    /**
     * Elimina un individu del clúster.
     * 
     * @param indexIndividu Índex de l'individu a esborrar.
     * @return True si l'individu era al clúster i s'ha eliminat.
     */
    public boolean esborrarIndividu(int indexIndividu) {
        return indexsIndividus.remove(Integer.valueOf(indexIndividu));
    }

    /**
     * Elimina tots els individus del clúster, deixant-lo buit.
     */
    public void buidar() {
        indexsIndividus.clear();
    }

    /**
     * Verifica si el clúster no conté cap individu.
     * 
     * @return True si està buit, False altrament.
     */
    public boolean esBuit() {
        return indexsIndividus.isEmpty();
    }

    /**
     * Verifica si un individu concret pertany a aquest clúster.
     * 
     * @param indexIndividu Índex de l'individu a comprovar.
     * @return True si pertany al clúster.
     */
    public boolean conteIndividu(int indexIndividu) {
        return indexsIndividus.contains(indexIndividu);
    }

    // Getters i setters

    /**
     * Obté l'identificador únic del clúster.
     * 
     * @return Identificador del clúster.
     */
    public int getId() {
        return id;
    }

    /**
     * Obté l'objecte representant del clúster.
     * 
     * @return El representant (Centroide o Medoid).
     */
    public IClusterRepresentant getRepresentant() {
        return representant;
    }

    /**
     * Obté l'índex de l'individu representant, si existeix.
     * 
     * @return L'índex si és un Medoid, o null si és un Centroide.
     */
    public Integer getRepresentantIndex() {
        return representant.getIndexIndividu();
    }

    /**
     * Obté la llista inmutable d'índexs dels individus que formen el clúster.
     * 
     * @return Llista d'índexs.
     */
    public List<Integer> getIndexsIndividus() {
        return Collections.unmodifiableList(indexsIndividus);
    }

    /**
     * Obté la mida del clúster (nombre d'individus).
     * 
     * @return Nombre d'individus al clúster.
     */
    public int getMida() {
        return indexsIndividus.size();
    }

    /**
     * Actualitza el representant del clúster.
     * Es crida quan es recalcula el centre del clúster durant l'algoritme.
     * 
     * @param nouRepresentant Nou objecte representant.
     */
    public void setRepresentant(IClusterRepresentant nouRepresentant) {
        if (nouRepresentant == null) {
            throw new IllegalArgumentException("El representant no pot ser null");
        }
        this.representant = nouRepresentant;
    }
}
