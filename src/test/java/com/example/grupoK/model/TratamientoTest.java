package com.example.grupoK.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de la entidad Tratamiento.
 * Patrón de nombres: metodo_situacion_resultadoEsperado.
 * Todas las pruebas siguen el patrón AAA (Arrange, Act, Assert).
 */
public class TratamientoTest {

    private Tratamiento tratamiento;

    @BeforeEach
    public void setUp() {
        tratamiento = new Tratamiento();
    }

    @Test
    @DisplayName("El constructor vacío crea un tratamiento sin datos y con stock 0")
    public void constructorVacio_sinDatos_camposPorDefecto() {
        // Arrange
        Tratamiento nuevo;

        // Act
        nuevo = new Tratamiento();

        // Assert
        assertNull(nuevo.getId());
        assertNull(nuevo.getMedicamento());
        assertNull(nuevo.getDosis());
        assertNull(nuevo.getFechaInicio());
        assertEquals(0, nuevo.getStock());
    }

    @Test
    @DisplayName("El constructor con parámetros guarda todos los datos del tratamiento")
    public void constructorConParametros_datosCorrectos_camposAsignados() {
        // Arrange
        LocalDate inicio = LocalDate.of(2026, 11, 1);
        LocalDate fin = LocalDate.of(2026, 12, 1);

        // Act
        Tratamiento nuevo = new Tratamiento("Omeprazol", "20 mg", "1 vez al dia", "08:00", inicio, fin, 25);

        // Assert
        assertEquals("Omeprazol", nuevo.getMedicamento());
        assertEquals("20 mg", nuevo.getDosis());
        assertEquals("1 vez al dia", nuevo.getFrecuencia());
        assertEquals("08:00", nuevo.getHorario());
        assertEquals(inicio, nuevo.getFechaInicio());
        assertEquals(fin, nuevo.getFechaFin());
        assertEquals(25, nuevo.getStock());
    }

    @Test
    @DisplayName("El id se guarda y se obtiene correctamente")
    public void getId_idAsignado_devuelveId() {
        // Arrange
        Long id = 1L;
        tratamiento.setId(id);

        // Act
        Long idObtenido = tratamiento.getId();

        // Assert
        assertEquals(id, idObtenido);
    }

    @Test
    @DisplayName("El medicamento se guarda y se obtiene correctamente")
    public void getMedicamento_medicamentoAsignado_devuelveMedicamento() {
        // Arrange
        tratamiento.setMedicamento("Paracetamol");

        // Act
        String medicamento = tratamiento.getMedicamento();

        // Assert
        assertEquals("Paracetamol", medicamento);
    }

    @Test
    @DisplayName("La dosis se guarda y se obtiene correctamente")
    public void getDosis_dosisAsignada_devuelveDosis() {
        // Arrange
        tratamiento.setDosis("1 g");

        // Act
        String dosis = tratamiento.getDosis();

        // Assert
        assertEquals("1 g", dosis);
    }

    @Test
    @DisplayName("La frecuencia se guarda y se obtiene correctamente")
    public void getFrecuencia_frecuenciaAsignada_devuelveFrecuencia() {
        // Arrange
        tratamiento.setFrecuencia("Cada 8 horas");

        // Act
        String frecuencia = tratamiento.getFrecuencia();

        // Assert
        assertEquals("Cada 8 horas", frecuencia);
    }

    @Test
    @DisplayName("El horario se guarda y se obtiene correctamente")
    public void getHorario_horarioAsignado_devuelveHorario() {
        // Arrange
        tratamiento.setHorario("08:00, 16:00, 00:00");

        // Act
        String horario = tratamiento.getHorario();

        // Assert
        assertEquals("08:00, 16:00, 00:00", horario);
    }

    @Test
    @DisplayName("La fecha de inicio se guarda y se obtiene correctamente")
    public void getFechaInicio_fechaAsignada_devuelveFecha() {
        // Arrange
        LocalDate inicio = LocalDate.of(2026, 11, 15);
        tratamiento.setFechaInicio(inicio);

        // Act
        LocalDate fechaObtenida = tratamiento.getFechaInicio();

        // Assert
        assertEquals(inicio, fechaObtenida);
    }

    @Test
    @DisplayName("La fecha de fin se guarda y se obtiene correctamente")
    public void getFechaFin_fechaAsignada_devuelveFecha() {
        // Arrange
        LocalDate fin = LocalDate.of(2026, 11, 25);
        tratamiento.setFechaFin(fin);

        // Act
        LocalDate fechaObtenida = tratamiento.getFechaFin();

        // Assert
        assertEquals(fin, fechaObtenida);
    }

    @Test
    @DisplayName("El stock se guarda y se obtiene correctamente")
    public void getStock_stockAsignado_devuelveStock() {
        // Arrange
        tratamiento.setStock(12);

        // Act
        int stock = tratamiento.getStock();

        // Assert
        assertEquals(12, stock);
    }
}
