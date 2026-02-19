import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.event.KeyEvent;
import com.github.kwhat.jnativehook.GlobalScreen;
import com.github.kwhat.jnativehook.NativeHookException;
import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent;
import com.github.kwhat.jnativehook.keyboard.NativeKeyListener;

import javax.swing.*;
import java.sql.SQLOutput;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner; // 1. Importar Scanner

public class TypeWord implements NativeKeyListener {

    // 2. Variáveis para armazenar a configuração
    private static int keyToUse1 = NativeKeyEvent.VC_F2;
    private static int keyToUse2 = NativeKeyEvent.VC_F3;
    private static String wordToType1 = "default text";
    private static String wordToType2 = "default text";

    private static String gravaUltimasLetras="";
    private static String palavraParaSair="";

    private static final Map<String, Integer> keyMap = new HashMap<>();

    static {
        // Inicializa o mapa com as teclas comuns. Adicione mais se necessário.
        // Teclas de Função (F1 - F12)
        for (int i = 1; i <= 12; i++) {
            keyMap.put("f" + i, NativeKeyEvent.VC_F1 + (i - 1));
        }

// Alfabéticas (A - Z)
        for (char c = 'a'; c <= 'z'; c++) {
            try {
                keyMap.put(String.valueOf(c), NativeKeyEvent.class.getField("VC_" + String.valueOf(c).toUpperCase()).getInt(null));
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            } catch (NoSuchFieldException e) {
                throw new RuntimeException(e);
            }
        }

// Numéricas do topo (0 - 9)
        for (int i = 0; i <= 9; i++) {
            keyMap.put(String.valueOf(i), NativeKeyEvent.VC_0 + i);
        }

// Teclas de Controle e Modificadores
        keyMap.put("esc", NativeKeyEvent.VC_ESCAPE);
        keyMap.put("enter", NativeKeyEvent.VC_ENTER);
        keyMap.put("tab", NativeKeyEvent.VC_TAB);
        keyMap.put("space", NativeKeyEvent.VC_SPACE);
        keyMap.put("backspace", NativeKeyEvent.VC_BACKSPACE);
        keyMap.put("shift", NativeKeyEvent.VC_SHIFT);
        keyMap.put("ctrl", NativeKeyEvent.VC_CONTROL);
        keyMap.put("alt", NativeKeyEvent.VC_ALT);
        keyMap.put("meta", NativeKeyEvent.VC_META); // Tecla Windows/Command
        keyMap.put("caps_lock", NativeKeyEvent.VC_CAPS_LOCK);

// Navegação e Edição
        keyMap.put("up", NativeKeyEvent.VC_UP);
        keyMap.put("down", NativeKeyEvent.VC_DOWN);
        keyMap.put("left", NativeKeyEvent.VC_LEFT);
        keyMap.put("right", NativeKeyEvent.VC_RIGHT);
        keyMap.put("ins", NativeKeyEvent.VC_INSERT);
        keyMap.put("del", NativeKeyEvent.VC_DELETE);
        keyMap.put("home", NativeKeyEvent.VC_HOME);
        keyMap.put("end", NativeKeyEvent.VC_END);
        keyMap.put("page_up", NativeKeyEvent.VC_PAGE_UP);
        keyMap.put("page_down", NativeKeyEvent.VC_PAGE_DOWN);

// Teclado Numérico (Numpad)
        keyMap.put("num_lock", NativeKeyEvent.VC_NUM_LOCK);
        keyMap.put("kp_0", NativeKeyEvent.VC_0);
        keyMap.put("kp_1", NativeKeyEvent.VC_1);
        keyMap.put("kp_2", NativeKeyEvent.VC_2);
        keyMap.put("kp_3", NativeKeyEvent.VC_3);
        keyMap.put("kp_4", NativeKeyEvent.VC_4);
        keyMap.put("kp_5", NativeKeyEvent.VC_5);
        keyMap.put("kp_6", NativeKeyEvent.VC_6);
        keyMap.put("kp_7", NativeKeyEvent.VC_7);
        keyMap.put("kp_8", NativeKeyEvent.VC_8);
        keyMap.put("kp_9", NativeKeyEvent.VC_9);
        keyMap.put("kp_add", NativeKeyEvent.VC_COMMA);
        keyMap.put("kp_sub", NativeKeyEvent.VC_MINUS);
        keyMap.put("kp_div", NativeKeyEvent.VC_SLASH);
        keyMap.put("kp_enter", NativeKeyEvent.VC_ENTER);

// Símbolos Comuns
        keyMap.put("comma", NativeKeyEvent.VC_COMMA);
        keyMap.put("period", NativeKeyEvent.VC_PERIOD);
        keyMap.put("slash", NativeKeyEvent.VC_SLASH);
        keyMap.put("semicolon", NativeKeyEvent.VC_SEMICOLON);
        keyMap.put("equals", NativeKeyEvent.VC_EQUALS);
        keyMap.put("minus", NativeKeyEvent.VC_MINUS);
        // ... adicione outras conforme documentação do JNativeHook
    }

