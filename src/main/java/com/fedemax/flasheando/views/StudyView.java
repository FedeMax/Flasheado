package com.fedemax.flasheando.views;

import com.fedemax.flasheando.entity.Flashcard;
import com.fedemax.flasheando.entity.Mazo;
import com.fedemax.flasheando.repository.FlashcardRepository;
import com.fedemax.flasheando.repository.MazoRepository;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import jakarta.annotation.security.PermitAll;
import java.util.List;
import java.util.Optional;

@Route(value = "estudio", layout = MainLayout.class)
@PermitAll
public class StudyView extends VerticalLayout implements HasUrlParameter<Long> {

    private final MazoRepository mazoRepository;
    private final FlashcardRepository flashcardRepository;
    
    private Mazo mazoActual;
    private List<Flashcard> flashcards;
    private int currentIndex = 0;
    
    // Tracking points
    private int correctCount = 0;
    private int wrongCount = 0;
    
    // UI Elements
    private final VerticalLayout cardContainer = new VerticalLayout();
    private final H2 cardText = new H2();
    
    private final VerticalLayout inputSection = new VerticalLayout();
    private final TextField answerInput = new TextField("Tu respuesta:");
    private final Button verifyBtn = new Button("Verificar", VaadinIcon.CHECK.create());
    
    private final HorizontalLayout resultSection = new HorizontalLayout();
    private final Paragraph resultText = new Paragraph();
    private final Button nextBtn = new Button("Siguiente", VaadinIcon.ARROW_RIGHT.create());
    
    private final Paragraph progressText = new Paragraph();

    public StudyView(MazoRepository mazoRepository, FlashcardRepository flashcardRepository) {
        this.mazoRepository = mazoRepository;
        this.flashcardRepository = flashcardRepository;
        
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        getStyle().set("background-color", "#f4f6f8");

        RouterLink backLink = new RouterLink("← Volver a Mis Mazos", DashboardView.class);
        backLink.getStyle().set("align-self", "flex-start");
        backLink.getStyle().set("margin-bottom", "20px");
        backLink.getStyle().set("color", "#764ba2");
        backLink.getStyle().set("font-weight", "bold");
        backLink.getStyle().set("text-decoration", "none");

        setupCardUI();
        setupInputUI();
        setupResultUI();

        add(backLink, progressText, cardContainer, inputSection, resultSection);
    }

    private void setupCardUI() {
        cardContainer.setWidth("600px");
        cardContainer.setMinHeight("250px"); // Dinámico
        cardContainer.setHeight("auto");
        cardContainer.setAlignItems(Alignment.CENTER);
        cardContainer.setJustifyContentMode(JustifyContentMode.CENTER);
        cardContainer.getStyle().set("background", "white");
        cardContainer.getStyle().set("border-radius", "16px");
        cardContainer.getStyle().set("box-shadow", "0 10px 30px rgba(0,0,0,0.1)");
        cardContainer.getStyle().set("transition", "all 0.3s ease");
        
        cardText.getStyle().set("text-align", "center");
        cardText.getStyle().set("padding", "20px");
        cardText.getStyle().set("font-size", "2rem");
        cardText.getStyle().set("color", "#2c3e50");
        
        cardContainer.add(cardText);
    }

    private void setupInputUI() {
        answerInput.setWidth("400px");
        answerInput.setClearButtonVisible(true);
        
        // Mejorar contraste de la burbuja (TextField) y letras negras
        answerInput.getStyle().set("--lumo-input-text-color", "black");
        answerInput.getStyle().set("--lumo-contrast-10pct", "rgba(255, 255, 255, 0.9)");
        answerInput.getStyle().set("background-color", "rgba(255, 255, 255, 0.5)"); // Burbuja contraste
        answerInput.getStyle().set("border-radius", "8px");
        answerInput.getStyle().set("padding", "5px");
        
        verifyBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        verifyBtn.addClickShortcut(Key.ENTER);
        verifyBtn.addClickListener(e -> verifyAnswer());
        
        HorizontalLayout hl = new HorizontalLayout(answerInput, verifyBtn);
        hl.setAlignItems(Alignment.BASELINE);
        
        inputSection.add(hl);
        inputSection.setAlignItems(Alignment.CENTER);
        inputSection.getStyle().set("margin-top", "20px");
    }

