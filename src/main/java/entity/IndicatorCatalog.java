package entity;

import java.util.List;
import java.util.Optional;

/**
 * The health and wellbeing indicators that the application lets users analyze.
 */
public final class IndicatorCatalog {

    public static final Indicator LIFE_EXPECTANCY =
            new Indicator("SP.DYN.LE00.IN", "Life expectancy at birth", "years");
    public static final Indicator GDP_PER_CAPITA =
            new Indicator("NY.GDP.PCAP.CD", "GDP per capita", "current US$");
    public static final Indicator HEALTH_EXPENDITURE_PER_CAPITA =
            new Indicator("SH.XPD.CHEX.PC.CD", "Health expenditure per capita", "current US$");
    public static final Indicator INFANT_MORTALITY =
            new Indicator("SP.DYN.IMRT.IN", "Infant mortality rate", "per 1,000 live births");
    public static final Indicator UNEMPLOYMENT =
            new Indicator("SL.UEM.TOTL.ZS", "Unemployment rate", "% of labour force");

    private static final List<Indicator> ALL = List.of(
            LIFE_EXPECTANCY,
            GDP_PER_CAPITA,
            HEALTH_EXPENDITURE_PER_CAPITA,
            INFANT_MORTALITY,
            UNEMPLOYMENT);

    private IndicatorCatalog() {
    }

    /**
     * Returns every indicator the application supports, in display order.
     *
     * @return an unmodifiable list of indicators
     */
    public static List<Indicator> all() {
        return ALL;
    }

    /**
     * Looks up a supported indicator by its World Bank code.
     *
     * @param code the indicator code
     * @return the indicator, or an empty Optional if the code is not supported
     */
    public static Optional<Indicator> findByCode(String code) {
        return ALL.stream().filter(indicator -> indicator.getCode().equals(code)).findFirst();
    }
}
