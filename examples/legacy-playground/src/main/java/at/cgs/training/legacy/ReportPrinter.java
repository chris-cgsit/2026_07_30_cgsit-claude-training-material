package at.cgs.training.legacy;

import java.util.List;

public class ReportPrinter {

    public void printInvoice(Invoice inv) {
        String out = "";
        out = out + "==========================================================\n";
        out = out + "Rechnung " + inv.invoiceNumber + "   vom " + DateUtil.format(inv.invoiceDate) + "\n";
        out = out + "Kunde   " + inv.customerName + " (" + inv.customerType + ", " + inv.country + ")\n";
        out = out + "----------------------------------------------------------\n";

        for (int i = 0; i < inv.items.size(); i++) {
            Invoice.Item item = inv.items.get(i);
            String title = item.seminarTitle;
            if (title.length() > 28) {
                title = title.substring(0, 28);
            }
            while (title.length() < 28) {
                title = title + " ";
            }
            String flag = "";
            if (item.cancelled) {
                flag = "  STORNIERT";
            }
            out = out + title + " " + item.participants + " x " + item.unitPrice
                    + "  = " + (item.lineNet - item.lineDiscount) + flag + "\n";
            if (item.discountReason.length() > 0) {
                out = out + "    Rabatt: " + item.discountReason + " (" + item.lineDiscount + ")\n";
            }
        }

        out = out + "----------------------------------------------------------\n";
        out = out + "Netto            " + inv.netAmount + "\n";
        out = out + "Rabatt           " + inv.discountAmount + "\n";
        out = out + "USt              " + inv.vatAmount + "\n";
        out = out + "Brutto           " + inv.grossAmount + "\n";
        out = out + "Faellig am       " + DateUtil.format(inv.dueDate) + "\n";
        if (inv.internalNote != null) {
            out = out + "Hinweis          " + inv.internalNote + "\n";
        }
        if (inv.dunningLevel > 0) {
            out = out + "Mahnstufe        " + inv.dunningLevel + " (Spesen " + inv.dunningFee
                    + ", Zinsen " + inv.interest + ")\n";
        }
        out = out + "==========================================================\n";
        System.out.println(out);
    }

    public void printSummary(List<Invoice> invoices) {
        double gross = 0;
        double open = 0;
        int dunned = 0;
        String quarters = "";

        for (Invoice inv : invoices) {
            gross = gross + inv.grossAmount;
            open = open + inv.openAmount;
            if (inv.dunningLevel > 0) {
                dunned = dunned + 1;
            }
            if (inv.invoiceDate != null) {
                quarters = quarters + "Q" + DateUtil.quarterOf(inv.invoiceDate) + " ";
            }
        }

        System.out.println("Rechnungen gesamt : " + invoices.size());
        System.out.println("Bruttoumsatz      : " + gross);
        System.out.println("Offen             : " + open);
        System.out.println("Gemahnt           : " + dunned);
        System.out.println("Quartale          : " + quarters);
    }

    public String toCsv(List<Invoice> invoices) {
        String csv = "invoice;customer;net;discount;vat;gross;open;dunning\n";
        for (Invoice inv : invoices) {
            csv = csv + inv.invoiceNumber + ";" + inv.customerName + ";" + inv.netAmount + ";"
                    + inv.discountAmount + ";" + inv.vatAmount + ";" + inv.grossAmount + ";"
                    + inv.openAmount + ";" + inv.dunningLevel + "\n";
        }
        return csv;
    }
}
