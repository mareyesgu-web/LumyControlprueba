package interfaz;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import modelo.Anamnesis;
import modelo.ConsultaGeneral;
import modelo.ExamenClinico;
import modelo.HistoriaClinica;
import modelo.Mascota;
import servicio.Clinica;
import excepciones.ClinicaException;

/**
 * Nueva consulta — Fase 1: anamnesis, examen clínico, diagnóstico y tratamiento.
 * La interfaz recoge los datos, crea los objetos de modelo y delega el registro
 * en {@link Clinica}. Las validaciones (fechas, temperatura, peso, frecuencias)
 * viven en los constructores del modelo; las alertas las decide el modelo.
 * Los servicios, productos y la generación/pago del recibo se añadirán en una
 * fase posterior.
 */
public class PanelNuevaConsulta extends JPanel {
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final String SIN_ALTERACIONES = "Sin alteraciones";

    private final Clinica clinica;

    private JTextField campoBuscar;
    private JButton botonBuscar;
    private JLabel etiquetaPaciente;
    private Mascota mascotaActual;

    // Datos generales
    private JTextField campoFechaHora;
    private JTextField campoVeterinario;

    // Anamnesis
    private JTextField campoMotivo;
    private JTextField campoAlimento;
    private JTextField campoRacion;
    private JTextField campoHeces;
    private JTextField campoOrina;
    private JTextField campoVacunacion;
    private JTextField campoDesparasitacion;

    // Examen clínico
    private JTextField campoTemperatura;
    private JTextField campoPeso;
    private JTextField campoFC;
    private JTextField campoFR;
    private JTextField campoActitud;
    private JCheckBox checkPorSistemas;
    private JTextField[] camposSistemas;
    private JPanel panelSistemas;

    // Diagnóstico
    private JTextField campoDiagnostico;
    private JTextField campoTratamiento;

    private JButton botonGuardar;

    private static final String[] NOMBRES_SISTEMAS = {
            "Órganos de los sentidos", "Ganglios linfáticos", "Sistema respiratorio",
            "Sistema cardiovascular", "Sistema musculoesquelético", "Sistema digestivo",
            "Sistema neurológico", "Piel y pelaje", "Sistema reproductivo", "Sistema urinario"
    };

    public PanelNuevaConsulta(Clinica clinica) {
        this.clinica = clinica;
        setLayout(new BorderLayout(0, 14));
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(24, 28, 24, 28));
        add(PanelInicio.encabezado("Nueva consulta", "Registra la anamnesis, el examen clínico y el diagnóstico"), BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(0, 12));
        centro.setOpaque(false);

        // Buscar paciente
        campoBuscar = PanelInicio.campo();
        botonBuscar = PanelInicio.boton("Buscar");
        etiquetaPaciente = new JLabel("Paciente: (ninguno seleccionado)");
        etiquetaPaciente.setFont(Estilo.NEGRITA);
        etiquetaPaciente.setForeground(Estilo.TEXTO);
        JPanel buscar = Estilo.tarjeta(new BorderLayout(10, 8));
        buscar.add(new JLabel("Buscar por microchip o nombre"), BorderLayout.WEST);
        buscar.add(campoBuscar, BorderLayout.CENTER);
        buscar.add(botonBuscar, BorderLayout.EAST);
        buscar.add(etiquetaPaciente, BorderLayout.SOUTH);
        centro.add(buscar, BorderLayout.NORTH);

        JPanel columnas = new JPanel(new GridLayout(1, 2, 14, 0));
        columnas.setOpaque(false);
        columnas.add(construirColumnaDatos());
        columnas.add(construirColumnaExamen());
        centro.add(new JScrollPane(columnas), BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pie.setOpaque(false);
        JButton futuro = PanelInicio.boton("Agregar servicio o producto");
        futuro.setEnabled(false);
        futuro.setToolTipText("Disponible en la siguiente fase");
        botonGuardar = PanelInicio.boton("Guardar consulta");
        pie.add(futuro);
        pie.add(botonGuardar);
        centro.add(pie, BorderLayout.SOUTH);

        add(centro, BorderLayout.CENTER);

        botonBuscar.addActionListener(e -> buscarPaciente());
        campoBuscar.addActionListener(e -> buscarPaciente());
        botonGuardar.addActionListener(e -> guardarConsulta());
    }

