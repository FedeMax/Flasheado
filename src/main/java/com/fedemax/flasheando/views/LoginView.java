package com.fedemax.flasheando.views;

import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.login.LoginForm;
import com.vaadin.flow.component.login.LoginI18n;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("login")
@PageTitle("Login | Flasheando")
@AnonymousAllowed
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final LoginForm login = new LoginForm();

    public LoginView() {
        addClassName("login-view");
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        // Customize the Login Form
        LoginI18n i18n = LoginI18n.createDefault();
        LoginI18n.Form i18nForm = i18n.getForm();
        i18nForm.setTitle("Iniciar sesión");
        i18nForm.setUsername("Usuario");
        i18nForm.setPassword("Contraseña");
        i18nForm.setSubmit("Entrar");
        i18nForm.setForgotPassword("¿Olvidaste tu contraseña?");
        i18n.setForm(i18nForm);

        LoginI18n.ErrorMessage i18nErrorMessage = i18n.getErrorMessage();
        i18nErrorMessage.setTitle("Credenciales incorrectas");
        i18nErrorMessage.setMessage("Revisa tu usuario y contraseña e intenta nuevamente.");
        i18n.setErrorMessage(i18nErrorMessage);

        login.setI18n(i18n);
        login.setAction("login");

        // Mejorar el contraste forzando variables CSS dentro del LoginForm (shadow DOM)
        login.getElement().getStyle().set("--lumo-header-text-color", "#111111");
        login.getElement().getStyle().set("--lumo-body-text-color", "#222222");
        login.getElement().getStyle().set("--lumo-secondary-text-color", "#444444");
        login.getElement().getStyle().set("background-color", "rgba(255, 255, 255, 0.85)");
        login.getElement().getStyle().set("border-radius", "12px");
        login.getElement().getStyle().set("padding", "15px");

        H1 title = new H1("Flasheando");
        title.addClassName("login-title");
        title.getStyle().set("color", "black");

        Paragraph subtitle = new Paragraph("Aprende más rápido con Flashcards");
        subtitle.addClassName("login-subtitle");
        subtitle.getStyle().set("color", "black");

        VerticalLayout glassmorphismContainer = new VerticalLayout();
        glassmorphismContainer.addClassName("glass-container");
        glassmorphismContainer.add(title, subtitle, login);
        glassmorphismContainer.setAlignItems(Alignment.CENTER);

        add(glassmorphismContainer);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent beforeEnterEvent) {
        if (beforeEnterEvent.getLocation().getQueryParameters().getParameters().containsKey("error")) {
            login.setError(true);
        }
    }
}
