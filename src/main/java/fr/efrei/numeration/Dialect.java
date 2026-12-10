package fr.efrei.numeration;

/**
 * Options de formulation des nombres selon les régions francophones.
 *
 * @param septante {@code true} : "septante", {@code false} : "soixante-dix"
 * @param huitante {@code true} : "huitante", {@code false} : "quatre-vingt(s)"
 * @param nonante  {@code true} : "nonante", {@code false} : "quatre-vingt-dix"
 */
public record Dialect(boolean septante, boolean huitante, boolean nonante) {

    /** Suisse romande : septante, huitante, nonante. */
    public static final Dialect SWISS = new Dialect(true, true, true);

    /** Belgique : septante, quatre-vingt(s), nonante. */
    public static final Dialect BELGIAN = new Dialect(true, false, true);

    /** France : soixante-dix, quatre-vingt(s), quatre-vingt-dix. */
    public static final Dialect FRANCE = new Dialect(false, false, false);
}
