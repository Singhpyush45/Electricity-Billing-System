package electricity.billing.system.model;

import electricity.billing.system.util.MoneyUtil;
import java.math.BigDecimal;

public class TaxRate {

    private final BigDecimal costPerUnit;
    private final BigDecimal meterRent;
    private final BigDecimal serviceCharge;
    private final BigDecimal serviceTax;
    private final BigDecimal swacchBharatCess;
    private final BigDecimal fixedTax;

    public TaxRate(BigDecimal costPerUnit, BigDecimal meterRent, BigDecimal serviceCharge,
                   BigDecimal serviceTax, BigDecimal swacchBharatCess, BigDecimal fixedTax) {
        this.costPerUnit = MoneyUtil.scale(costPerUnit);
        this.meterRent = MoneyUtil.scale(meterRent);
        this.serviceCharge = MoneyUtil.scale(serviceCharge);
        this.serviceTax = MoneyUtil.scale(serviceTax);
        this.swacchBharatCess = MoneyUtil.scale(swacchBharatCess);
        this.fixedTax = MoneyUtil.scale(fixedTax);
    }

    public BigDecimal getCostPerUnit()      { return costPerUnit; }
    public BigDecimal getMeterRent()        { return meterRent; }
    public BigDecimal getServiceCharge()    { return serviceCharge; }
    public BigDecimal getServiceTax()       { return serviceTax; }
    public BigDecimal getSwacchBharatCess() { return swacchBharatCess; }
    public BigDecimal getFixedTax()         { return fixedTax; }
}