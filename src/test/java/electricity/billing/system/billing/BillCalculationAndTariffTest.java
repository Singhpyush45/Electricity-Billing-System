// Automated JUnit 5 Tariff & Rounding Verification - Implemented by Ritika Singh (25SCSE1010466)
package electricity.billing.system.billing;

import electricity.billing.system.model.TaxRate;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BillCalculationAndTariffTest {

    private final TaxRate standardTax = new TaxRate(
            new BigDecimal("9.00"), new BigDecimal("47.00"), new BigDecimal("22.00"),
            new BigDecimal("57.00"), new BigDecimal("6.00"), new BigDecimal("18.00"));

    @Test
    void normalTariffCalculatesExactBigDecimalTotal() {
        Bill bill = BillFactory.createBill("Normal", "100001", "January", 100, standardTax);
        assertInstanceOf(NormalBill.class, bill);
        assertEquals(new BigDecimal("900.00"), bill.getBreakdown().get("Energy Charge"));
        assertEquals(new BigDecimal("1050.00"), bill.calculateTotal());
    }

    @Test
    void industrialTariffAddsTwentyPercentSurchargeWithHalfUpRounding() {
        TaxRate fractionalTax = new TaxRate(
                new BigDecimal("7.33"), new BigDecimal("10.00"), new BigDecimal("5.00"),
                new BigDecimal("2.50"), new BigDecimal("1.25"), new BigDecimal("1.25"));
        Bill bill = BillFactory.createBill("Industrial", "100002", "February", 3, fractionalTax);
        assertInstanceOf(IndustrialBill.class, bill);
        assertEquals(new BigDecimal("26.39"), bill.getBreakdown().get("Energy Charge"));
        assertEquals(new BigDecimal("46.39"), bill.calculateTotal());
    }

    @Test
    void factoryHandlesLegacySpellingAndFallback() {
        assertInstanceOf(IndustrialBill.class, BillFactory.createBill("Industial", "1", "March", 10, standardTax));
        assertInstanceOf(NormalBill.class, BillFactory.createBill(null, "1", "March", 10, standardTax));
    }
}
