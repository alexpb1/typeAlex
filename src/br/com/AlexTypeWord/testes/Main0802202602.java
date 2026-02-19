package br.com.AlexTypeWord.testes;
import javax.swing.*;
import java.awt.Toolkit;
import java.awt.datatransfer.*;
import java.io.IOException;
public class Main0802202602 {
        public static void main(String[] args) {
            System.out.println("--- Monitor de Área de Transferência ---");

            // Obtém o Clipboard do sistema
            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();

            try {
                // Pega o conteúdo atual
                Transferable contents = clipboard.getContents(null);

                if (contents == null) {
                    System.out.println("A área de transferência está vazia.");
                } else {
                    // 1. Listar os Formatos (DataFlavors) disponíveis
                    DataFlavor[] flavors = contents.getTransferDataFlavors();

                    System.out.println("Formatos detectados:");
                    for (DataFlavor flavor : flavors) {
                        System.out.println("- Tipo: " + flavor.getMimeType() + " [" + flavor.getHumanPresentableName() + "]");
                        ShowPopUp("- Tipo: " + flavor.getMimeType() + " [" + flavor.getHumanPresentableName() + "]");
                    }

                    System.out.println("\n--- Resumo do Conteúdo ---");

                    // 2. Identificar tipos específicos
                    if (contents.isDataFlavorSupported(DataFlavor.stringFlavor)) {
                        String text = (String) contents.getTransferData(DataFlavor.stringFlavor);

                        // Verificação simples de Tabela (geralmente contém tabulações \t)
                        if (text.contains("\t") && text.contains("\n")) {
                            System.out.println("Tipo detectado: TABELA/PLANILHA");
                        } else {
                            System.out.println("Tipo detectado: TEXTO SIMPLES");
                        }
                        System.out.println("Conteúdo:\n" + text);

                    } else if (contents.isDataFlavorSupported(DataFlavor.imageFlavor)) {
                        System.out.println("Tipo detectado: IMAGEM");
                        System.out.println("Detalhe: Objeto de imagem binária capturado.");

                    } else if (contents.isDataFlavorSupported(DataFlavor.javaFileListFlavor)) {
                        System.out.println("Tipo detectado: ARQUIVOS/DIRETÓRIOS");
                        System.out.println("Conteúdo: " + contents.getTransferData(DataFlavor.javaFileListFlavor));
                    } else {
                        System.out.println("Tipo detectado: Outro formato binário ou desconhecido.");
                    }
                }
            } catch (UnsupportedFlavorException | IOException e) {
                System.err.println("Erro ao acessar o clipboard: " + e.getMessage());
            }
        }

        private static void ShowPopUp(String texto){
            JOptionPane.showMessageDialog(null,
                    "Detalhes: " + texto,
                    "Monitor de Clipboard",
                    JOptionPane.INFORMATION_MESSAGE);
        }
}
