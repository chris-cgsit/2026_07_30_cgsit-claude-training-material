package at.cgs.training.legacy;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Invoice {

    public String invoiceNumber;
    public int customerId;
    public String customerName;
    public String customerType;
    public String vatId;
    public String country;
    public Date invoiceDate;
    public Date dueDate;
    public Date paidDate;
    public double previousYearRevenue;
    public List<Item> items = new ArrayList<Item>();

    public double netAmount;
    public double discountAmount;
    public double vatAmount;
    public double grossAmount;
    public double openAmount;
    public int dunningLevel;
    public double dunningFee;
    public double interest;

    public String internalNote;
    public boolean exported;

    public Invoice() {
    }

    public Invoice(String invoiceNumber, int customerId, String customerName, String customerType) {
        this.invoiceNumber = invoiceNumber;
        this.customerId = customerId;
        this.customerName = customerName;
        this.customerType = customerType;
    }

    public void addItem(String seminarTitle, Date seminarStart, int participants, double unitPrice) {
        Item i = new Item();
        i.seminarTitle = seminarTitle;
        i.seminarStart = seminarStart;
        i.participants = participants;
        i.unitPrice = unitPrice;
        items.add(i);
    }

    public static class Item {
        public String seminarTitle;
        public Date seminarStart;
        public int participants;
        public double unitPrice;
        public double lineNet;
        public double lineDiscount;
        public String discountReason = "";
        public boolean cancelled;
    }
}
