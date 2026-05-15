package com.example.application.views.courses;

import com.example.application.data.entity.Course;
import com.example.application.data.entity.Teacher;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.shared.Registration;

import java.util.List;

public class CourseForm extends FormLayout {

    TextField courseName = new TextField("Kurssin nimi");
    TextField courseCode = new TextField("Kurssikoodi");
    IntegerField credits = new IntegerField("Opintopisteet");
    DatePicker startDate = new DatePicker("Alkamispäivä");
    TextArea description = new TextArea("Kuvaus");
    ComboBox<Teacher> teacher = new ComboBox<>("Opettaja");

    Button save = new Button("Tallenna");
    Button delete = new Button("Poista");
    Button close = new Button("Peruuta");

    BeanValidationBinder<Course> binder = new BeanValidationBinder<>(Course.class);

    public CourseForm(List<Teacher> teachers) {
        addClassName("course-form");
        binder.bindInstanceFields(this);

        teacher.setItems(teachers);
        teacher.setItemLabelGenerator(Teacher::getLastName);

        add(courseName, courseCode, credits, startDate, teacher, description, createButtonsLayout());
    }

    private HorizontalLayout createButtonsLayout() {
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        close.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        save.addClickShortcut(Key.ENTER);
        close.addClickShortcut(Key.ESCAPE);

        save.addClickListener(event -> validateAndSave());
        delete.addClickListener(event -> fireEvent(new DeleteEvent(this, binder.getBean())));
        close.addClickListener(event -> fireEvent(new CloseEvent(this)));

        return new HorizontalLayout(save, delete, close);
    }

    private void validateAndSave() {
        if (binder.isValid()) {
            fireEvent(new SaveEvent(this, binder.getBean()));
        }
    }

    public void setCourse(Course course) {
        binder.setBean(course);
    }

    // --- Tapahtumankäsittely (Events) ---
    public static abstract class CourseFormEvent extends ComponentEvent<CourseForm> {
        private Course course;
        protected CourseFormEvent(CourseForm source, Course course) {
            super(source, false);
            this.course = course;
        }
        public Course course() { return course; }
    }

    public static class SaveEvent extends CourseFormEvent {
        SaveEvent(CourseForm source, Course course) { super(source, course); }
    }

    public static class DeleteEvent extends CourseFormEvent {
        DeleteEvent(CourseForm source, Course course) { super(source, course); }
    }

    public static class CloseEvent extends CourseFormEvent {
        CloseEvent(CourseForm source) { super(source, null); }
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
