import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.*;
import java.util.regex.*;

public class AnalizadorTexto extends JFrame {

    private JTextArea areaTexto;
    private File archivoActual = null;

    public AnalizadorTexto() {
        setTitle("Analizador de Texto ");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        areaTexto = new JTextArea();
        JScrollPane scroll = new JScrollPane(areaTexto);

        JMenuBar barraMenu = new JMenuBar();

        // Menú Archivo
        JMenu menuArchivo = new JMenu("Archivo");
        JMenuItem abrir = new JMenuItem("Abrir");
        JMenuItem guardar = new JMenuItem("Guardar");
        JMenuItem guardarComo = new JMenuItem("Guardar como");

        abrir.addActionListener(e -> abrirArchivo());
        guardar.addActionListener(e -> guardarArchivo(false));
        guardarComo.addActionListener(e -> guardarArchivo(true));

        menuArchivo.add(abrir);
        menuArchivo.add(guardar);
        menuArchivo.add(guardarComo);

        // Menú Editar
        JMenu menuEditar = new JMenu("Editar");
        JMenuItem copiar = new JMenuItem("Copiar");
        JMenuItem cortar = new JMenuItem("Cortar");
        JMenuItem pegar = new JMenuItem("Pegar");
        JMenuItem buscar = new JMenuItem("Buscar");
        JMenuItem reemplazar = new JMenuItem("Reemplazar");

        copiar.addActionListener(e -> areaTexto.copy());
        cortar.addActionListener(e -> areaTexto.cut());
        pegar.addActionListener(e -> areaTexto.paste());
        buscar.addActionListener(e -> buscarTexto());
        reemplazar.addActionListener(e -> reemplazarTexto());

        menuEditar.add(copiar);
        menuEditar.add(cortar);
        menuEditar.add(pegar);
        menuEditar.add(buscar);
        menuEditar.add(reemplazar);

        barraMenu.add(menuArchivo);
        barraMenu.add(menuEditar);

        setJMenuBar(barraMenu);

        JButton procesar = new JButton("Procesar");
        procesar.addActionListener(e -> mostrarAnalisis());

        add(scroll, BorderLayout.CENTER);
        add(procesar, BorderLayout.SOUTH);
    }

    private void abrirArchivo() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Archivos de texto", "txt"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            archivoActual = chooser.getSelectedFile();
            try (BufferedReader br = new BufferedReader(new FileReader(archivoActual))) {
                areaTexto.read(br, null);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error al abrir el archivo");
            }
        }
    }

    private void guardarArchivo(boolean guardarComo) {
        if (archivoActual == null || guardarComo) {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                archivoActual = chooser.getSelectedFile();
                if (!archivoActual.getName().endsWith(".txt")) {
                    archivoActual = new File(archivoActual.getAbsolutePath() + ".txt");
                }
            } else {
                return;
            }
        }
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivoActual))) {
            bw.write(areaTexto.getText());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar el archivo");
        }
    }

    private void buscarTexto() {
        String palabra = JOptionPane.showInputDialog(this, "Ingrese palabra a buscar:");
        if (palabra != null && !palabra.isEmpty()) {
            String texto = areaTexto.getText();
            Pattern p = Pattern.compile(Pattern.quote(palabra), Pattern.CASE_INSENSITIVE);
            Matcher m = p.matcher(texto);
            int contador = 0;
            while (m.find()) contador++;
            JOptionPane.showMessageDialog(this, "Ocurrencias encontradas: " + contador);
        }
    }

    private void reemplazarTexto() {
        String buscar = JOptionPane.showInputDialog(this, "Palabra a buscar:");
        String reemplazo = JOptionPane.showInputDialog(this, "Reemplazar por:");
        if (buscar != null && reemplazo != null) {
            areaTexto.setText(areaTexto.getText().replaceAll("(?i)" + Pattern.quote(buscar), reemplazo));
        }
    }

    private void mostrarAnalisis() {
        String texto = areaTexto.getText();
        int palabras = texto.trim().isEmpty() ? 0 : texto.trim().split("\\s+").length;
        int caracteres = texto.length();
        int lineas = texto.split("\n").length;
        String traduccion = traducirMurcielago(texto);

        JFrame ventanaAnalisis = new JFrame("Resultados del Análisis");
        ventanaAnalisis.setSize(500, 400);
        ventanaAnalisis.setLocationRelativeTo(this);
        ventanaAnalisis.setLayout(new BorderLayout());

        JTextArea resultado = new JTextArea();
        resultado.setEditable(false);
        resultado.setFont(new Font("Monospaced", Font.PLAIN, 14));
        resultado.setText(
                "===== Estadísticas del Texto =====\n" +
                "Palabras: " + palabras + "\n" +
                "Caracteres: " + caracteres + "\n" +
                "Líneas: " + lineas + "\n\n" +
                "===== Traducción Clave Murciélago =====\n" +
                traduccion
        );

        JScrollPane scroll = new JScrollPane(resultado);
        ventanaAnalisis.add(scroll, BorderLayout.CENTER);

        ventanaAnalisis.setVisible(true);
    }

    private String traducirMurcielago(String texto) {
        String clave = "murcielago";
        String numeros = "0123456789";
        StringBuilder sb = new StringBuilder();
        for (char c : texto.toLowerCase().toCharArray()) {
            int index = clave.indexOf(c);
            if (index != -1) {
                sb.append(numeros.charAt(index));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AnalizadorTexto().setVisible(true));
    }
}
