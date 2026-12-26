package org.onebusaway.gtfs_merge.strategies.scoring;

import java.util.Objects;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.onebusaway.gtfs.model.FareAttribute;
import org.onebusaway.gtfs_merge.GtfsMergeContext;

/**
 * Two fares of the same agency are duplicates if they have the same id, even if the price has
 * changed between the feeds, or if a passenger pays the same under the same conditions.
 */
public class FareAttributeDuplicateScoringStrategy
    implements DuplicateScoringStrategy<FareAttribute> {

  @Override
  public double score(GtfsMergeContext context, FareAttribute source, FareAttribute target) {
    if (source.getId().equals(target.getId())) {
      return 1.0;
    }
    return source.getId().getAgencyId().equals(target.getId().getAgencyId())
            && hasSameTerms(source, target)
        ? 1.0
        : 0.0;
  }

  private boolean hasSameTerms(FareAttribute a, FareAttribute b) {
    return a.getPrice() == b.getPrice()
        && a.getYouthPrice() == b.getYouthPrice()
        && a.getSeniorPrice() == b.getSeniorPrice()
        && a.getPaymentMethod() == b.getPaymentMethod()
        && a.getTransfers() == b.getTransfers()
        && a.getTransferDuration() == b.getTransferDuration()
        && a.getJourneyDuration() == b.getJourneyDuration()
        && Objects.equals(a.getCurrencyType(), b.getCurrencyType())
        && Objects.equals(a.getFarePeriodId(), b.getFarePeriodId())
        && Objects.equals(a.getAgencyId(), b.getAgencyId());
  }

  @Override
  public String toString() {
    return new ToStringBuilder(this).toString();
  }
}
