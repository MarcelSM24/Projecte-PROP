package gestio.enquestes.domini.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Representa una resposta completa a una enquesta.
 * Una resposta està formada pel contestador, la llista de respostes a cada
 * pregunta
 * i la data en què es va enviar.
 *
 * <p>
 * La resposta sempre ha de contenir tants elements com preguntes té l’enquesta.
 * </p>
 *
 * @author Pol Ormad
 */
public class RespostaAEnquesta {

    /** Contestador que ha respost l’enquesta. */
    private Contestador contestador;

    /** Llista de respostes aportades, una per cada pregunta de l’enquesta. */
    private List<RespostaAPregunta> respostes;

    /** Data i hora en què s’ha enviat la resposta. */
    private LocalDateTime dataResposta;

    /** Identificador de persistència */
    private String id;

    /** Enquesta a la qual es respon. */
    private Enquesta enquesta;

    /**
     * Crea una resposta a una enquesta.
     *
     * @param contestador Contestador que envia la resposta.
     * @param enquesta    Enquesta a la qual es respon.
     * @param respostes   Llista de respostes, una per cada pregunta de l’enquesta.
     *
     * @throws IllegalArgumentException si el contestador és {@code null},
     *                                  si la llista de respostes és {@code null},
     *                                  o si el nombre de respostes no coincideix
     *                                  amb el nombre de preguntes de l’enquesta.
     */
    public RespostaAEnquesta(Contestador contestador, Enquesta enquesta, List<RespostaAPregunta> respostes) {
        if (contestador == null)
            throw new IllegalArgumentException("Contestador no pot ser null");
        if (respostes == null)
            throw new IllegalArgumentException("Llista de respostes no pot ser null");
        if (enquesta == null)
            throw new IllegalArgumentException("Enquesta no pot ser null");
        if (respostes.size() != enquesta.getPreguntes().size()) {
            throw new IllegalArgumentException(
                    "Nombre de respostes (" + respostes.size() +
                            ") no coincideix amb nombre de preguntes (" +
                            enquesta.getPreguntes().size() + ")");
        }

        this.contestador = contestador;
        this.enquesta = enquesta;
        this.respostes = new ArrayList<>(respostes);
        this.dataResposta = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Enquesta getEnquesta() {
        return enquesta;
    }

    /**
     * @return Nombre total de respostes (equivalent al nombre de preguntes
     *         contestades).
     */
    public int getNumValors() {
        return respostes.size();
    }

    /**
     * @return El contestador que ha enviat la resposta.
     */
    public Contestador getContestador() {
        return contestador;
    }

    /**
     * Retorna una llista immutable de les respostes.
     *
     * @return Llista de respostes a les preguntes.
     */
    public List<RespostaAPregunta> getRespostes() {
        return Collections.unmodifiableList(respostes);
    }

    /**
     * @return Data i hora en què es va registrar la resposta.
     */
    public LocalDateTime getDataResposta() {
        return dataResposta;
    }

    /**
     * Retorna una representació textual simplificada de la resposta,
     * útil per a depuració o registre.
     *
     * @return String descriptiu de la resposta a l’enquesta.
     */
    @Override
    public String toString() {
        return "RespostaAEnquesta{" +
                "contestador=" + getContestador() +
                ", respostes=" + respostes.size() +
                ", dataResposta=" + dataResposta +
                '}';
    }
}