    private JPanel construirColumnaDatos() {
        campoFechaHora = PanelInicio.campo();
        campoFechaHora.setText(LocalDateTime.now().format(FORMATO));
        campoVeterinario = PanelInicio.campo();
        campoMotivo = PanelInicio.campo();
        campoAlimento = PanelInicio.campo();
        campoRacion = PanelInicio.campo();
        campoHeces = PanelInicio.campo();
        campoHeces.setText("Normales");
        campoOrina = PanelInicio.campo();
        campoOrina.setText("Normal");
        campoVacunacion = PanelInicio.campo();
        campoDesparasitacion = PanelInicio.campo();
        campoDiagnostico = PanelInicio.campo();
        campoTratamiento = PanelInicio.campo();

        JPanel campos = new JPanel(new GridLayout(0, 2, 8, 8));
        campos.setBackground(Color.WHITE);
        fila(campos, "Fecha y hora (aaaa-mm-dd HH:mm)", campoFechaHora);
        fila(campos, "Veterinario", campoVeterinario);
        fila(campos, "Motivo de consulta", campoMotivo);
        fila(campos, "Tipo de alimento", campoAlimento);
        fila(campos, "Ración", campoRacion);
        fila(campos, "Heces", campoHeces);
        fila(campos, "Orina", campoOrina);
        fila(campos, "Última vacunación (aaaa-mm-dd, opcional)", campoVacunacion);
        fila(campos, "Última desparasitación (aaaa-mm-dd, opcional)", campoDesparasitacion);
        fila(campos, "Diagnóstico", campoDiagnostico);
        fila(campos, "Tratamiento", campoTratamiento);

        JPanel tarjeta = Estilo.tarjeta(new BorderLayout(0, 10));
        tarjeta.add(Estilo.subtitulo("Datos de la consulta y anamnesis"), BorderLayout.NORTH);
        tarjeta.add(campos, BorderLayout.CENTER);
        return tarjeta;
    }

    private JPanel construirColumnaExamen() {
        campoTemperatura = PanelInicio.campo();
        campoPeso = PanelInicio.campo();
        campoFC = PanelInicio.campo();
        campoFR = PanelInicio.campo();
        campoActitud = PanelInicio.campo();
        campoActitud.setText("Alerta");

        JPanel constantes = new JPanel(new GridLayout(0, 2, 8, 8));
        constantes.setBackground(Color.WHITE);
        fila(constantes, "Temperatura (°C)", campoTemperatura);
        fila(constantes, "Peso (kg)", campoPeso);
        fila(constantes, "Frecuencia cardíaca (lpm)", campoFC);
        fila(constantes, "Frecuencia respiratoria (rpm)", campoFR);
        fila(constantes, "Actitud", campoActitud);

        checkPorSistemas = new JCheckBox("Registrar examen por sistemas (si no, todo queda \"Sin alteraciones\")");
        checkPorSistemas.setBackground(Color.WHITE);

        camposSistemas = new JTextField[NOMBRES_SISTEMAS.length];
        panelSistemas = new JPanel(new GridLayout(0, 2, 8, 8));
        panelSistemas.setBackground(Color.WHITE);
        for (int i = 0; i < NOMBRES_SISTEMAS.length; i++) {
            camposSistemas[i] = PanelInicio.campo();
            camposSistemas[i].setText(SIN_ALTERACIONES);
            camposSistemas[i].setEnabled(false);
            fila(panelSistemas, NOMBRES_SISTEMAS[i], camposSistemas[i]);
        }
        checkPorSistemas.addActionListener(e -> {
            boolean on = checkPorSistemas.isSelected();
            for (JTextField c : camposSistemas) {
                c.setEnabled(on);
            }
        });

        JPanel cuerpo = new JPanel(new BorderLayout(0, 8));
        cuerpo.setBackground(Color.WHITE);
        cuerpo.add(constantes, BorderLayout.NORTH);
        JPanel sur = new JPanel(new BorderLayout(0, 6));
        sur.setBackground(Color.WHITE);
        sur.add(checkPorSistemas, BorderLayout.NORTH);
        sur.add(panelSistemas, BorderLayout.CENTER);
        cuerpo.add(sur, BorderLayout.CENTER);

        JPanel tarjeta = Estilo.tarjeta(new BorderLayout(0, 10));
        tarjeta.add(Estilo.subtitulo("Examen clínico"), BorderLayout.NORTH);
        tarjeta.add(new JScrollPane(cuerpo), BorderLayout.CENTER);
        return tarjeta;
    }

