package com.example.application.views.access;

import com.example.application.views.MainLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;
import org.springframework.security.access.AccessDeniedException;

import jakarta.servlet.http.HttpServletResponse;

@AnonymousAllowed
@ParentLayout(MainLayout.class) // Näytetään virhe sovelluksen raamien sisällä
public class AccessDeniedView extends VerticalLayout implements HasErrorParameter<AccessDeniedException> {

    private Span message = new Span();

    public AccessDeniedView() {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        H1 title = new H1("Pääsy kielletty");
        title.addClassNames(LumoUtility.TextColor.ERROR);

        message.addClassNames(LumoUtility.Margin.Bottom.MEDIUM);

        Button backHome = new Button("Palaa etusivulle", e -> UI.getCurrent().navigate(""));
        backHome.getElement().getThemeList().add("primary");

        add(title, message, backHome);
    }

    /**
     * Tämä metodi suoritetaan, kun sovelluksessa tapahtuu AccessDeniedException.
     * Se asettaa HTTP-statukseksi 403 (Forbidden).
     */
    @Override
    public int setErrorParameter(BeforeEnterEvent event, ErrorParameter<AccessDeniedException> parameter) {
        message.setText("Sinulla ei ole tarvittavia oikeuksia sivulle: " + event.getLocation().getPath());
        return HttpServletResponse.SC_FORBIDDEN;
    }
}
