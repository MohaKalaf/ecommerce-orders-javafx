package com.mohammadkalaf.utils;

import com.mohammadkalaf.models.Order;
import com.mohammadkalaf.models.OrderDetails;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

import java.io.IOException;

public class InvoiceGenerator {

    // Generates a formal PDF receipt for a completed order and saves it to the local project directory.
    // Demonstrates advanced File I/O and utilization of external libraries.
    public static void generateOrderInvoice(Order order) {
        String fileName = "Invoice_" + order.getOrderNumber() + ".pdf";

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                contentStream.beginText();
                contentStream.setFont(PDType1Font.HELVETICA_BOLD, 16);
                contentStream.setLeading(14.5f);
                contentStream.newLineAtOffset(50, 700);

                // Write Header
                contentStream.showText("Official Order Invoice");
                contentStream.newLine();
                contentStream.setFont(PDType1Font.HELVETICA, 12);
                contentStream.showText("Order Number: " + order.getOrderNumber());
                contentStream.newLine();
                contentStream.showText("Date: " + order.getDate());
                contentStream.newLine();
                contentStream.showText("Status: " + order.getStatus());
                contentStream.newLine();
                contentStream.newLine();

                // Write Line Items
                contentStream.setFont(PDType1Font.HELVETICA_BOLD, 12);
                contentStream.showText("Items Purchased:");
                contentStream.newLine();
                contentStream.setFont(PDType1Font.HELVETICA, 12);

                for (OrderDetails item : order.getLineItems()) {
                    String itemLine = "- " + item.getProductName() + " (x" + item.getQuantity() + ") - £" + item.getUnitPrice();
                    contentStream.showText(itemLine);
                    contentStream.newLine();
                }

                contentStream.newLine();
                contentStream.setFont(PDType1Font.HELVETICA_BOLD, 14);
                contentStream.showText("Total Price: £" + order.getTotalOrderPrice());

                contentStream.endText();
            }

            document.save(fileName);
            System.out.println("Invoice successfully generated: " + fileName);

        } catch (IOException e) {
            System.err.println("Failed to generate PDF invoice for order " + order.getOrderNumber() + ": " + e.getMessage());
        }
    }
}