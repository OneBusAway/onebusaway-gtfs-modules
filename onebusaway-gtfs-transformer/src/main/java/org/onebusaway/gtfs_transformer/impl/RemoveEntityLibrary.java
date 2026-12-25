/**
 * Copyright (C) 2011 Brian Ferris <bdferris@onebusaway.org> Copyright (C) 2012 Google, Inc.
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
package org.onebusaway.gtfs_transformer.impl;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;
import org.onebusaway.gtfs.model.Agency;
import org.onebusaway.gtfs.model.AgencyAndId;
import org.onebusaway.gtfs.model.FareAttribute;
import org.onebusaway.gtfs.model.FareRule;
import org.onebusaway.gtfs.model.FeedInfo;
import org.onebusaway.gtfs.model.Frequency;
import org.onebusaway.gtfs.model.Route;
import org.onebusaway.gtfs.model.ServiceCalendar;
import org.onebusaway.gtfs.model.ServiceCalendarDate;
import org.onebusaway.gtfs.model.Stop;
import org.onebusaway.gtfs.model.StopTime;
import org.onebusaway.gtfs.model.Transfer;
import org.onebusaway.gtfs.model.Trip;
import org.onebusaway.gtfs.services.GtfsMutableRelationalDao;

public class RemoveEntityLibrary {

  public void removeAgency(GtfsMutableRelationalDao dao, Agency agency) {
    for (Route route : dao.getRoutesForAgency(agency)) removeRoute(dao, route);

    // A fare can belong to the agency even when its rules only specify zones.
    var fares =
        dao.getAllFareAttributes().stream()
            .filter(fare -> agency.getId().equals(fare.getAgencyId()))
            .collect(Collectors.toSet());
    if (!fares.isEmpty()) {
      dao.getAllFareRules().stream()
          .filter(rule -> fares.contains(rule.getFare()))
          .toList()
          .forEach(dao::removeEntity);
      fares.forEach(dao::removeEntity);
    }
    dao.removeEntity(agency);
  }

  public void removeRoute(GtfsMutableRelationalDao dao, Route route) {
    for (Trip trip : dao.getTripsForRoute(route)) removeTrip(dao, trip);
    var affectedFares = new HashSet<FareAttribute>();
    for (FareRule rule : List.copyOf(dao.getFareRulesForRoute(route))) {
      affectedFares.add(rule.getFare());
      dao.removeEntity(rule);
    }
    // Keeping a fare after removing its last rule would make it unrestricted.
    for (FareAttribute fare : affectedFares) {
      if (dao.getFareRulesForFareAttribute(fare).isEmpty()) dao.removeEntity(fare);
    }
    dao.removeEntity(route);
  }

  public void removeTrip(GtfsMutableRelationalDao dao, Trip trip) {
    for (StopTime stopTime : dao.getStopTimesForTrip(trip)) removeStopTime(dao, stopTime);
    for (Frequency frequency : dao.getFrequenciesForTrip(trip)) removeFrequency(dao, frequency);
    dao.removeEntity(trip);
  }

  public void removeFrequency(GtfsMutableRelationalDao dao, Frequency frequency) {
    dao.removeEntity(frequency);
  }

  public void removeStop(GtfsMutableRelationalDao dao, Stop stop) {
    for (StopTime stopTime : dao.getStopTimesForStop(stop)) removeStopTime(dao, stopTime);
    dao.removeEntity(stop);
  }

  public void removeStopTime(GtfsMutableRelationalDao dao, StopTime stopTime) {
    dao.removeEntity(stopTime);
  }

  public void removeServiceCalendar(GtfsMutableRelationalDao dao, ServiceCalendar calendar) {
    dao.removeEntity(calendar);
  }

  public void removeServiceCalendarDate(
      GtfsMutableRelationalDao dao, ServiceCalendarDate calendarDate) {
    dao.removeEntity(calendarDate);
  }

  public void removeCalendar(GtfsMutableRelationalDao dao, AgencyAndId serviceId) {
    ServiceCalendar calendar = dao.getCalendarForServiceId(serviceId);
    if (calendar != null) {
      removeServiceCalendar(dao, calendar);
    }
    for (ServiceCalendarDate calendarDate : dao.getCalendarDatesForServiceId(serviceId)) {
      removeServiceCalendarDate(dao, calendarDate);
    }
    for (Trip trip : dao.getTripsForServiceId(serviceId)) {
      removeTrip(dao, trip);
    }
  }

  public void removeTransfer(GtfsMutableRelationalDao dao, Transfer transfer) {
    dao.removeEntity(transfer);
  }

  public void removeFeedInfo(GtfsMutableRelationalDao dao, FeedInfo feedInfo) {
    dao.removeEntity(feedInfo);
  }
}
