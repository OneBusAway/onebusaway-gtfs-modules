package org.onebusaway.gtfs.serialization;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.onebusaway.gtfs.model.AgencyAndId;
import org.onebusaway.gtfs.model.FareAttribute;

class FareAttributeWriterTest {

  @TempDir Path dir;

  @Test
  void omitsYouthAndSeniorPriceWhenNeverSet() throws IOException {
    FareAttribute fare = createFare();

    List<String> lines = writeFare(fare);
    String[] columns = lines.get(0).split(",", -1);

    assertFalse(
        List.of(columns).contains("youth_price"), "An unset youth price should not be written");

    assertFalse(
        List.of(columns).contains("senior_price"), "An unset senior price should not be written");
  }

  @Test
  void keepsAPriceOfZero() throws IOException {
    FareAttribute fare = createFare();
    fare.setYouthPrice(0.0f);

    List<String> lines = writeFare(fare);

    String[] columns = lines.get(0).split(",", -1);
    String[] values = lines.get(1).split(",", -1);

    int youthPriceIndex = List.of(columns).indexOf("youth_price");

    assertTrue(youthPriceIndex >= 0, "The youth price column must be present");
    assertEquals("0.0", values[youthPriceIndex]);
  }

  private FareAttribute createFare() {
    FareAttribute fare = new FareAttribute();
    fare.setId(new AgencyAndId("1", "f1"));
    fare.setPrice(2.50f);
    fare.setCurrencyType("USD");
    return fare;
  }

  private List<String> writeFare(FareAttribute fare) throws IOException {
    GtfsWriter writer = new GtfsWriter();
    writer.setOutputLocation(dir.toFile());

    writer.excludeOptionalAndMissingFields(FareAttribute.class, List.<Object>of(fare));

    writer.handleEntity(fare);
    writer.close();

    List<String> lines = Files.readAllLines(dir.resolve("fare_attributes.txt"));

    assertEquals(2, lines.size(), "Expected one header and one fare");
    return lines;
  }
}
