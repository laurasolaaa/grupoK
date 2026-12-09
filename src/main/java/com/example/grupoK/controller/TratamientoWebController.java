package com.example.grupoK.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.grupoK.model.Tratamiento;
import com.example.grupoK.service.TratamientoService;

/**
 * Controlador web (frontend). A diferencia de TratamientoController (@RestController),
 * este @Controller devuelve páginas HTML hechas con Thymeleaf (carpeta templates).
 *
 *   GET  /web/tratamientos              -> lista de tratamientos
 *   GET  /web/tratamientos/nuevo        -> formulario vacío para crear
 *   GET  /web/tratamientos/{id}/editar  -> formulario con los datos para editar
 *   POST /web/tratamientos/guardar      -> guarda (crea o actualiza)
 *   POST /web/tratamientos/{id}/borrar  -> borra
 */
@Controller
public class TratamientoWebController {

    private final TratamientoService servicio;

    public TratamientoWebController(TratamientoService servicio) {
        this.servicio = servicio;
    }

    // Página de inicio: redirige a la lista
    @GetMapping("/")
    public String inicio() {
        return "redirect:/web/tratamientos";
    }

    // LEER: lista de todos los tratamientos
    @GetMapping("/web/tratamientos")
    public String listar(Model model) {
        model.addAttribute("tratamientos", servicio.obtenerTodos());
        return "tratamientos/lista"; // templates/tratamientos/lista.html
    }

    // CREAR: muestra el formulario vacío
    @GetMapping("/web/tratamientos/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("tratamiento", new Tratamiento());
        model.addAttribute("titulo", "Nuevo tratamiento");
        return "tratamientos/formulario"; // templates/tratamientos/formulario.html
    }

    // ACTUALIZAR: muestra el formulario con los datos del tratamiento
    @GetMapping("/web/tratamientos/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("tratamiento", servicio.obtenerPorId(id));
        model.addAttribute("titulo", "Editar tratamiento");
        return "tratamientos/formulario";
    }

    // CREAR o ACTUALIZAR: recibe los datos del formulario
    @PostMapping("/web/tratamientos/guardar")
    public String guardar(@ModelAttribute("tratamiento") Tratamiento tratamiento, BindingResult resultado,
            Model model, RedirectAttributes redirect) {

        String titulo = (tratamiento.getId() == null) ? "Nuevo tratamiento" : "Editar tratamiento";

        // Datos con formato incorrecto (por ejemplo, letras en el stock)
        if (resultado.hasErrors()) {
            model.addAttribute("titulo", titulo);
            model.addAttribute("error", "Revisa los datos: hay algún campo con un formato incorrecto.");
            return "tratamientos/formulario";
        }

        try {
            if (tratamiento.getId() == null) {
                servicio.crear(tratamiento);
                redirect.addFlashAttribute("mensaje", "Tratamiento creado correctamente.");
            } else {
                servicio.actualizar(tratamiento.getId(), tratamiento);
                redirect.addFlashAttribute("mensaje", "Tratamiento actualizado correctamente.");
            }
        } catch (ResponseStatusException e) {
            // Errores de la lógica de negocio del servicio (medicamento vacío, stock negativo...)
            model.addAttribute("titulo", titulo);
            model.addAttribute("error", e.getReason());
            return "tratamientos/formulario";
        }

        return "redirect:/web/tratamientos";
    }

    // BORRAR
    @PostMapping("/web/tratamientos/{id}/borrar")
    public String borrar(@PathVariable Long id, RedirectAttributes redirect) {
        servicio.borrar(id);
        redirect.addFlashAttribute("mensaje", "Tratamiento borrado correctamente.");
        return "redirect:/web/tratamientos";
    }
}
