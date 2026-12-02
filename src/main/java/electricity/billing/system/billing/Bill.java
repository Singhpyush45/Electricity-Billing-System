// Billing & BigDecimal Tariff Engine - Implemented by Pawanee Srivastava (25SCSE1010457)
package electricity.billing.system.billing;

import electricity.billing.system.model.BillRecord;
import electricity.billing.system.model.TaxRate;
import electricity.billing.system.util.MoneyUtil;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

public abstract class Bill implements Billable {

    protected final String meterNo;
    protected final String month;
    protected final int units;
    protected final TaxRate tax;

    protected Bill(String meterNo, String month, int units, TaxRate tax) {
        if (units < 0) throw new IllegalArgumentException("Units cannot be negative.");
        if (tax == null) throw new IllegalArgumentException("TaxRate must not be null.");
        this.meterNo = meterNo;
        this.month = month;
        this.units = units;
        this.tax = tax;
    }

    protected abstract BigDecimal calculateEnergyCharge();

    @Override
    public Map<String, BigDecimal> getBreakdown() {
        Map<String, BigDecimal> charges = new LinkedHashMap<>();
        charges.put("Energy Charge", MoneyUtil.scale(calculateEnergyCharge()));
        charges.put("Meter Rent", tax.getMeterRent());
        charges.put("Service Charge", tax.getServiceCharge());
        charges.put("Service Tax", tax.getServiceTax());
        charges.put("Swacch Bharat Cess", tax.getSwacchBharatCess());
        charges.put("Fixed Tax", tax.getFixedTax());
        return charges;
    }

    @Override
    public final BigDecimal calculateTotal() {
        BigDecimal total = MoneyUtil.ZERO;
        for (BigDecimal amount : getBreakdown().values()) {
            total = total.add(amount);
        }
        return MoneyUtil.scale(total);
    }

    public BillRecord toRecord() {
        return new BillRecord(meterNo, month, units, calculateTotal(), BillRecord.NOT_PAID);
    }

    public String getMeterNo() { return meterNo; }
    public String getMonth()   { return month; }
    public int getUnits()      { return units; }
}
