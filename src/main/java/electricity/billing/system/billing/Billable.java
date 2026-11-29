package electricity.billing.system.billing;

import java.math.BigDecimal;
import java.util.Map;

public interface Billable {
    BigDecimal calculateTotal();
    Map<String, BigDecimal> getBreakdown();
    String getBillType();
}