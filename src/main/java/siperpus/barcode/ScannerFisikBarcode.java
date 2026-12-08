package siperpus.barcode;

import java.util.Scanner;

/**
 * Implementasi pembaca barcode melalui perangkat USB HID Scanner.
 */
public class ScannerFisikBarcode implements PembacaBarcode {
    private final String portPerangkat;
    private final Scanner inputStream;

    public ScannerFisikBarcode(String portPerangkat, Scanner inputStream) {
        this.portPerangkat = portPerangkat;
        this.inputStream = inputStream;
    }

    @Override
    public String pindaiKode() {
        System.out.print("[USB Scanner @ " + portPerangkat + " - Tembak barcode]: ");
        return inputStream.nextLine().trim();
    }

    @Override
    public String getNamaMode() {
        return "USB Scanner (" + portPerangkat + ")";
    }
}
