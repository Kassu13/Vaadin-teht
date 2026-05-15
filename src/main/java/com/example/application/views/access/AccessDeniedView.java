package com.example.application.views.access;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.*;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.servlet.http.HttpServletResponse;

@Route("access-denied")
@PageTitle("Pääsy kielletty")
@AnonymousAllowed
public class AccessDeniedView extends VerticalLayout implements HasErrorParameter<AccessDeniedException> {

    public AccessDeniedView() {
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        H1 title = new H1("Hups! Pääsy kielletty");
        title.addClassNames(LumoUtility.TextColor.ERROR);

        Span message = new Span("Sinulla ei ole tarvittavia oikeuksia tälle sivulle.");
        message.addClassNames(LumoUtility.Margin.Bottom.MEDIUM);

        Button backHome = new Button("Palaa etusivulle", e -> UI.getCurrent().navigate(""));
        backHome.getElement().getThemeList().add("primary");

        add(title, message, backHome);
    }

    @Override
    public int setErrorParameter(BeforeEnterEvent event, ErrorParameter<AccessDeniedException> parameter) {
        // Tämä tekee tästä luokasta automaattisen virheenkäsittelijän
        return HttpServletResponse.SC_FORBIDDEN;
    }
}