package pizzeria;

import org.junit.jupiter.api.Test;
import pizzeria.domain.PrintingException;
import pizzeria.domain.ReceiptPrinter;
import pizzeria.domain.models.Receipt;
import pizzeria.patterns.adapter.WriterReceiptPrinterAdapter;

import java.io.IOException;
import java.io.StringWriter;
import java.io.Writer;

import static org.junit.jupiter.api.Assertions.*;

class AdapterTest {
    private final Receipt receipt = Receipt.accepted("Ana", "Margherita + extra cheese", 11.0);

    @Test
    void translatesReceiptIntoTextWrittenToTheWriter() {
        StringWriter out = new StringWriter();
        new WriterReceiptPrinterAdapter(out).print(receipt);
        assertEquals("RECEIPT | Ana | Margherita + extra cheese | $11.00\n", out.toString());
    }

    @Test
    void translatesCheckedIoExceptionIntoDomainException() {
        Writer broken = new Writer() {
            @Override public void write(char[] c, int o, int l) throws IOException { throw new IOException("disk full"); }
            @Override public void flush() { }
            @Override public void close() { }
        };
        ReceiptPrinter printer = new WriterReceiptPrinterAdapter(broken);
        PrintingException e = assertThrows(PrintingException.class, () -> printer.print(receipt));
        assertTrue(e.getCause() instanceof IOException);
    }

    @Test
    void flushesTheWriterAfterEveryReceipt() {
        int[] flushes = {0};
        Writer counting = new Writer() {
            @Override public void write(char[] c, int o, int l) { }
            @Override public void flush() { flushes[0]++; }
            @Override public void close() { }
        };
        new WriterReceiptPrinterAdapter(counting).print(receipt);
        assertEquals(1, flushes[0]);
    }
}
