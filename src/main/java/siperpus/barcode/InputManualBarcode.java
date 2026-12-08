package siperpus.barcode;

import java.util.Scanner;

/**
 * Implementasi pembaca barcode melalui input manual keyboard.
 */
public class InputManualBarcode implements PembacaBarcode {
    private final Scanner inputStream;

    public InputManualBarcode(Scanner inputStream) {
        this.inputStream = inputStream;
    }

    @Override
    public String pindaiKode() {
        System.out.print("[Input Manual - Ketik kode barcode]: ");
        return inputStream.nextLine().trim();
    }

    @Override
    public String getNamaMode() {
        return "Input Manual Keyboard";
    }
}
