package gestio.enquestes.domini.models.clustering;

import java.util.Arrays;

/**
 * Representa un medoid (individu real representatiu) d'un cluster.
 * 
 * A diferència d'un centroide, un medoid és sempre un individu real de les dades,
 * identificat per l'índex de la seva resposta a l'enquesta. El vector representatiu
 * és una còpia de les coordenades d'aquest individu.
 * 
 * @author Marcel Sanz Magnusson
 */
public class Medoid implements IClusterRepresentant {
    
    /** Índex de l'individu real que és el medoid */
    private int indexIndividu;
    
    /** Coordenades del medoid (còpia del vector de l'individu) */
    private double[] coordenades;
    
    /**
     * Constructor que crea un medoid amb l'índex de l'individu i les seves coordenades.
     * 
     * @param indexIndividu Índex de l'individu real que representa el medoid
     * @param coordenades Coordenades (vector) de l'individu
     */
    public Medoid(int indexIndividu, double[] coordenades) {
        if (indexIndividu < 0) {
            throw new IllegalArgumentException("L'índex de l'individu no pot ser negatiu");
        }
        if (coordenades == null || coordenades.length == 0) {
            throw new IllegalArgumentException("Les coordenades no poden ser null o buides");
        }
        this.indexIndividu = indexIndividu;
        this.coordenades = Arrays.copyOf(coordenades, coordenades.length);
    }
    
    /**
     * Retorna les coordenades del medoid.
     * 
     * @return Còpia de l'array de coordenades
     */
    public double[] getCoordenades() {
        return Arrays.copyOf(coordenades, coordenades.length);
    }
    
    /**
     * Retorna la dimensió del medoid (nombre de components).
     * 
     * @return Nombre de coordenades
     */
    public int getDimensio() {
        return coordenades.length;
    }
    
    /**
     * Actualitza el medoid amb un nou individu i les seves coordenades.
     * 
     * @param nouIndexIndividu Nou índex de l'individu
     * @param novesCoordenades Noves coordenades
     */
    public void actualitzar(int nouIndexIndividu, double[] novesCoordenades) {
        if (nouIndexIndividu < 0) {
            throw new IllegalArgumentException("L'índex de l'individu no pot ser negatiu");
        }
        if (novesCoordenades == null || novesCoordenades.length == 0) {
            throw new IllegalArgumentException("Les coordenades no poden ser null o buides");
        }
        if (novesCoordenades.length != coordenades.length) {
            throw new IllegalArgumentException(
                "La dimensió de les noves coordenades (" + novesCoordenades.length + 
                ") no coincideix amb la dimensió actual (" + coordenades.length + ")"
            );
        }
        this.indexIndividu = nouIndexIndividu;
        this.coordenades = Arrays.copyOf(novesCoordenades, novesCoordenades.length);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Medoid other = (Medoid) obj;
        return indexIndividu == other.indexIndividu && Arrays.equals(coordenades, other.coordenades);
    }
    
    @Override
    public Integer getIndexIndividu() {
        return indexIndividu;
    }
    
    @Override
    public void setCoordenades(double[] novesCoordenades) {
        if (novesCoordenades == null || novesCoordenades.length == 0) {
            throw new IllegalArgumentException("Les coordenades no poden ser null o buides");
        }
        if (novesCoordenades.length != coordenades.length) {
            throw new IllegalArgumentException(
                "La dimensió de les noves coordenades (" + novesCoordenades.length + 
                ") no coincideix amb la dimensió actual (" + coordenades.length + ")"
            );
        }
        this.coordenades = Arrays.copyOf(novesCoordenades, novesCoordenades.length);
    }
    
    @Override
    public int hashCode() {
        return 31 * indexIndividu + Arrays.hashCode(coordenades);
    }
    
}

