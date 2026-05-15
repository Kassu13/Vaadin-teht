package com.example.application.views.registration;

import com.example.application.data.User;
import com.example.application.data.UserRepository;
import com.example.application.data.Role;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.IOException;
import java.io.InputStream;
import java.util.Set;

@Route("register")
@PageTitle("Rekisteröidy")
@AnonymousAllowed
public class RegistrationView extends VerticalLayout {

    private byte[] profilePicture;

    public RegistrationView(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        add(new H2("Luo uusi käyttäjätunnus"));

        TextField name = new TextField("Nimi");
        TextField username = new TextField("Käyttäjätunnus");
        PasswordField password = new PasswordField("Salasana");

        // Valitaan rooli (yleensä oletuksena USER, mutta harjoitustyössä hyvä olla valinta)
        ComboBox<Role> roleSelect = new ComboBox<>("Rooli");
        roleSelect.setItems(Role.values());
        roleSelect.setValue(Role.USER);

        // Kuvan lataus
        MemoryBuffer buffer = new MemoryBuffer();
        Upload upload = new Upload(buffer);
        upload.setAcceptedFileTypes("image/jpeg", "image/png");
        upload.setUploadButton(new Button("Lataa profiilikuva"));

        upload.addSucceededListener(event -> {
            try (InputStream inputStream = buffer.getInputStream()) {
                profilePicture = inputStream.readAllBytes();
                Notification.show("Kuva ladattu!");
            } catch (IOException e) {
                Notification.show("Virhe kuvan latauksessa");
            }
        });

        Button register = new Button("Rekisteröidy", e -> {
            User newUser = new User();
            newUser.setName(name.getValue());
            newUser.setUsername(username.getValue());
            // HASHATAAN salasana
            newUser.setHashedPassword(passwordEncoder.encode(password.getValue()));
            newUser.setRoles(Set.of(roleSelect.getValue()));
            newUser.setProfilePicture(profilePicture);

            userRepository.save(newUser);
            Notification.show("Rekisteröinti onnistui! Voit nyt kirjautua.");
            UI.getCurrent().navigate("login");
        });
        register.getElement().getThemeList().add("primary");

        add(name, username, password, roleSelect, upload, register);

        // Linkki takaisin kirjautumiseen
        Button loginLink = new Button("Onko sinulla jo tunnus? Kirjaudu", click -> UI.getCurrent().navigate("login"));
        loginLink.getElement().getThemeList().add("tertiary");
        add(loginLink);
    }
}