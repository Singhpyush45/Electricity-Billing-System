package electricity.billing.system.billing;

import electricity.billing.system.model.TaxRate;
import electricity.billing.system.util.MoneyUtil;
import java.math.BigDecimal;

public class NormalBill extends Bill {

    public NormalBill(String meterNo, String month, int units, TaxRate tax) {
        super(meterNo, month, units, tax);
    }

    @Override
    protected BigDecimal calculateEnergyCharge() {
        return MoneyUtil.scale(tax.getCostPerUnit().multiply(BigDecimal.valueOf(units)));
    }

    @Override
    public String getBillType() {
        return "Normal";
    }
}