package com.example.application.views.teachers;

import com.example.application.data.entity.Teacher;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.shared.Registration;

public class TeacherForm extends FormLayout {

    // Kentät
    TextField firstName = new TextField("Etunimi");
    TextField lastName = new TextField("Sukunimi");
    EmailField email = new EmailField("Sähköposti");
    DatePicker hireDate = new DatePicker("Palkkauspäivä");
    TextField phoneNumber = new TextField("Puhelin");

    // Napit
    Button save = new Button("Tallenna");
    Button delete = new Button("Poista");
    Button close = new Button("Peruuta");

    // Binder hoitaa validoinnin ja datan siirron entiteetin ja lomakkeen välillä
    BeanValidationBinder<Teacher> binder = new BeanValidationBinder<>(Teacher.class);

    public TeacherForm() {
        addClassName("teacher-form");
        save.addClickListener(event -> validateAndSave());
        delete.addClickListener(event -> fireEvent(new DeleteEvent(this, binder.getBean())));
        close.addClickListener(event -> fireEvent(new CloseEvent(this)));

        // Binder yhdistää kentät automaattisesti nimen perusteella
        binder.bindInstanceFields(this);

        // Asetellaan napit
        add(firstName, lastName, email, hireDate, phoneNumber, createButtonsLayout());
    }

    private HorizontalLayout createButtonsLayout() {
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        close.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        save.addClickShortcut(Key.ENTER);
        close.addClickShortcut(Key.ESCAPE);

        return new HorizontalLayout(save, delete, close);
    }

    // Metodi, jolla asetetaan opettaja lomakkeeseen
    public void setTeacher(Teacher teacher) {
        binder.setBean(teacher);
    }

    // Tapahtumien käsittely (Events)
    public static abstract class TeacherFormEvent extends ComponentEvent<TeacherForm> {
        private Teacher teacher;
        protected TeacherFormEvent(TeacherForm source, Teacher teacher) {
            super(source, false);
            this.teacher = teacher;
        }
        public Teacher getTeacher() { return teacher; }
    }

    public static class SaveEvent extends TeacherFormEvent {
        SaveEvent(TeacherForm source, Teacher teacher) { super(source, teacher); }
    }

    public static class DeleteEvent extends TeacherFormEvent {
        DeleteEvent(TeacherForm source, Teacher teacher) { super(source, teacher); }
    }

    public static class CloseEvent extends TeacherFormEvent {
        CloseEvent(TeacherForm source) { super(source, null); }
    }

    private void validateAndSave() {
        if(binder.isValid()) {
            fireEvent(new SaveEvent(this, binder.getBean()));
        }
    }

    public Registration addSaveListener(ComponentEventListener<SaveEvent> listener) {
        return addListener(SaveEvent.class, listener);
    }
    public Registration addDeleteListener(ComponentEventListener<DeleteEvent> listener) {
        return addListener(DeleteEvent.class, listener);
    }
    public Registration addCloseListener(ComponentEventListener<CloseEvent> listener) {
        return addListener(CloseEvent.class, listener);
    }
}
