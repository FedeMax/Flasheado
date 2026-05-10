package com.fedemax.flasheando.views;

import com.fedemax.flasheando.entity.Mazo;
import com.fedemax.flasheando.repository.MazoRepository;
import com.fedemax.flasheando.repository.UsuarioRepository;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import java.util.List;

@Route(value = "", layout = MainLayout.class)
@PermitAll
public class DashboardView extends VerticalLayout {

    private final MazoRepository mazoRepository;
    private final UsuarioRepository usuarioRepository;
    private final HorizontalLayout cardsContainer = new HorizontalLayout();

    public DashboardView(MazoRepository mazoRepository, UsuarioRepository usuarioRepository) {
        this.mazoRepository = mazoRepository;
        this.usuarioRepository = usuarioRepository;
        
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        
        // Estilo de fondo principal dinámico
        getStyle().set("background-color", "#f4f6f8");

        H2 title = new H2("Mis Mazos de Estudio");
        title.getStyle().set("color", "#2c3e50");
        title.getStyle().set("font-weight", "800");

        Button createBtn = new Button("Crear Mazo", VaadinIcon.PLUS.create());
        createBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        createBtn.getStyle().set("border-radius", "8px");
        createBtn.getStyle().set("box-shadow", "0 4px 14px 0 rgba(0,118,255,0.39)");
        createBtn.addClickListener(e -> {
            MazoDialog dialog = new MazoDialog(mazoRepository, usuarioRepository, this::refreshList);
            dialog.open();
        });

        HorizontalLayout header = new HorizontalLayout(title, createBtn);
        header.setWidthFull();
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);
        header.setDefaultVerticalComponentAlignment(Alignment.CENTER);

        add(header);

        cardsContainer.setWidthFull();
        cardsContainer.getStyle().set("flex-wrap", "wrap");
        cardsContainer.getStyle().set("gap", "20px");
        cardsContainer.getStyle().set("padding-top", "20px");
        
        add(cardsContainer);
        refreshList();
    }
    
    private void refreshList() {
        cardsContainer.removeAll();
        List<Mazo> mazos = mazoRepository.findAll();
        
        if (mazos.isEmpty()) {
            VerticalLayout emptyState = new VerticalLayout();
            emptyState.setDefaultHorizontalComponentAlignment(Alignment.CENTER);
            emptyState.setJustifyContentMode(JustifyContentMode.CENTER);
            emptyState.setHeight("300px");
            emptyState.setWidthFull();
            
            Paragraph emptyText = new Paragraph("Aún no tienes mazos. ¡Crea uno nuevo para empezar a aprender!");
            emptyText.getStyle().set("color", "#7f8c8d");
            emptyText.getStyle().set("font-size", "1.1rem");
            
            emptyState.add(VaadinIcon.PACKAGE.create(), emptyText);
            cardsContainer.add(emptyState);
        } else {
            for (Mazo mazo : mazos) {
                cardsContainer.add(createCard(mazo));
            }
        }
    }

    private VerticalLayout createCard(Mazo mazo) {
        VerticalLayout card = new VerticalLayout();
        // Estilos modernos de tarjeta
        card.getStyle().set("background", "linear-gradient(135deg, #667eea 0%, #764ba2 100%)");
        card.getStyle().set("border-radius", "16px");
        card.getStyle().set("padding", "24px");
        card.getStyle().set("box-shadow", "0 10px 20px rgba(0,0,0,0.15)");
        card.getStyle().set("color", "white");
        card.getStyle().set("transition", "all 0.3s ease");
        card.setWidth("280px");
        card.setHeight("220px");
        card.setJustifyContentMode(JustifyContentMode.BETWEEN);

        // Efecto hover nativo en Vaadin (JS inject)
        card.getElement().executeJs(
            "this.addEventListener('mouseenter', () => { this.style.transform = 'translateY(-5px)'; this.style.boxShadow = '0 15px 30px rgba(0,0,0,0.2)'; });" +
            "this.addEventListener('mouseleave', () => { this.style.transform = 'translateY(0)'; this.style.boxShadow = '0 10px 20px rgba(0,0,0,0.15)'; });"
        );

        H3 mazoTitle = new H3(mazo.getNombre());
        mazoTitle.getStyle().set("margin", "0");
        mazoTitle.getStyle().set("font-weight", "700");
        
        Paragraph desc = new Paragraph(mazo.getDescripcion() != null ? mazo.getDescripcion() : "Sin descripción");
        desc.getStyle().set("opacity", "0.9");
        desc.getStyle().set("font-size", "0.9rem");
        desc.getStyle().set("margin-top", "5px");
        
        VerticalLayout textContainer = new VerticalLayout(mazoTitle, desc);
        textContainer.setPadding(false);
        textContainer.setSpacing(false);
        
        Button studyBtn = new Button("Estudiar", VaadinIcon.PLAY.create());
        studyBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_CONTRAST);
        studyBtn.getStyle().set("width", "100%");
        studyBtn.getStyle().set("border-radius", "8px");
        studyBtn.getStyle().set("background-color", "rgba(255, 255, 255, 0.2)");
        studyBtn.getStyle().set("backdrop-filter", "blur(10px)");
        
        studyBtn.getElement().executeJs(
            "this.addEventListener('mouseenter', () => { this.style.backgroundColor = 'rgba(255, 255, 255, 0.3)'; });" +
            "this.addEventListener('mouseleave', () => { this.style.backgroundColor = 'rgba(255, 255, 255, 0.2)'; });"
        );
        
        studyBtn.addClickListener(e -> {
            studyBtn.getUI().ifPresent(ui -> ui.navigate(StudyView.class, mazo.getId()));
        });

        Button editBtn = new Button("Editar", VaadinIcon.PENCIL.create());
        editBtn.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
        editBtn.getStyle().set("width", "100%");
        editBtn.getStyle().set("border-radius", "8px");
        editBtn.getStyle().set("background-color", "rgba(0, 0, 0, 0.2)");
        editBtn.getStyle().set("color", "white");
        
        editBtn.addClickListener(e -> {
            editBtn.getUI().ifPresent(ui -> ui.navigate(MazoEditorView.class, mazo.getId()));
        });

        VerticalLayout actionsLayout = new VerticalLayout(editBtn, studyBtn);
        actionsLayout.setWidthFull();
        actionsLayout.setPadding(false);
        actionsLayout.setSpacing(true);

        card.add(textContainer, actionsLayout);
        return card;
    }
}
