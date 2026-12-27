/**
 * Copyright (C) 2011 Brian Ferris <bdferris@onebusaway.org>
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
package org.onebusaway.gtfs.model;

import java.io.Serial;
import org.onebusaway.csv_entities.schema.annotations.CsvField;
import org.onebusaway.csv_entities.schema.annotations.CsvFields;
import org.onebusaway.gtfs.serialization.mappings.DefaultAgencyIdFieldMappingFactory;

@CsvFields(filename = "fare_attributes.txt", required = false)
public final class FareAttribute extends IdentityBean<AgencyAndId> {

  @Serial private static final long serialVersionUID = 2L;

  private static final int MISSING_VALUE = -999;

  @CsvField(name = "fare_id", mapping = DefaultAgencyIdFieldMappingFactory.class)
  private AgencyAndId id;

  @CsvField(optional = true)
  private String farePeriodId;

  private float price;

  private String currencyType;

  private int paymentMethod;

  @CsvField(optional = true, alwaysIncludeInOutput = true)
  private int transfers = MISSING_VALUE;

  @CsvField(optional = true, name = "agency_id")
  private String agencyId;

  @CsvField(optional = true)
  private int transferDuration = MISSING_VALUE;

  /** The following are extensions to the GTFS spec to support Seattle fare types. */
  @CsvField(optional = true)
  private float youthPrice = MISSING_VALUE;

  @CsvField(optional = true)
  private float seniorPrice = MISSING_VALUE;

  /** This is a proposed extension to the GTFS spec */
  @CsvField(optional = true)
  private int journeyDuration = MISSING_VALUE;

  public FareAttribute() {}

  public FareAttribute(FareAttribute fa) {
    this.id = fa.id;
    this.farePeriodId = fa.farePeriodId;
    this.price = fa.price;
    this.currencyType = fa.currencyType;
    this.paymentMethod = fa.paymentMethod;
    this.transfers = fa.transfers;
    this.transferDuration = fa.transferDuration;
    this.journeyDuration = fa.journeyDuration;
  }

  @Override
  public AgencyAndId getId() {
    return id;
  }

  @Override
  public void setId(AgencyAndId id) {
    this.id = id;
  }

  public String getFarePeriodId() {
    return farePeriodId;
  }

  public void setFarePeriodId(String farePeriodId) {
    this.farePeriodId = farePeriodId;
  }

  public float getPrice() {
    return price;
  }

  public void setPrice(float price) {
    this.price = price;
  }

  public String getCurrencyType() {
    return currencyType;
  }

  public void setCurrencyType(String currencyType) {
    this.currencyType = currencyType;
  }

  public int getPaymentMethod() {
    return paymentMethod;
  }

  public void setPaymentMethod(int paymentMethod) {
    this.paymentMethod = paymentMethod;
  }

  public boolean isTransfersSet() {
    return transfers != MISSING_VALUE;
  }

  public int getTransfers() {
    return transfers;
  }

  public void setTransfers(int transfers) {
    this.transfers = transfers;
  }

  public void clearTransfers() {
    this.transfers = MISSING_VALUE;
  }

  public boolean isTransferDurationSet() {
    return transferDuration != MISSING_VALUE;
  }

  public int getTransferDuration() {
    return transferDuration;
  }

  public void setTransferDuration(int transferDuration) {
    this.transferDuration = transferDuration;
  }

  public void clearTransferDuration() {
    this.transferDuration = MISSING_VALUE;
  }

  public boolean isJourneyDurationSet() {
    return journeyDuration != MISSING_VALUE;
  }

  public int getJourneyDuration() {
    return journeyDuration;
  }

  public void setJourneyDuration(int journeyDuration) {
    this.journeyDuration = journeyDuration;
  }

  public void clearJourneyDuration() {
    this.journeyDuration = MISSING_VALUE;
  }

  public String toString() {
    return "<FareAttribute " + getId() + ">";
  }

  public boolean isYouthPriceSet() {
    return youthPrice != MISSING_VALUE;
  }

  public float getYouthPrice() {
    return youthPrice;
  }

  public void setYouthPrice(float youthPrice) {
    this.youthPrice = youthPrice;
  }

  public void clearYouthPrice() {
    this.youthPrice = MISSING_VALUE;
  }

  public boolean isSeniorPriceSet() {
    return seniorPrice != MISSING_VALUE;
  }

  public float getSeniorPrice() {
    return seniorPrice;
  }

  public void setSeniorPrice(float seniorPrice) {
    this.seniorPrice = seniorPrice;
  }

  public void clearSeniorPrice() {
    this.seniorPrice = MISSING_VALUE;
  }

  public String getAgencyId() {
    return agencyId;
  }

  public void setAgencyId(String agencyId) {
    this.agencyId = agencyId;
  }
}
