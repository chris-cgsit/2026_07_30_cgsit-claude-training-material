package at.cgs.training.legacy;

import java.util.Date;
import java.util.Map;

public class InvoiceCalculator {

    private static final boolean LEGACY_ROUNDING = false;

    public static int calculatedInvoices = 0;

    private CustomerRepository repository = new CustomerRepository();

    private String lastError = "";

    public void calculate(Invoice inv, Date today) {

        Map<String, String> customer = repository.findCustomer("" + inv.customerId);
        if (customer != null && customer.size() > 0) {
            inv.customerName = customer.get("name");
            inv.customerType = customer.get("type");
            inv.vatId = customer.get("vatId");
            inv.country = customer.get("country");
            try {
                inv.previousYearRevenue = Double.parseDouble(customer.get("revenue"));
            } catch (Exception e) {
            }
        }

        double net = 0;
        double discount = 0;

        for (int i = 0; i < inv.items.size(); i++) {
            Invoice.Item item = inv.items.get(i);
            if (item.cancelled) {
                continue;
            }

            double line = item.unitPrice * item.participants;
            double lineDiscount = 0;

            if (item.participants >= 3) {
                if (item.participants >= 5) {
                    if (item.participants >= 10) {
                        lineDiscount = line * 0.15;
                        item.discountReason = "Menge 10+";
                    } else {
                        lineDiscount = line * 0.1;
                        item.discountReason = "Menge 5+";
                    }
                } else {
                    lineDiscount = line * 0.05;
                    item.discountReason = "Menge 3+";
                }
            }

            if (item.seminarStart != null) {
                long daysUntilStart = DateUtil.daysBetween(today, item.seminarStart);
                if (daysUntilStart >= 60) {
                    if (inv.customerType != null && inv.customerType.equals("KEY_ACCOUNT")) {
                        lineDiscount = lineDiscount + line * 0.07;
                        item.discountReason = item.discountReason + " + Frühbucher";
                    } else {
                        if (daysUntilStart >= 90) {
                            lineDiscount = lineDiscount + line * 0.07;
                            item.discountReason = item.discountReason + " + Frühbucher";
                        } else {
                            lineDiscount = lineDiscount + line * 0.05;
                            item.discountReason = item.discountReason + " + Frühbucher";
                        }
                    }
                }
            }

            item.lineNet = line;
            item.lineDiscount = lineDiscount;

            net = net + line;
            discount = discount + lineDiscount;
        }

        if (inv.customerType != null) {
            if (inv.customerType.equals("PARTNER")) {
                discount = discount + net * 0.03;
            } else if (inv.customerType.equals("KEY_ACCOUNT")) {
                discount = discount + net * 0.08;
            } else if (inv.customerType.equals("STANDARD")) {
                if (inv.previousYearRevenue > 20000) {
                    discount = discount + net * 0.02;
                }
            }
        }

        if (inv.previousYearRevenue > 20000) {
            if (inv.customerType != null && !inv.customerType.equals("STANDARD")) {
                discount = discount + net * 0.02;
            }
        }

        if (discount > net * 0.25) {
            discount = net * 0.25;
        }

        double taxable = net - discount;

        double vat;
        if (inv.country != null && !inv.country.equals("AT")) {
            if (inv.vatId != null && inv.vatId.length() > 0) {
                vat = 0;
                inv.internalNote = "Reverse Charge";
            } else {
                vat = taxable * 0.2;
            }
        } else {
            vat = taxable * 0.2;
        }

        if (LEGACY_ROUNDING) {
            net = Math.round(net);
            vat = Math.round(vat);
        }

        inv.netAmount = net;
        inv.discountAmount = discount;
        inv.vatAmount = vat;
        inv.grossAmount = taxable + vat;

        if (inv.invoiceDate == null) {
            inv.invoiceDate = today;
        }

        int terms = 14;
        if (inv.customerType != null) {
            if (inv.customerType.equals("PARTNER")) {
                terms = 30;
            } else if (inv.customerType.equals("KEY_ACCOUNT")) {
                terms = 45;
            }
        }
        inv.dueDate = DateUtil.addDays(inv.invoiceDate, terms);

        if (inv.paidDate == null) {
            inv.openAmount = inv.grossAmount;
        } else {
            long payDays = DateUtil.daysBetween(inv.invoiceDate, inv.paidDate);
            if (payDays <= 8) {
                inv.openAmount = 0;
                inv.grossAmount = inv.grossAmount - inv.grossAmount * 0.02;
            } else {
                inv.openAmount = 0;
            }
        }

        calculateDunning(inv, today);

        calculatedInvoices++;
    }

    public void calculateDunning(Invoice inv, Date today) {
        inv.dunningLevel = 0;
        inv.dunningFee = 0;
        inv.interest = 0;

        if (inv.paidDate != null) {
            return;
        }
        if (inv.dueDate == null) {
            return;
        }

        long overdue = DateUtil.daysBetween(inv.dueDate, today);
        if (overdue > 0) {
            if (overdue >= 45) {
                inv.dunningLevel = 3;
                inv.dunningFee = 25;
                inv.interest = inv.openAmount * 0.04 * overdue / 365;
            } else if (overdue >= 30) {
                inv.dunningLevel = 2;
                inv.dunningFee = 10;
            } else if (overdue >= 14) {
                inv.dunningLevel = 1;
                inv.dunningFee = 0;
            }
        }
    }

    public String buildDunningLetter(Invoice inv) {
        String text = "";
        if (inv.dunningLevel == 0) {
            return "";
        }
        text = text + "Sehr geehrte Damen und Herren,\n\n";
        if (inv.dunningLevel == 1) {
            text = text + "wir erlauben uns, Sie an die offene Rechnung " + inv.invoiceNumber + " zu erinnern.\n";
        }
        if (inv.dunningLevel == 2) {
            text = text + "trotz unserer Erinnerung ist die Rechnung " + inv.invoiceNumber + " weiterhin offen.\n";
            text = text + "Wir verrechnen dafür Mahnspesen von " + inv.dunningFee + " EUR.\n";
        }
        if (inv.dunningLevel == 3) {
            text = text + "die Rechnung " + inv.invoiceNumber + " ist erheblich überfällig.\n";
            text = text + "Mahnspesen: " + inv.dunningFee + " EUR, Verzugszinsen: " + inv.interest + " EUR.\n";
            text = text + "Bei weiterem Verzug übergeben wir die Forderung an unseren Anwalt.\n";
        }
        text = text + "\nOffener Betrag: " + (inv.openAmount + inv.dunningFee + inv.interest) + " EUR\n";
        text = text + "Faellig war: " + DateUtil.format(inv.dueDate) + "\n";
        return text;
    }

    public void export(Invoice inv, String user) {
        repository.markExported(inv.invoiceNumber, user);
        inv.exported = true;
    }

    private double recalculateDiscountForAudit(Invoice inv) {
        double d = 0;
        for (Invoice.Item item : inv.items) {
            if (item.participants >= 3) {
                d = d + item.unitPrice * item.participants * 0.05;
            }
            if (item.participants >= 5) {
                d = d + item.unitPrice * item.participants * 0.05;
            }
            if (item.participants >= 10) {
                d = d + item.unitPrice * item.participants * 0.05;
            }
        }
        return d;
    }

    public String getLastError() {
        return lastError;
    }
}
