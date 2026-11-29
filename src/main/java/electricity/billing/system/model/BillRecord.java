package electricity.billing.system.model;

import electricity.billing.system.util.MoneyUtil;
import java.math.BigDecimal;
import java.sql.Timestamp;

public class BillRecord {

    public static final String PAID = "Paid";
    public static final String NOT_PAID = "Not Paid";

    private final String meterNo;
    private final String month;
    private final int units;
    private final BigDecimal totalBill;
    private String status;
    private final Timestamp createdAt;

    public BillRecord(String meterNo, String month, int units, BigDecimal totalBill, String status) {
        this(meterNo, month, units, totalBill, status, null);
    }

    public BillRecord(String meterNo, String month, int units, BigDecimal totalBill,
                      String status, Timestamp createdAt) {
        this.meterNo = meterNo;
        this.month = month;
        this.units = units;
        this.totalBill = MoneyUtil.scale(totalBill);
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getMeterNo()       { return meterNo; }
    public String getMonth()         { return month; }
    public int getUnits()            { return units; }
    public BigDecimal getTotalBill() { return totalBill; }
    public String getStatus()        { return status; }
    public Timestamp getCreatedAt()  { return createdAt; }

    public void setStatus(String status) { this.status = status; }

    public boolean isPaid() {
        return PAID.equalsIgnoreCase(status);
    }
}