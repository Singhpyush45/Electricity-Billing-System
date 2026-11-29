package electricity.billing.system.model;

import java.util.Objects;

public class BillKey {

    private final String meterNo;
    private final String month;

    public BillKey(String meterNo, String month) {
        this.meterNo = meterNo;
        this.month = month;
    }

    public String getMeterNo() { return meterNo; }
    public String getMonth()   { return month; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BillKey other)) return false;
        return Objects.equals(meterNo, other.meterNo) && Objects.equals(month, other.month);
    }

    @Override
    public int hashCode() {
        return Objects.hash(meterNo, month);
    }
}