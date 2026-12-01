package pizzeria.domain;

import pizzeria.domain.models.Receipt;

/** Target interface of the Adapter: how our domain wants receipts printed. */
public interface ReceiptPrinter {
    void print(Receipt receipt);
}
