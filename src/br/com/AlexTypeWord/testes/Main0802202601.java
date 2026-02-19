package br.com.AlexTypeWord.testes;

import java.awt.*;
import java.awt.datatransfer.*;
import javax.swing.JOptionPane;

public class Main0802202601 {
    public static void main(String[] args) throws Exception {
        String lastData = "";
        System.out.println("Monitorando Excel... Selecione e copie células.");

        while (true) {
            String data = getClipboardTextWithRetry(5, 200); // 5 tentativas, 200ms entre elas

            if (data != null && !data.equals(lastData)) {
                lastData = data;
                processExcelData(data);
            }
            Thread.sleep(800);
        }
    }

    private static String getClipboardTextWithRetry(int maxRetries, int sleepMillis) {
        for (int i = 0; i < maxRetries; i++) {
            try {
                Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
                Transferable contents = clipboard.getContents(null);
                if (contents != null && contents.isDataFlavorSupported(DataFlavor.stringFlavor)) {
                    return (String) contents.getTransferData(DataFlavor.stringFlavor);
                }
                return null;
            } catch (IllegalStateException e) {
                // Clipboard travado pelo Windows/Excel, aguarda e tenta de novo
                try { Thread.sleep(sleepMillis); } catch (InterruptedException ignored) {}
            } catch (Exception e) {
                break; // Outros erros (ex: formato inválido) não valem retentativa
            }
        }
        return null;
    }

    private static void processExcelData(String text) {
        String[] elements = text.split("\\t|\\R");
        double sum = 0;
        int count = 0;

        for (String element : elements) {
            String clean = element.trim();
            if (clean.isEmpty()) continue;
            try {
                // Remove ponto de milhar e troca vírgula por ponto
                String normalized = clean.replace(".", "").replace(",", ".");
                sum += Double.parseDouble(normalized);
                count++;
            } catch (NumberFormatException ignored) {}
        }
        if (count > 0) showPopup(sum, count);
    }

    private static void showPopup(double sum, int count) {
        String result = String.format("%.2f", sum).replace(".", ",");
        JOptionPane.showMessageDialog(null, "Soma: " + result + "\nCélulas: " + count,
                "Calculadora Excel", JOptionPane.INFORMATION_MESSAGE);
    }
}
