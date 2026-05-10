package com.fedemax.flasheando.views;

import com.fedemax.flasheando.entity.Mazo;
import com.fedemax.flasheando.entity.Usuario;
import com.fedemax.flasheando.repository.MazoRepository;
import com.fedemax.flasheando.repository.UsuarioRepository;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.Binder;
import org.springframework.security.core.context.SecurityContextHolder;

public class MazoDialog extends Dialog {

    private final TextField nombre = new TextField("Nombre del Mazo");
    private final TextArea descripcion = new TextArea("Descripción");
    
    private final Binder<Mazo> binder = new Binder<>(Mazo.class);
    
    private final MazoRepository mazoRepository;
    private final UsuarioRepository usuarioRepository;
    private final Runnable onSaveCallback;

    public MazoDialog(MazoRepository mazoRepository, UsuarioRepository usuarioRepository, Runnable onSaveCallback) {
        this.mazoRepository = mazoRepository;
        this.usuarioRepository = usuarioRepository;
        this.onSaveCallback = onSaveCallback;

        setHeaderTitle("Crear Nuevo Mazo");
        
        FormLayout formLayout = new FormLayout();
        nombre.setRequiredIndicatorVisible(true);
        descripcion.setPlaceholder("Escribe un breve detalle de lo que estudiarás aquí...");
        formLayout.add(nombre, descripcion);
        
        binder.forField(nombre).asRequired("El nombre es obligatorio").bind(Mazo::getNombre, Mazo::setNombre);
        binder.forField(descripcion).bind(Mazo::getDescripcion, Mazo::setDescripcion);
        
        Button saveButton = new Button("Guardar", e -> save());
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        
        Button cancelButton = new Button("Cancelar", e -> close());
        
        getFooter().add(new HorizontalLayout(cancelButton, saveButton));
        add(formLayout);
        
        binder.setBean(new Mazo());
    }

    private void save() {
        if (binder.validate().isOk()) {
            Mazo mazo = binder.getBean();
            
            // Obtener el usuario autenticado (En MVP InMemory es "admin")
            String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
            
            // Nos aseguramos de que exista en la DB real para evitar ConstraintViolation
            Usuario usuario = usuarioRepository.findByUsername(currentUsername).orElseGet(() -> {
                Usuario nuevo = new Usuario();
                nuevo.setUsername(currentUsername);
                nuevo.setEmail(currentUsername + "@flasheando.local");
                nuevo.setPassword("placeholder"); 
                return usuarioRepository.save(nuevo);
            });
            
            mazo.setUsuario(usuario);
            mazoRepository.save(mazo);
            
            Notification notification = Notification.show("¡Mazo creado con éxito!");
            notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            notification.setPosition(Notification.Position.TOP_CENTER);
            
            onSaveCallback.run(); // Refrescar lista
            close();
        }
    }
}
