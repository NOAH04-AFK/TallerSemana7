package zodiaco;

import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio de caballeros.
 * Estructura de datos elegida: ArrayList
 * - Estructura lineal y básica.
 * - Se recorre la lista manualmente para buscar, modificar o eliminar por ID.
 */
public class CaballeroRepository {

    // Usamos una simple lista (ArrayList) en lugar de un Map
    private final List<Caballero> caballeros = new ArrayList<>();

    // ── CRUD ──────────────────────────────────────────────────────────────────

    /**
     * Registra un nuevo caballero.
     * @return false si el ID ya existe.
     */
    public boolean registrar(Caballero c) {
        if (existeId(c.getId())) {
            return false; // El ID ya existe, no se puede registrar
        }
        caballeros.add(c);
        return true;
    }

    /**
     * Modifica los datos de un caballero por ID.
     * @return false si el ID no existe.
     */
    public boolean modificar(String id, String nombre, String rango, String constelacion,
                             int nivelPoder, String mision, int nivelDificultad, double recompensa) {
        Caballero c = buscarPorId(id);
        if (c == null) {
            return false; // No se encontró el caballero
        }
        // Si lo encuentra, actualiza sus datos
        c.setNombre(nombre);
        c.setRango(rango);
        c.setConstelacion(constelacion);
        c.setNivelPoder(nivelPoder);
        c.setMision(mision);
        c.setNivelDificultad(nivelDificultad);
        c.setRecompensa(recompensa);
        return true;
    }
    /** Elimina un caballero por ID. */
    public boolean eliminar(String id) {
        Caballero c = buscarPorId(id);
        if (c != null) {
            caballeros.remove(c);
            return true;
        }
        return false;
    }

    /** Retorna todos los caballeros como lista nueva para no alterar la original. */
    public List<Caballero> listar() {
        return new ArrayList<>(caballeros);
    }

    /** Busca un caballero recorriendo la lista uno por uno. */
    public Caballero buscarPorId(String id) {
        for (Caballero c : caballeros) {
            if (c.getId().equals(id)) {
                return c; // Lo encontró
            }
        }
        return null; // Terminó de buscar y no lo encontró
    }

    /** Verifica si el ID ya existe en la lista. */
    public boolean existeId(String id) {
        return buscarPorId(id) != null;
    }

    /** Retorna la cantidad de caballeros registrados. */
    public int size() {
        return caballeros.size();
    }
}