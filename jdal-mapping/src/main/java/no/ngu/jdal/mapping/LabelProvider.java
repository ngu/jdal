package no.ngu.jdal.mapping;

import no.ngu.jdal.feature.Feature;
import no.ngu.jdal.feature.FeatureType;
import no.ngu.jdal.feature.FieldDomain;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * The label of a code: a text field made from a field that has a codelist, as in {@code
 * {"vkatLabel": {"label": "vkat"}}}. The argument is the name of the source field; its codelist is
 * the one that the layer gives it ({@code codelists}) or else the field's own domain. A code that
 * the codelist has no label for (or no entry at all) gives the code itself, since codelists
 * describe the data and values outside them are kept; a missing value gives no label.
 *
 * <p>A filter or lookup on the label looks for the codes that have it.
 */
public final class LabelProvider implements ValueProvider {

  @Override
  public String key() {
    return "label";
  }

  @Override
  public Provided create(String argument, FeatureType source) {
    return create(argument, source, name -> domainOf(source, name));
  }

  /** The domain of a source field, or null. */
  static FieldDomain domainOf(FeatureType type, String field) {
    var index = type.fieldIndex(field);
    return index.isPresent() ? type.fields().get(index.getAsInt()).domain() : null;
  }

  @Override
  public Provided create(String argument, FeatureType source, Function<String, FieldDomain> codelist) {
    int index =
        source
            .fieldIndex(argument)
            .orElseThrow(
                () ->
                    Mapping.error(
                        "label '"
                            + argument
                            + "': no field '"
                            + argument
                            + "' in layer '"
                            + source.name()
                            + "'"));
    String field = source.fields().get(index).name();
    FieldDomain domain = codelist.apply(field);
    if (domain == null) {
      throw Mapping.error("label '" + argument + "': field '" + field + "' has no codelist");
    }
    Map<String, String> labels = domain.codes();
    return new Provided() {
      @Override
      public List<String> reads() {
        return List.of(field);
      }

      @Override
      public Optional<String> converts() {
        return Optional.of(field);
      }

      @Override
      public Optional<Set<String>> stored(String label) {
        // the codes that have the label, and the value itself: a code without one shows as itself
        var codes = new LinkedHashSet<String>();
        labels.forEach(
            (code, l) -> {
              if (label.equals(l)) codes.add(code);
            });
        codes.add(label);
        return Optional.of(codes);
      }

      @Override
      public Object value(Feature f) {
        Object value = f.get(index);
        if (value == null) return null;
        String code = String.valueOf(value);
        String label = labels.get(code);
        return label != null ? label : code;
      }
    };
  }
}
