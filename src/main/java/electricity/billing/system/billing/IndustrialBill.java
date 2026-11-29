package electricity.billing.system.billing;

import electricity.billing.system.model.TaxRate;
import electricity.billing.system.util.MoneyUtil;
import java.math.BigDecimal;

public class IndustrialBill extends Bill {

    public static final BigDecimal SURCHARGE_RATE = new BigDecimal("0.20");

    public IndustrialBill(String meterNo, String month, int units, TaxRate tax) {
        super(meterNo, month, units, tax);
    }

    @Override
    protected BigDecimal calculateEnergyCharge() {
        BigDecimal base = tax.getCostPerUnit().multiply(BigDecimal.valueOf(units));
        return MoneyUtil.scale(base.add(base.multiply(SURCHARGE_RATE)));
    }

    @Override
    public String getBillType() {
        return "Industrial";
    }
}