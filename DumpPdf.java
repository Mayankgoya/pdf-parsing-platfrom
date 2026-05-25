import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import java.io.File;
import java.io.IOException;

public class DumpPdf {
    public static void main(String[] args) throws IOException {
        File file = new File(args.length > 0 ? args[0] : "C:/Users/mg303/Downloads/structured_sales_data.pdf");
        try (PDDocument document = Loader.loadPDF(file)) {
            PDFTextStripper stripper = new PDFTextStripper();
            System.out.println(stripper.getText(document));
        }
    }
}