    private static final Map<String, Integer> keyMap2 = new HashMap<>();
    static {
        keyMap2.put(")", 48);
        keyMap2.put("!", 49);
        keyMap2.put("@", 50);
        keyMap2.put("#", 51);
        keyMap2.put("$", 52);
        keyMap2.put("%", 53);
        keyMap2.put("undefined", 54); // Corrigido de 'indefined'
        keyMap2.put("&", 55);
        keyMap2.put("*", 56);
        keyMap2.put("(", 57);
    }

    private static final Map<String, Integer> keyMap3 = new HashMap<>();
    static {
        for (char c = 'a'; c <= 'z'; c++) {
            try {
                String fieldName = "VC_" + String.valueOf(c).toUpperCase();
                int value = NativeKeyEvent.class.getField(fieldName).getInt(null);
                keyMap3.put(String.valueOf(c), value);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        //DUAS LINHAS ABAIXO SÃO REFERENTES A FUNÇÃO DE SOMAR O CLIPBOARD
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        String lastData = "";

        // 3. Perguntar antes de começar
        Scanner scanner = new Scanner(System.in);
        System.out.print("Digite a tecla de atalho para o SLOT1 (ex: f2): ");
        String input1 = scanner.nextLine().toLowerCase();
        if (keyMap.containsKey(input1)) {
            keyToUse1 = keyMap.get(input1);
        } else {
            System.out.println("Tecla não mapeada ou inválida.");
            // Define um padrão se não encontrar
            keyToUse1 = NativeKeyEvent.VC_ESCAPE;
        }
        System.out.println("Qual palavra você quer digitar para o SLOT1?");
        wordToType1 = scanner.nextLine();

        System.out.print("Digite a tecla de atalho para o SLOT2 (ex: f3): ");
        String input2 = scanner.nextLine().toLowerCase();
        if (keyMap.containsKey(input2)) {
            keyToUse2 = keyMap.get(input2);
        } else {
            System.out.println("Tecla não mapeada ou inválida.");
            // Define um padrão se não encontrar
            keyToUse2 = NativeKeyEvent.VC_PAGE_DOWN;
        }
        System.out.println("Qual palavra você quer digitar para o SLOT2?");
        wordToType2 = scanner.nextLine();

        System.out.println("Digite uma frase com no max 10 letras para sair do sistema.");
        String palavraParaSair1 = scanner.nextLine();
        if(palavraParaSair1.length()>=10){
            palavraParaSair=palavraParaSair1.substring(0,9);
        }else{
            palavraParaSair=palavraParaSair1;
        }

        System.out.println("CONFIGURADO!");
        System.out.println("Use a tecla %s para digitar  ".formatted(input1) + wordToType1);
        System.out.println("Use a tecla %s para digitar  ".formatted(input2) + wordToType2);
        System.out.println("Digite %s para sair.".formatted(palavraParaSair));

        try {
            GlobalScreen.registerNativeHook();
        } catch (NativeHookException ex) {
            System.err.println("Erro ao registrar a tecla: " + ex.getMessage());
            System.exit(1);
        }

        GlobalScreen.addNativeKeyListener(new TypeWord());

        //CODIGOS REFERENTES A FUNÇÃO DE COLAR DO CLIPBOARD
        while (true) {
            try {
                Transferable contents = clipboard.getContents(null);
                if (contents != null && contents.isDataFlavorSupported(DataFlavor.stringFlavor)) {
                    String data = (String) contents.getTransferData(DataFlavor.stringFlavor);

                    if (!data.equals(lastData)) {
                        lastData = data;
                        processExcelData(data);
                    }
                }
            } catch (Exception e) {
                // Erros de acesso rápido ao clipboard são ignorados
            }
            Thread.sleep(800);
        }

    }

    @Override
    public void nativeKeyPressed(NativeKeyEvent e) {
        // 4. Usar a variável configurada em vez de F2 fixo
        if (e.getKeyCode() == keyToUse1) {
            type(wordToType1);
        }
        if (e.getKeyCode() == keyToUse2) {
            type(wordToType2);
        }
        // Opcional: ESC para sair

        String keypressed3=NativeKeyEvent.getKeyText(e.getKeyCode());
        if (keyMap3.containsKey(keypressed3.toLowerCase())) {
            if (gravaUltimasLetras.length()>=10){
                String p1=NativeKeyEvent.getKeyText(e.getKeyCode());
                String p2=gravaUltimasLetras.substring(1, gravaUltimasLetras.length());
                gravaUltimasLetras=p2+p1;
//                System.out.println(gravaUltimasLetras);
            } else{
                String p1=NativeKeyEvent.getKeyText(e.getKeyCode());
                String p2=gravaUltimasLetras;
                gravaUltimasLetras=p2+p1;
//                System.out.println(gravaUltimasLetras);
            }
        }

        if (gravaUltimasLetras.contains(palavraParaSair.toUpperCase())) {
            System.exit(0);
        }
    }

    public void KeyTyped(KeyEvent e) {
        // getKeyChar() funciona corretamente aqui
        System.out.println(e.getKeyChar());
    }

    // O restante do código (type e typeChar) permanece o mesmo
    private void type(String word) {
        try {
            Robot robot = new Robot();
            robot.delay(500); // Pausa inicial para o usuário soltar a tecla de atalho

            for (char c : word.toCharArray()) {
                typeChar(robot, c);
            }
        } catch (AWTException | InterruptedException e) {
            System.out.println(e.getMessage());;
        }
    }

    private void typeChar(Robot robot, char c) throws InterruptedException {
        boolean isUpperCase = Character.isUpperCase(c);
        int keyCode = KeyEvent.getExtendedKeyCodeForChar(c);

        if (keyCode == KeyEvent.VK_UNDEFINED) {
            System.err.println("Caractere não suportado: " + c);
            return;
        }

        if (isUpperCase || isSpecialShiftChar(c)) {
              robot.keyPress(KeyEvent.VK_SHIFT); //o robot vai pressionar a tecla shift se o caractere for maiusculo ou for um caractere especial
              keyCode=keyMap2.get(String.valueOf(c));
        }

        try {
            robot.keyPress(keyCode);
            robot.keyRelease(keyCode);
        }catch (IllegalArgumentException e) {
            System.out.println("Aqui aconteceu um erro tratado "+keyCode);
        }
        finally {
            if (isUpperCase || isSpecialShiftChar(c)) {
                robot.keyRelease(KeyEvent.VK_SHIFT);
            }
        }
        robot.delay(10); // Pequeno atraso para estabilidade
    }
    private boolean isSpecialShiftChar(char c) throws InterruptedException {
        // Define caracteres que geralmente precisam de SHIFT no teclado
        String shiftChars = "!@#$%^&*()_+{}|:\"<>?";
        return shiftChars.indexOf(c) != -1;
    }
        //DESSE PONTO EM DIANTE SERÁ A APLICAÇÃO DE SOMA O QUE FOR COPIADO NO CTR + C

    private static void processExcelData(String text) {
        // O Excel separa colunas por TAB (\t) e linhas por QUEBRA DE LINHA (\R)
        // O regex [\t\R] captura ambos
        String[] elements = text.split("\\t|\\R");
        double sum = 0;
        int count = 0;

        for (String element : elements) {
            String cleanElement = element.trim();
            if (cleanElement.isEmpty()) continue;

            try {
                // Trata o formato brasileiro: remove pontos de milhar e troca vírgula por ponto
                // Ex: "1.250,50" -> "1250.50"
                String normalized = cleanElement.replace(".", "").replace(",", ".");

                sum += Double.parseDouble(normalized);
                count++;
            } catch (NumberFormatException e) {
                // Ignora células de texto (cabeçalhos, etc)
            }
        }

        if (count > 0) {
            showPopup(sum, count);
        }
    }

    private static void showPopup(double sum, int count) {
        // Formata o resultado para exibir com vírgula novamente no popup
        String result = String.format("%.2f", sum).replace(".", ",");

        JOptionPane.showMessageDialog(null,
                "Soma das celulas: " + result + "\nCelulas numericas: " + count,
                "Soma Selecao",
                JOptionPane.INFORMATION_MESSAGE);
    }

}