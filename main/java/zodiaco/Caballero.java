package zodiaco;

public class Caballero {

    private String id;
    private String nombre;
    private String rango;         // Bronce, Plata, Oro
    private String constelacion;
    private int nivelPoder;       // 1-10
    private String mision;
    private int nivelDificultad;  // 1-5
    private double recompensa;

    // ── Constructor ──────────────────────────────────────────────────────────
    public Caballero(String id, String nombre, String rango, String constelacion,
                     int nivelPoder, String mision, int nivelDificultad, double recompensa) {
        this.id             = id;
        this.nombre         = nombre;
        this.rango          = rango;
        this.constelacion   = constelacion;
        this.nivelPoder     = nivelPoder;
        this.mision         = mision;
        this.nivelDificultad = nivelDificultad;
        this.recompensa     = recompensa;
    }

    // ── Cálculos ─────────────────────────────────────────────────────────────

    /** 10 % de la recompensa */
    public double calcularAporteFondo() {
        return recompensa * 0.10;
    }

    /**
     * Impuesto progresivo del Reino de Atena:
     *   <= 100,000          →  0 %
     *   100,001 – 200,000   → 12 % del exceso a 100,000
     *   200,001 – 400,000   → 25 % del exceso a 200,000
     *   > 400,000           → 35 % del exceso a 400,000
     */
    public double calcularImpuesto() {
        if (recompensa <= 100_000) {
            return 0;
        } else if (recompensa <= 200_000) {
            return (recompensa - 100_000) * 0.12;
        } else if (recompensa <= 400_000) {
            return (recompensa - 200_000) * 0.25;
        } else {
            return (recompensa - 400_000) * 0.35;
        }
    }

    /** Recompensa – Aporte Fondo – Impuesto */
    public double calcularRecompensaNeta() {
        return recompensa - calcularAporteFondo() - calcularImpuesto();
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────
    public String getId()                     { return id; }
    public void   setId(String id)            { this.id = id; }

    public String getNombre()                 { return nombre; }
    public void   setNombre(String nombre)    { this.nombre = nombre; }

    public String getRango()                  { return rango; }
    public void   setRango(String rango)      { this.rango = rango; }

    public String getConstelacion()                     { return constelacion; }
    public void   setConstelacion(String constelacion)  { this.constelacion = constelacion; }

    public int  getNivelPoder()                { return nivelPoder; }
    public void setNivelPoder(int nivelPoder)  { this.nivelPoder = nivelPoder; }

    public String getMision()                 { return mision; }
    public void   setMision(String mision)    { this.mision = mision; }

    public int  getNivelDificultad()                    { return nivelDificultad; }
    public void setNivelDificultad(int nivelDificultad) { this.nivelDificultad = nivelDificultad; }

    public double getRecompensa()                   { return recompensa; }
    public void   setRecompensa(double recompensa)  { this.recompensa = recompensa; }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) - %s", id, nombre, rango, constelacion);
    }
}
