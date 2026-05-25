package com.project.service;

import com.project.dto.ExtractedDataDto;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PdfProcessingServiceTest {

    @Test
    void extractsAllSalesRowsFromPdfText() throws Exception {
        String text = """
                Corporate Sales Transactions Dataset
                Order ID Order Date Product Name Category Quantity Unit Price Total Revenue Region
                ORD001 2026-01-10 Enterprise Laptop Electronics 5 $1,200.00 $6,000.00 North
                ORD002 2026-01-12 Ergonomic Desk Chair Furniture 12 $250.00 $3,000.00 East
                ORD003 2026-01-15 27-inch 4K Monitor Electronics 8 $450.00 $3,600.00 West
                ORD004 2026-01-18 Wireless Keyboard & Mouse Accessories 25 $85.00 $2,125.00 South
                ORD005 2026-01-20 Standing Desk (Motorized) Furniture 4 $650.00 $2,600.00 North
                ORD006 2026-01-22 Noise-Canceling Headphones Accessories 15 $200.00 $3,000.00 West
                ORD007 2026-01-25 Laser Printer (Color) Electronics 3 $450.00 $1,350.00 East
                ORD008 2026-01-28 External 2TB SSD Accessories 30 $120.00 $3,600.00 South
                ORD009 2026-02-02 Conference Room Speaker Electronics 2 $350.00 $700.00 North
                ORD010 2026-02-05 Mesh Office Chair Furniture 10 $180.00 $1,800.00 West
                ORD011 2026-02-08 USB-C Docking Station Accessories 20 $150.00 $3,000.00 East
                ORD012 2026-02-10 Heavy-Duty Paper Shredder Office Supplies 6 $220.00 $1,320.00 South
                ORD013 2026-02-12 Whiteboard (Mobile) Office Supplies 5 $175.00 $875.00 North
                ORD014 2026-02-15 Mechanical Keyboard Accessories 12 $110.00 $1,320.00 West
                ORD015 2026-02-18 LED Desk Lamp Accessories 40 $45.00 $1,800.00 East
                ORD016 2026-02-20 Under-Desk Walking Pad Fitness 7 $320.00 $2,240.00 South
                Order ID Order Date Product Name Category Quantity Unit Price Total Revenue Region
                ORD017 2026-02-22 Multi-Plug Surge Protector Office Supplies 50 $25.00 $1,250.00 North
                ORD018 2026-02-25 Ergonomic Footrest Furniture 15 $40.00 $600.00 West
                ORD019 2026-02-28 Privacy Screen Filter (15.6") Accessories 22 $35.00 $770.00 East
                ORD020 2026-03-02 Label Maker (Handheld) Office Supplies 14 $60.00 $840.00 South
                """;

        PdfProcessingService service = new PdfProcessingService();
        Method method = PdfProcessingService.class.getDeclaredMethod("extractSalesData", String.class);
        method.setAccessible(true);

        @SuppressWarnings("unchecked")
        List<ExtractedDataDto> rows = (List<ExtractedDataDto>) method.invoke(service, text);

        assertEquals(20, rows.size());
        assertEquals("ORD001", rows.get(0).getData().get("Order ID"));
        assertEquals("Enterprise Laptop", rows.get(0).getData().get("Product Name"));
        assertEquals("Office Supplies", rows.get(11).getData().get("Category"));
        assertEquals("ORD020", rows.get(19).getData().get("Order ID"));
        assertEquals("Label Maker (Handheld)", rows.get(19).getData().get("Product Name"));
    }
}
