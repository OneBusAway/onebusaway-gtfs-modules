/**
 * Copyright (C) 2012 Google Inc.
 *
 * <p>Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file
 * except in compliance with the License. You may obtain a copy of the License at
 *
 * <p>http://www.apache.org/licenses/LICENSE-2.0
 *
 * <p>Unless required by applicable law or agreed to in writing, software distributed under the
 * License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either
 * express or implied. See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.onebusaway.gtfs_transformer.factory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.onebusaway.gtfs.impl.GtfsRelationalDaoImpl;
import org.onebusaway.gtfs.model.AgencyAndId;
import org.onebusaway.gtfs.model.Route;
import org.onebusaway.gtfs.model.Trip;
import org.onebusaway.gtfs.services.GtfsMutableRelationalDao;
import org.onebusaway.gtfs_transformer.GtfsTransformer;
import org.onebusaway.gtfs_transformer.TransformSpecificationException;
import org.onebusaway.gtfs_transformer.factory.EntitiesTransformStrategy.MatchAndTransform;
import org.onebusaway.gtfs_transformer.impl.RemoveEntityUpdateStrategy;
import org.onebusaway.gtfs_transformer.match.EntityMatch;
import org.onebusaway.gtfs_transformer.services.EntityTransformStrategy;
import org.onebusaway.gtfs_transformer.services.GtfsTransformStrategy;
import org.onebusaway.gtfs_transformer.services.TransformContext;
import org.onebusaway.gtfs_transformer.updates.CalendarSimplicationStrategy;

public class TransformFactoryTest {

  private GtfsTransformer _transformer = new GtfsTransformer();

  private TransformFactory _factory = new TransformFactory(_transformer);

  @Test
  public void test() throws IOException, TransformSpecificationException {
    _factory.addModificationsFromString(
        "{'op':'remove', 'match':{'class':'Route', 'shortName':'10'}}");
    GtfsTransformStrategy transform = _transformer.getLastTransform();
    assertEquals(EntitiesTransformStrategy.class, transform.getClass());
    EntitiesTransformStrategy strategy = (EntitiesTransformStrategy) transform;
    List<MatchAndTransform> transforms = strategy.getModifications();
    assertEquals(1, transforms.size());
    MatchAndTransform pair = transforms.getFirst();
    EntityMatch match = pair.getMatch();
    Route route = new Route();
    assertFalse(match.isApplicableToObject(route));
    route.setShortName("10");
    assertTrue(match.isApplicableToObject(route));
    EntityTransformStrategy entityTransform = pair.getTransform();
    assertEquals(RemoveEntityUpdateStrategy.class, entityTransform.getClass());
  }

  @Test
  public void testFileMatch() throws IOException, TransformSpecificationException {
    _factory.addModificationsFromString(
        "{'op':'remove', 'match':{'file':'routes.txt', 'shortName':'10'}}");
    GtfsTransformStrategy transform = _transformer.getLastTransform();
    assertEquals(EntitiesTransformStrategy.class, transform.getClass());
    EntitiesTransformStrategy strategy = (EntitiesTransformStrategy) transform;
    List<MatchAndTransform> transforms = strategy.getModifications();
    assertEquals(1, transforms.size());
  }

  @Test
  public void testRemoveTripWithEmptyShapeIdMatch()
      throws IOException, TransformSpecificationException {
    _factory.addModificationsFromString(
        "{'op':'remove', " + "'match':{'file':'trips.txt', 'shape_id':''}}");
    GtfsTransformStrategy transform = _transformer.getLastTransform();
    TransformContext context = new TransformContext();
    GtfsMutableRelationalDao dao = new GtfsRelationalDaoImpl();

    Trip tripWithoutShape = new Trip();
    tripWithoutShape.setId(new AgencyAndId("1", "T_NO_SHAPE"));
    tripWithoutShape.setShapeId(null);
    dao.saveEntity(tripWithoutShape);

    Trip tripWithShape = new Trip();
    tripWithShape.setId(new AgencyAndId("1", "T_WITH_SHAPE"));
    tripWithShape.setShapeId(new AgencyAndId("1", "S1"));
    dao.saveEntity(tripWithShape);

    transform.run(context, dao);

    assertFalse(dao.getAllTrips().contains(tripWithoutShape));
    assertTrue(dao.getAllTrips().contains(tripWithShape));
    assertEquals(1, dao.getAllTrips().size());
  }

  @Test
  public void testPathInUpdate() throws IOException, TransformSpecificationException {
    _factory.addModificationsFromString(
        "{'op':'update', "
            + "'match':{'file':'trips.txt'}, "
            + "'update':{'trip_headsign': 'path(route.longName)'}}");
    GtfsTransformStrategy transform = _transformer.getLastTransform();
    TransformContext context = new TransformContext();
    GtfsMutableRelationalDao dao = new GtfsRelationalDaoImpl();

    Route route = new Route();
    route.setLongName("long cat");
    Trip trip = new Trip();
    trip.setId(new AgencyAndId("1", "1"));
    trip.setRoute(route);
    dao.saveEntity(trip);

    transform.run(context, dao);

    assertEquals("long cat", trip.getTripHeadsign());
  }

  @Test
  public void testReplaceValueInUpdate() throws IOException, TransformSpecificationException {
    _factory.addModificationsFromString(
        "{'op':'update', "
            + "'match':{'file':'trips.txt'}, "
            + "'update':{'trip_headsign': 's/Downtown/Uptown/'}}");
    GtfsTransformStrategy transform = _transformer.getLastTransform();
    TransformContext context = new TransformContext();
    GtfsMutableRelationalDao dao = new GtfsRelationalDaoImpl();

    Trip trip = new Trip();
    trip.setId(new AgencyAndId("1", "1"));
    trip.setTripHeadsign("Downtown Express");
    dao.saveEntity(trip);

    transform.run(context, dao);

    assertEquals("Uptown Express", trip.getTripHeadsign());
  }

  @Test
  public void testReplaceIdInUpdate() throws IOException, TransformSpecificationException {
    _factory.addModificationsFromString(
        "{'op':'update', "
            + "'match':{'file':'trips.txt'}, "
            + "'update':{'trip_id': 's/^1_([0-9]*).*/$1/'}}");

    GtfsTransformStrategy transform = _transformer.getLastTransform();
    TransformContext context = new TransformContext();
    context.setDefaultAgencyId("1");
    GtfsMutableRelationalDao dao = new GtfsRelationalDaoImpl();

    Trip trip = new Trip();
    trip.setId(new AgencyAndId("1", "1234-this-text-to-remove"));
    dao.saveEntity(trip);

    transform.run(context, dao);

    assertEquals("1234", trip.getId().getId());
  }

  @Test
  public void testReplaceIdInUpdateComplex() throws IOException, TransformSpecificationException {
    _factory.addModificationsFromString(
        "{'op':'update', "
            + "'match':{'file':'trips.txt'}, "
            + "'update':{'trip_id': 's/^([^_]*)_([0-9]*).*/$2/'}}");

    GtfsTransformStrategy transform = _transformer.getLastTransform();
    TransformContext context = new TransformContext();
    context.setDefaultAgencyId("2");
    GtfsMutableRelationalDao dao = new GtfsRelationalDaoImpl();

    Trip trip = new Trip();
    trip.setId(new AgencyAndId("2", "1234-this-text-to-remove"));
    dao.saveEntity(trip);

    transform.run(context, dao);

    assertEquals("1234", trip.getId().getId());
  }

  @Test
  public void testUpdateRouteId() throws IOException, TransformSpecificationException {
    _factory.addModificationsFromString(
        "{'op':'update', "
            + "'match':{'file':'routes.txt'}, "
            + "'update':{'route_id':'s/r/route/'}}");

    GtfsTransformStrategy transform = _transformer.getLastTransform();
    TransformContext context = new TransformContext();
    context.setDefaultAgencyId("a0");
    GtfsMutableRelationalDao dao = new GtfsRelationalDaoImpl();

    Route route = new Route();
    route.setId(new AgencyAndId("a0", "r0"));
    dao.saveEntity(route);

    transform.run(context, dao);

    assertEquals("route0", route.getId().getId());
    assertEquals("a0", route.getId().getAgencyId());
  }

  @Test
  public void testReplaceValueInUpdateRegex() throws IOException, TransformSpecificationException {
    _factory.addModificationsFromString(
        "{'op':'update', "
            + "'match':{'file':'trips.txt', 'trip_short_name': 'm/X41/'}, "
            + "'update':{'trip_headsign': 'Uptown Express'}}");
    GtfsTransformStrategy transform = _transformer.getLastTransform();
    TransformContext context = new TransformContext();
    GtfsMutableRelationalDao dao = new GtfsRelationalDaoImpl();

    Trip trip = new Trip();
    trip.setId(new AgencyAndId("1", "1"));

    trip.setTripShortName("X41");
    trip.setTripHeadsign("Downtown Local");
    dao.saveEntity(trip);

    transform.run(context, dao);

    assertEquals("Uptown Express", trip.getTripHeadsign());
  }

  @Test
  public void testCalendarSimplification() throws IOException, TransformSpecificationException {
    _factory.addModificationsFromString("{'op':'calendar_simplification'}");
    GtfsTransformStrategy transform = _transformer.getLastTransform();
    assertEquals(CalendarSimplicationStrategy.class, transform.getClass());
    CalendarSimplicationStrategy simplification = (CalendarSimplicationStrategy) transform;
    assertFalse(simplification.isUndoGoogleTransitDataFeedMergeTool());

    _factory.addModificationsFromString(
        "{'op':'calendar_simplification', 'min_number_of_weeks_for_calendar_entry':10}");
    simplification = (CalendarSimplicationStrategy) _transformer.getLastTransform();
    assertEquals(10, simplification.getLibrary().getMinNumberOfWeeksForCalendarEntry());

    _factory.addModificationsFromString(
        "{'op':'calendar_simplification', 'day_of_the_week_inclusion_ratio':0.1}");
    simplification = (CalendarSimplicationStrategy) _transformer.getLastTransform();
    assertEquals(0.1, simplification.getLibrary().getDayOfTheWeekInclusionRatio(), 0.0);

    _factory.addModificationsFromString(
        "{'op':'calendar_simplification', 'undo_google_transit_data_feed_merge_tool':true}");
    simplification = (CalendarSimplicationStrategy) _transformer.getLastTransform();
    assertTrue(simplification.isUndoGoogleTransitDataFeedMergeTool());
  }
}
