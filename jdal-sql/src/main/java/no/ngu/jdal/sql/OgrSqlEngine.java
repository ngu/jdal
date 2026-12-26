package no.ngu.jdal.sql;

import no.ngu.jdal.core.Dataset;
import no.ngu.jdal.core.JdalException;
import no.ngu.jdal.core.Layer;
import no.ngu.jdal.core.SqlEngine;
import no.ngu.jdal.expr.Binder;
import no.ngu.jdal.expr.Bound;
import no.ngu.jdal.expr.Eval;
import no.ngu.jdal.expr.ExprParser;
import no.ngu.jdal.expr.FieldList;
import no.ngu.jdal.expr.Values;
import no.ngu.jdal.feature.Feature;
import no.ngu.jdal.feature.FeatureType;
import no.ngu.jdal.geom.Geometry;
import no.ngu.jdal.sql.Statements.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/** The OGR SQL dialect, registered with {@link java.util.ServiceLoader}. */
public final class OgrSqlEngine implements SqlEngine {

  @Override
  public Predicate<Feature> compileFilter(FeatureType type, String where) {
    Bound b =
        new Binder(FieldList.forFilter(type), false, false).bind(ExprParser.parseExpression(where));
    return f -> Eval.isTrue(Eval.eval(b, c -> Values.fetch(f, type, c)));
  }

  @Override
  public Layer execute(Dataset dataset, String sql, Geometry spatialFilter) {
    String s = sql.strip();
    if (s.regionMatches(true, 0, "DELLAYER:", 0, 9)) {
      dataset.deleteLayer(s.substring(9).strip());
      return null;
    }
    if (Ddl.isDdl(s)) {
      Ddl.execute(dataset, s);
      return null;
    }
    Select sel = Parser.parseSelect(s);
    List<Layer> layers = new ArrayList<>();
    try {
      for (Select cur = sel; cur != null; cur = cur.union()) {
        layers.add(new SelectLayer(Plan.build(dataset, cur), spatialFilter));
      }
    } catch (RuntimeException e) {
      layers.forEach(Layer::close);
      throw e;
    }
    return layers.size() == 1 ? layers.getFirst() : new UnionAllLayer(layers);
  }

  static JdalException unsupported(String what) {
    return new JdalException(what);
  }
}
