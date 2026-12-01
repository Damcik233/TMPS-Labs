package pizzeria.patterns.adapter;

import pizzeria.domain.PrintingException;
import pizzeria.domain.ReceiptPrinter;
import pizzeria.domain.models.Receipt;

import java.io.IOException;
import java.io.Writer;
import java.util.Locale;

/**
 * ADAPTER.
 * Target  : ReceiptPrinter  - print(Receipt)
 * Adaptee : java.io.Writer  - write(String) / flush(), throws checked IOException (JDK, cannot change)
 * It renders the domain object into text, calls the adaptee, and translates IOException
 * into the domain's PrintingException.
 */
public class WriterReceiptPrinterAdapter implements ReceiptPrinter {
    private final Writer adaptee;

    public WriterReceiptPrinterAdapter(Writer adaptee) { this.adaptee = adaptee; }

    @Override
    public void print(Receipt receipt) {
        String line = String.format(Locale.ROOT, "RECEIPT | %s | %s | $%.2f\n",
                receipt.customer(), receipt.description(), receipt.total());
        try {
            adaptee.write(line);                     // translate the call
            adaptee.flush();
        } catch (IOException e) {
            throw new PrintingException("Cannot print receipt for " + receipt.customer(), e);   // translate the error
        }
    }
}
