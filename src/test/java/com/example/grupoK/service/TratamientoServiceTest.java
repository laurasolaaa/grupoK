package com.example.grupoK.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.grupoK.model.Tratamiento;
import com.example.grupoK.repository.TratamientoRepository;

/**
 * Pruebas unitarias del servicio TratamientoService.
 * El repositorio (JpaRepository) se sustituye por un mock de Mockito,
 * así que estas pruebas no usan la base de datos.
 * Patrón de nombres: metodo_situacion_resultadoEsperado.
 * Todas las pruebas siguen el patrón AAA (Arrange, Act, Assert).
 */
@ExtendWith(MockitoExtension.class)
public class TratamientoServiceTest {

    @Mock
    private TratamientoRepository repositorio;

    @InjectMocks
    private TratamientoService servicio;

    // Crea un tratamiento con datos correctos para usar en las pruebas
    private Tratamiento tratamientoValido() {
        return new Tratamiento("Omeprazol", "20 mg", "1 vez al dia", "08:00",
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 12, 1), 25);
    }

    // ---------------------------------------------------------------- obtenerTodos

    @Test
    @DisplayName("obtenerTodos devuelve una lista vacía si no hay tratamientos")
    public void obtenerTodos_sinTratamientos_listaVacia() {
        // Arrange
        when(repositorio.findAll()).thenReturn(List.of());

        // Act
        List<Tratamiento> resultado = servicio.obtenerTodos();

        // Assert
        assertEquals(0, resultado.size());
        verify(repositorio).findAll();
    }

    @Test
    @DisplayName("obtenerTodos devuelve todos los tratamientos guardados")
    public void obtenerTodos_variosTratamientos_listaConTodos() {
        // Arrange
        Tratamiento t1 = tratamientoValido();
        Tratamiento t2 = tratamientoValido();
        when(repositorio.findAll()).thenReturn(Arrays.asList(t1, t2));

        // Act
        List<Tratamiento> resultado = servicio.obtenerTodos();

        // Assert
        assertEquals(2, resultado.size());
        verify(repositorio).findAll();
    }

    // ---------------------------------------------------------------- obtenerPorId

    @Test
    @DisplayName("obtenerPorId devuelve el tratamiento si existe")
    public void obtenerPorId_tratamientoExistente_devuelveTratamiento() {
        // Arrange
        Tratamiento tratamiento = tratamientoValido();
        tratamiento.setId(1L);
        when(repositorio.findById(1L)).thenReturn(Optional.of(tratamiento));

        // Act
        Tratamiento resultado = servicio.obtenerPorId(1L);

        // Assert
        assertEquals(tratamiento, resultado);
        verify(repositorio).findById(1L);
    }

    @Test
    @DisplayName("obtenerPorId lanza un error 404 si el tratamiento no existe")
    public void obtenerPorId_tratamientoNoExistente_lanzaNotFound() {
        // Arrange
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        // Act
        ResponseStatusException excepcion = assertThrows(ResponseStatusException.class,
                () -> servicio.obtenerPorId(99L));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, excepcion.getStatusCode());
        verify(repositorio).findById(99L);
    }

    // ---------------------------------------------------------------- crear

    @Test
    @DisplayName("crear guarda un tratamiento con datos correctos")
    public void crear_datosCorrectos_tratamientoGuardado() {
        // Arrange
        Tratamiento tratamiento = tratamientoValido();
        when(repositorio.save(tratamiento)).thenReturn(tratamiento);

        // Act
        Tratamiento resultado = servicio.crear(tratamiento);

        // Assert
        assertEquals(tratamiento, resultado);
        verify(repositorio).save(tratamiento);
    }

    @Test
    @DisplayName("crear ignora el id recibido para que lo genere la base de datos")
    public void crear_conIdRecibido_idSePoneANull() {
        // Arrange
        Tratamiento tratamiento = tratamientoValido();
        tratamiento.setId(50L);
        when(repositorio.save(tratamiento)).thenReturn(tratamiento);

        // Act
        servicio.crear(tratamiento);

        // Assert
        assertNull(tratamiento.getId());
        verify(repositorio).save(tratamiento);
    }

    @Test
    @DisplayName("crear guarda un tratamiento sin fechas, porque las fechas no son obligatorias")
    public void crear_sinFechas_tratamientoGuardado() {
        // Arrange
        Tratamiento tratamiento = tratamientoValido();
        tratamiento.setFechaInicio(null);
        tratamiento.setFechaFin(null);
        when(repositorio.save(tratamiento)).thenReturn(tratamiento);

        // Act
        Tratamiento resultado = servicio.crear(tratamiento);

        // Assert
        assertEquals(tratamiento, resultado);
        verify(repositorio).save(tratamiento);
    }

    @Test
    @DisplayName("crear lanza un error 400 si el medicamento es null")
    public void crear_medicamentoNull_lanzaBadRequest() {
        // Arrange
        Tratamiento tratamiento = tratamientoValido();
        tratamiento.setMedicamento(null);

        // Act
        ResponseStatusException excepcion = assertThrows(ResponseStatusException.class,
                () -> servicio.crear(tratamiento));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, excepcion.getStatusCode());
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("crear lanza un error 400 si el medicamento está vacío")
    public void crear_medicamentoVacio_lanzaBadRequest() {
        // Arrange
        Tratamiento tratamiento = tratamientoValido();
        tratamiento.setMedicamento("   ");

        // Act
        ResponseStatusException excepcion = assertThrows(ResponseStatusException.class,
                () -> servicio.crear(tratamiento));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, excepcion.getStatusCode());
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("crear lanza un error 400 si la dosis es null")
    public void crear_dosisNull_lanzaBadRequest() {
        // Arrange
        Tratamiento tratamiento = tratamientoValido();
        tratamiento.setDosis(null);

        // Act
        ResponseStatusException excepcion = assertThrows(ResponseStatusException.class,
                () -> servicio.crear(tratamiento));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, excepcion.getStatusCode());
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("crear lanza un error 400 si la dosis está vacía")
    public void crear_dosisVacia_lanzaBadRequest() {
        // Arrange
        Tratamiento tratamiento = tratamientoValido();
        tratamiento.setDosis("");

        // Act
        ResponseStatusException excepcion = assertThrows(ResponseStatusException.class,
                () -> servicio.crear(tratamiento));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, excepcion.getStatusCode());
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("crear lanza un error 400 si el stock es negativo")
    public void crear_stockNegativo_lanzaBadRequest() {
        // Arrange
        Tratamiento tratamiento = tratamientoValido();
        tratamiento.setStock(-1);

        // Act
        ResponseStatusException excepcion = assertThrows(ResponseStatusException.class,
                () -> servicio.crear(tratamiento));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, excepcion.getStatusCode());
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("crear lanza un error 400 si la fecha de fin es anterior a la de inicio")
    public void crear_fechaFinAnteriorAInicio_lanzaBadRequest() {
        // Arrange
        Tratamiento tratamiento = tratamientoValido();
        tratamiento.setFechaInicio(LocalDate.of(2026, 12, 20));
        tratamiento.setFechaFin(LocalDate.of(2026, 12, 10));

        // Act
        ResponseStatusException excepcion = assertThrows(ResponseStatusException.class,
                () -> servicio.crear(tratamiento));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, excepcion.getStatusCode());
        verify(repositorio, never()).save(any());
    }

    // ---------------------------------------------------------------- actualizar

    @Test
    @DisplayName("actualizar cambia los datos de un tratamiento existente")
    public void actualizar_tratamientoExistente_datosActualizados() {
        // Arrange
        Tratamiento existente = tratamientoValido();
        existente.setId(1L);
        Tratamiento nuevosDatos = new Tratamiento("Omeprazol", "40 mg", "2 veces al dia", "08:00, 20:00",
                LocalDate.of(2026, 11, 1), LocalDate.of(2027, 1, 1), 30);
        when(repositorio.findById(1L)).thenReturn(Optional.of(existente));
        when(repositorio.save(existente)).thenReturn(existente);

        // Act
        Tratamiento resultado = servicio.actualizar(1L, nuevosDatos);

        // Assert
        assertEquals("40 mg", resultado.getDosis());
        assertEquals("2 veces al dia", resultado.getFrecuencia());
        assertEquals("08:00, 20:00", resultado.getHorario());
        assertEquals(LocalDate.of(2027, 1, 1), resultado.getFechaFin());
        assertEquals(30, resultado.getStock());
        verify(repositorio).save(existente);
    }

    @Test
    @DisplayName("actualizar lanza un error 404 si el tratamiento no existe")
    public void actualizar_tratamientoNoExistente_lanzaNotFound() {
        // Arrange
        Tratamiento nuevosDatos = tratamientoValido();
        when(repositorio.findById(99L)).thenReturn(Optional.empty());

        // Act
        ResponseStatusException excepcion = assertThrows(ResponseStatusException.class,
                () -> servicio.actualizar(99L, nuevosDatos));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, excepcion.getStatusCode());
        verify(repositorio, never()).save(any());
    }

    @Test
    @DisplayName("actualizar lanza un error 400 si los nuevos datos no son válidos")
    public void actualizar_datosIncorrectos_lanzaBadRequest() {
        // Arrange
        Tratamiento existente = tratamientoValido();
        existente.setId(1L);
        Tratamiento nuevosDatos = tratamientoValido();
        nuevosDatos.setStock(-5);
        when(repositorio.findById(1L)).thenReturn(Optional.of(existente));

        // Act
        ResponseStatusException excepcion = assertThrows(ResponseStatusException.class,
                () -> servicio.actualizar(1L, nuevosDatos));

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, excepcion.getStatusCode());
        assertEquals(25, existente.getStock()); // el tratamiento guardado no cambia
        verify(repositorio, never()).save(any());
    }

    // ---------------------------------------------------------------- borrar

    @Test
    @DisplayName("borrar elimina un tratamiento existente")
    public void borrar_tratamientoExistente_tratamientoBorrado() {
        // Arrange
        when(repositorio.existsById(1L)).thenReturn(true);

        // Act
        servicio.borrar(1L);

        // Assert
        verify(repositorio).existsById(1L);
        verify(repositorio).deleteById(1L);
    }

    @Test
    @DisplayName("borrar lanza un error 404 si el tratamiento no existe")
    public void borrar_tratamientoNoExistente_lanzaNotFound() {
        // Arrange
        when(repositorio.existsById(99L)).thenReturn(false);

        // Act
        ResponseStatusException excepcion = assertThrows(ResponseStatusException.class,
                () -> servicio.borrar(99L));

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, excepcion.getStatusCode());
        verify(repositorio, never()).deleteById(any());
    }
}