    private void fila(JPanel contenedor, String etiqueta, JComponent campo) {
        contenedor.add(new JLabel(etiqueta));
        contenedor.add(campo);
    }

    /** Listener: busca la mascota mediante la clínica y la fija como paciente. */
    private void buscarPaciente() {
        String dato = campoBuscar.getText().trim();
        if (dato.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escribe el microchip o nombre de la mascota.",
                    "Falta el dato", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Mascota m = clinica.buscarMascota(dato);
        if (m == null) {
            ArrayList<Mascota> coincidencias = clinica.buscarMascotasParcial(dato);
            if (coincidencias.isEmpty()) {
                mascotaActual = null;
                etiquetaPaciente.setText("Paciente: (no encontrado)");
                JOptionPane.showMessageDialog(this, "No se encontró ninguna mascota con ese dato.",
                        "Sin resultados", JOptionPane.WARNING_MESSAGE);
                return;
            } else if (coincidencias.size() == 1) {
                m = coincidencias.get(0);
            } else {
                String[] etiquetas = new String[coincidencias.size()];
                for (int i = 0; i < coincidencias.size(); i++) {
                    Mascota c = coincidencias.get(i);
                    etiquetas[i] = c.getNombre() + " (microchip: "
                            + (c.getMicrochip() == null || c.getMicrochip().isEmpty() ? "—" : c.getMicrochip()) + ")";
                }
                String elegida = (String) JOptionPane.showInputDialog(this,
                        "Hay varias coincidencias. Elige una:", "Seleccionar mascota",
                        JOptionPane.QUESTION_MESSAGE, null, etiquetas, etiquetas[0]);
                if (elegida == null) {
                    return;
                }
                m = coincidencias.get(java.util.Arrays.asList(etiquetas).indexOf(elegida));
            }
        }
        mascotaActual = m;
        etiquetaPaciente.setText("Paciente: " + m.getNombre()
                + " (" + m.getEspecie() + ", tutor: " + m.getTutor().getNombre() + ")");
        if (campoAlimento.getText().trim().isEmpty()) {
            campoAlimento.setText(m.getAlimentacion());
        }
    }

    /**
     * Listener: arma anamnesis, examen y consulta a partir del formulario y los
     * registra mediante la clínica. Solo recoge y convierte datos; las reglas
     * de validación y las alertas las resuelven el modelo y el servicio.
     */
    private void guardarConsulta() {
        if (mascotaActual == null) {
            JOptionPane.showMessageDialog(this, "Primero busca y selecciona un paciente.",
                    "Falta el paciente", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            LocalDateTime fechaHora = LocalDateTime.parse(campoFechaHora.getText().trim(), FORMATO);

            Anamnesis anamnesis = new Anamnesis(
                    campoMotivo.getText().trim(),
                    campoAlimento.getText().trim(),
                    campoRacion.getText().trim(),
                    campoHeces.getText().trim(),
                    campoOrina.getText().trim(),
                    vacioANull(campoVacunacion.getText().trim()),
                    vacioANull(campoDesparasitacion.getText().trim()));

            double temperatura = Double.parseDouble(campoTemperatura.getText().trim().replace(',', '.'));
            double peso = Double.parseDouble(campoPeso.getText().trim().replace(',', '.'));
            int fc = Integer.parseInt(campoFC.getText().trim());
            int fr = Integer.parseInt(campoFR.getText().trim());
            String[] s = new String[NOMBRES_SISTEMAS.length];
            for (int i = 0; i < s.length; i++) {
                String v = checkPorSistemas.isSelected() ? camposSistemas[i].getText().trim() : SIN_ALTERACIONES;
                s[i] = v.isEmpty() ? SIN_ALTERACIONES : v;
            }
            ExamenClinico examen = new ExamenClinico(temperatura, peso, fc, fr, campoActitud.getText().trim(),
                    s[0], s[1], s[2], s[3], s[4], s[5], s[6], s[7], s[8], s[9]);

            String numero = clinica.siguienteNumeroConsulta();
            ConsultaGeneral consulta = new ConsultaGeneral(numero, fechaHora,
                    campoVeterinario.getText().trim(), anamnesis, examen,
                    campoDiagnostico.getText().trim(), campoTratamiento.getText().trim());

            clinica.registrarConsulta(consulta);
            HistoriaClinica historia = clinica.getHistoria(mascotaActual);
            historia.agregarConsulta(consulta);
            mascotaActual.setPeso(examen.getPeso());

            JOptionPane.showMessageDialog(this,
                    "Consulta " + numero + " registrada para " + mascotaActual.getNombre() + "."
                            + construirAvisos(consulta, anamnesis),
                    "Consulta guardada", JOptionPane.INFORMATION_MESSAGE);
            limpiarConsulta();
        } catch (java.time.format.DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    "La fecha y hora deben tener el formato aaaa-mm-dd HH:mm.",
                    "Dato inválido", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Revisa los campos numéricos (temperatura, peso, FC y FR).",
                    "Dato inválido", JOptionPane.ERROR_MESSAGE);
        } catch (ClinicaException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "No se pudo registrar la consulta", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Las condiciones de alerta las evalúa el modelo; aquí solo se listan. */
    private String construirAvisos(ConsultaGeneral consulta, Anamnesis anamnesis) {
        StringBuilder sb = new StringBuilder();
        if (consulta.hayAlerta(mascotaActual.getEspecie())) {
            sb.append("\n⚠ Fiebre o constantes vitales fuera de rango.");
        }
        if (anamnesis.requiereVacunacion()) {
            sb.append("\n⚠ El paciente requiere vacunación.");
        }
        if (anamnesis.requiereDesparacitacion()) {
            sb.append("\n⚠ El paciente requiere desparasitación.");
        }
        if (consulta.esNocturno()) {
            sb.append("\nℹ Horario nocturno: se aplicará recargo del 20% a los servicios.");
        }
        return sb.toString();
    }

    private String vacioANull(String s) {
        return s.isEmpty() ? null : s;
    }

    private void limpiarConsulta() {
        mascotaActual = null;
        etiquetaPaciente.setText("Paciente: (ninguno seleccionado)");
        campoBuscar.setText("");
        campoFechaHora.setText(LocalDateTime.now().format(FORMATO));
        campoVeterinario.setText("");
        campoMotivo.setText("");
        campoAlimento.setText("");
        campoRacion.setText("");
        campoHeces.setText("Normales");
        campoOrina.setText("Normal");
        campoVacunacion.setText("");
        campoDesparasitacion.setText("");
        campoDiagnostico.setText("");
        campoTratamiento.setText("");
        campoTemperatura.setText("");
        campoPeso.setText("");
        campoFC.setText("");
        campoFR.setText("");
        campoActitud.setText("Alerta");
        checkPorSistemas.setSelected(false);
        for (JTextField c : camposSistemas) {
            c.setText(SIN_ALTERACIONES);
            c.setEnabled(false);
        }
    }
}