    private void setupResultUI() {
        resultText.getStyle().set("font-size", "1.2rem");
        resultText.getStyle().set("font-weight", "bold");
        
        nextBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        nextBtn.addClickShortcut(Key.ENTER); 
        nextBtn.addClickListener(e -> moveToNext());
        
        resultSection.add(resultText, nextBtn);
        resultSection.setAlignItems(Alignment.CENTER);
        resultSection.setVisible(false);
    }

    @Override
    public void setParameter(BeforeEvent event, Long mazoId) {
        Optional<Mazo> mazoOpt = mazoRepository.findById(mazoId);
        if (mazoOpt.isPresent()) {
            this.mazoActual = mazoOpt.get();
            this.flashcards = flashcardRepository.findByMazo(mazoActual);
            this.currentIndex = 0;
            this.correctCount = 0;
            this.wrongCount = 0;
            
            if (flashcards.isEmpty()) {
                showEmptyState();
            } else {
                showCurrentCard();
            }
        }
    }

    private void showEmptyState() {
        cardText.setText("Este mazo no tiene Flashcards aún.");
        inputSection.setVisible(false);
        resultSection.setVisible(false);
        progressText.setVisible(false);
    }

    private void showCurrentCard() {
        if (currentIndex >= flashcards.size()) {
            showFinishedState();
            return;
        }
        
        Flashcard current = flashcards.get(currentIndex);
        
        cardText.setText(current.getFrente());
        cardContainer.getStyle().set("background", "white");
        cardText.getStyle().set("color", "#2c3e50");
        
        answerInput.setValue("");
        answerInput.focus();
        
        inputSection.setVisible(true);
        resultSection.setVisible(false);
        
        int total = correctCount + wrongCount;
        int pct = total > 0 ? (correctCount * 100 / total) : 0;
        
        progressText.setText(String.format("Tarjeta %d de %d | Acierto actual: %d%%", (currentIndex + 1), flashcards.size(), pct));
        progressText.getStyle().set("color", "#7f8c8d");
        progressText.getStyle().set("font-weight", "bold");
        progressText.setVisible(true);
    }

    private void verifyAnswer() {
        if (currentIndex >= flashcards.size()) return;
        
        Flashcard current = flashcards.get(currentIndex);
        String userAnswer = answerInput.getValue().trim();
        String correctAnswer = current.getReverso().trim();
        
        // La respuesta puede tener el formato "romaji / español" o múltiples significados
        boolean isCorrect = false;
        String[] parts = correctAnswer.split("/");
        for (String part : parts) {
            if (userAnswer.equalsIgnoreCase(part.trim())) {
                isCorrect = true;
                break;
            }
        }
        
        // Fallback por si la escriben completa
        if (userAnswer.equalsIgnoreCase(correctAnswer)) {
            isCorrect = true;
        }
        
        inputSection.setVisible(false);
        resultSection.setVisible(true);
        
        if (isCorrect) {
            correctCount++;
            resultText.setText("¡Correcto!");
            resultText.getStyle().set("color", "#2ecc71");
            cardContainer.getStyle().set("background", "linear-gradient(135deg, #84fab0 0%, #8fd3f4 100%)");
            cardText.setText(correctAnswer);
            
            int nivel = current.getNivelConocimiento();
            current.setNivelConocimiento(nivel + 1);
        } else {
            wrongCount++;
            resultText.setText("Incorrecto. La respuesta era: " + correctAnswer);
            resultText.getStyle().set("color", "#e74c3c");
            cardContainer.getStyle().set("background", "linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%)");
            cardText.setText(correctAnswer);
            
            int nivel = current.getNivelConocimiento();
            current.setNivelConocimiento(Math.max(0, nivel - 1));
        }
        
        flashcardRepository.save(current);
        nextBtn.focus();
    }

    private void moveToNext() {
        currentIndex++;
        showCurrentCard();
    }

    private void showFinishedState() {
        int total = correctCount + wrongCount;
        int percentage = total > 0 ? (correctCount * 100 / total) : 0;

        cardContainer.getStyle().set("background", "linear-gradient(135deg, #a1c4fd 0%, #c2e9fb 100%)");
        cardText.getStyle().set("color", "black");
        cardText.setText("¡Sesión Terminada! 🎉");

        Paragraph stats = new Paragraph(String.format("Correctas: %d | Incorrectas: %d | Precisión: %d%%", correctCount, wrongCount, percentage));
        stats.getStyle().set("color", "black");
        stats.getStyle().set("font-size", "1.5rem");
        cardContainer.add(stats);
        
        inputSection.setVisible(false);
        resultSection.setVisible(false);
        progressText.setVisible(false);
    }
}
