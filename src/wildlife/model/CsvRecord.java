
package wildlife.model;

/**
 * Interface (Realization) for domain entities that can be serialised to a CSV row.
 */
public interface CsvRecord {
    String toCsvRow();
}