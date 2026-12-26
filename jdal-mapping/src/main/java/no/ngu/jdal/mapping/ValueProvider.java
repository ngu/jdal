package no.ngu.jdal.mapping;

import no.ngu.jdal.feature.FeatureType;
import no.ngu.jdal.feature.FieldDomain;
import java.util.function.Function;

/**
 * A way to provide the values of a field that the source does not have, chosen by its {@link
 * #key()} in a layer's {@code provide} (see {@link Mapping}). Providers are found with {@link
 * java.util.ServiceLoader}, so that others can be added.
 */
public interface ValueProvider {

  /** The name that a mapping uses for the provider, e.g. {@code template}. */
  String key();

  /**
   * Prepares the provider for a layer; the values come from {@link Provided#value}. Throws a {@link
   * no.ngu.jdal.core.JdalException} if the argument is wrong or names a field that the layer does not
   * have: a mapping that cannot work must fail when it is opened, not give empty values.
   *
   * @param argument the provider's argument, e.g. the template
   * @param source the type of the source layer, whose field names the argument uses
   */
  Provided create(String argument, FeatureType source);

  /**
   * As {@link #create(String, FeatureType)}, for a provider that needs the codelists of the layer's
   * fields.
   *
   * @param codelist the codelist of a source field by its name, or null if it has none: the one
   *     that the layer's mapping gives it, or else its own domain
   */
  default Provided create(String argument, FeatureType source, Function<String, FieldDomain> codelist) {
    return create(argument, source);
  }
}
