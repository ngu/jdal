package no.ngu.jdal.mapping;

import no.ngu.jdal.core.Capability;
import no.ngu.jdal.core.Layer;
import no.ngu.jdal.feature.Feature;
import no.ngu.jdal.feature.FeatureType;
import no.ngu.jdal.geom.Envelope;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Stands in for a layer whose source could not be opened: it has the type the layer had, and cannot
 * be read.
 *
 * @param type as last seen
 * @param retry run when the layer is read, to see whether the source is back
 */
record UnavailableLayer(String name, FeatureType type, Optional<String> idField, Runnable retry)
    implements Layer {

  @Override
  public Set<Capability> capabilities() {
    return Set.of();
  }

  @Override
  public Stream<Feature> features() {
    retry.run();
    throw new SourceUnavailableException(name);
  }

  @Override
  public Optional<Envelope> extent() {
    return Optional.empty();
  }
}
