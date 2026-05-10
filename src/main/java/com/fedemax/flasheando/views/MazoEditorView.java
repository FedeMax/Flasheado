package com.fedemax.flasheando.views;

import com.fedemax.flasheando.entity.Flashcard;
import com.fedemax.flasheando.entity.Mazo;
import com.fedemax.flasheando.repository.FlashcardRepository;
import com.fedemax.flasheando.repository.MazoRepository;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import jakarta.annotation.security.PermitAll;
import java.util.Optional;

@Route(value = "mazo", layout = MainLayout.class)
@PermitAll
public class MazoEditorView extends VerticalLayout implements HasUrlParameter<Long> {

    private final MazoRepository mazoRepository;
    private final FlashcardRepository flashcardRepository;
    
    private Mazo mazoActual;
    
    private final H2 title = new H2();
    private final Paragraph desc = new Paragraph();
    private final Grid<Flashcard> grid = new Grid<>(Flashcard.class, false);

    public MazoEditorView(MazoRepository mazoRepository, FlashcardRepository flashcardRepository) {
        this.mazoRepository = mazoRepository;
        this.flashcardRepository = flashcardRepository;
        
        setSizeFull();
        setPadding(true);
        setSpacing(true);
        getStyle().set("background-color", "#f4f6f8");

        RouterLink backLink = new RouterLink("← Volver a Mis Mazos", DashboardView.class);
        backLink.getStyle().set("color", "#764ba2");
        backLink.getStyle().set("font-weight", "bold");
        backLink.getStyle().set("text-decoration", "none");

        Button addBtn = new Button("Añadir Flashcard", VaadinIcon.PLUS.create());
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addBtn.getStyle().set("border-radius", "8px");
        addBtn.getStyle().set("box-shadow", "0 4px 14px 0 rgba(0,118,255,0.39)");
        
        addBtn.addClickListener(e -> {
            if (mazoActual != null) {
                new FlashcardDialog(flashcardRepository, mazoActual, this::refreshGrid).open();
            }
        });

        HorizontalLayout header = new HorizontalLayout(title, addBtn);
        header.setWidthFull();
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);
        header.setDefaultVerticalComponentAlignment(Alignment.CENTER);

        title.getStyle().set("color", "#2c3e50");
        title.getStyle().set("margin", "0");
        desc.getStyle().set("color", "#7f8c8d");

        grid.addColumn(Flashcard::getFrente).setHeader("Pregunta (Frente)").setAutoWidth(true).setFlexGrow(1);
        grid.addColumn(Flashcard::getReverso).setHeader("Respuesta (Reverso)").setAutoWidth(true).setFlexGrow(1);
        
        grid.addComponentColumn(flashcard -> {
            Button deleteBtn = new Button(VaadinIcon.TRASH.create());
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY);
            deleteBtn.addClickListener(e -> {
                flashcardRepository.delete(flashcard);
                refreshGrid();
            });
            return deleteBtn;
        }).setHeader("Acciones").setWidth("120px").setFlexGrow(0);

        grid.getStyle().set("border-radius", "12px");
        grid.getStyle().set("box-shadow", "0 4px 14px 0 rgba(0,0,0,0.05)");
        grid.getStyle().set("border", "none");
        grid.setHeightFull();

        add(backLink, header, desc, grid);
    }

    @Override
    public void setParameter(BeforeEvent event, Long mazoId) {
        Optional<Mazo> mazoOpt = mazoRepository.findById(mazoId);
        if (mazoOpt.isPresent()) {
            this.mazoActual = mazoOpt.get();
            title.setText("Mazo: " + mazoActual.getNombre());
            desc.setText(mazoActual.getDescripcion() != null ? mazoActual.getDescripcion() : "Sin descripción");
            refreshGrid();
        } else {
            title.setText("Mazo no encontrado");
            desc.setText("El mazo que intentas editar no existe o fue eliminado.");
        }
    }

    private void refreshGrid() {
        if (mazoActual != null) {
            grid.setItems(flashcardRepository.findByMazo(mazoActual));
        }
    }
}
