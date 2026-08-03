package at.cgs.training.legacy;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        Date today = DateUtil.date(2026, 3, 2);

        InvoiceCalculator calculator = new InvoiceCalculator();
        ReportPrinter printer = new ReportPrinter();
        CustomerRepository repository = new CustomerRepository();

        List<Invoice> invoices = new ArrayList<Invoice>();

        Invoice a = new Invoice("2026-0001", 4711, "Alpine Software GmbH", "PARTNER");
        a.invoiceDate = DateUtil.date(2026, 1, 8);
        a.addItem("Clean Architecture kompakt", DateUtil.date(2026, 6, 15), 6, 1290);
        a.addItem("Testing Legacy Systems", DateUtil.date(2026, 3, 20), 2, 1150);
        invoices.add(a);

        Invoice b = new Invoice("2026-0002", 4713, "Bavaria Systems AG", "KEY_ACCOUNT");
        b.invoiceDate = DateUtil.date(2026, 2, 20);
        b.addItem("Modern Java in Practice", DateUtil.date(2026, 9, 1), 12, 1790);
        b.addItem("Container und Cloud Basics", DateUtil.date(2026, 4, 6), 3, 1490);
        b.items.get(1).cancelled = true;
        invoices.add(b);

        Invoice c = new Invoice("2026-0003", 4714, "Kleinbetrieb Huber", "STANDARD");
        c.invoiceDate = DateUtil.date(2026, 2, 25);
        c.paidDate = DateUtil.date(2026, 3, 1);
        c.addItem("Testing Legacy Systems", DateUtil.date(2026, 3, 30), 1, 1150);
        invoices.add(c);

        for (Invoice inv : invoices) {
            calculator.calculate(inv, today);
            printer.printInvoice(inv);
        }

        printer.printSummary(invoices);

        System.out.println();
        System.out.println("--- Mahnungen ---");
        for (Invoice inv : invoices) {
            String letter = calculator.buildDunningLetter(inv);
            if (letter.length() > 0) {
                System.out.println(letter);
            }
        }

        System.out.println("--- Kundensuche 'software' ---");
        System.out.println(repository.searchByName("software"));

        System.out.println("--- CSV Export ---");
        System.out.println(printer.toCsv(invoices));

        calculator.export(a, "schulung");
        System.out.println("Exportiert: " + a.exported
                + ", berechnete Rechnungen: " + InvoiceCalculator.calculatedInvoices);
    }
}
