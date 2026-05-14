package com.example.application.views.students;

import com.example.application.data.entity.Course;
import com.example.application.data.entity.Student;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.shared.Registration;

import java.time.LocalDate;
import java.util.List;

public class StudentForm extends FormLayout {

    TextField firstName = new TextField("Etunimi");
    TextField lastName = new TextField("Sukunimi");
    EmailField studentEmail = new EmailField("Sähköposti");
    DatePicker dateOfBirth = new DatePicker("Syntymäaika");
    IntegerField enrollmentYear = new IntegerField("Ilmoittautumisvuosi");

    // M:N relaation hallinta:
    MultiSelectComboBox<Course> courses = new MultiSelectComboBox<>("Kurssit");

    Button save = new Button("Tallenna");
    Button delete = new Button("Poista");
    Button close = new Button("Peruuta");

    BeanValidationBinder<Student> binder = new BeanValidationBinder<>(Student.class);

    public StudentForm(List<Course> allCourses) {
        addClassName("student-form");

        enrollmentYear.setMin(2000);
        enrollmentYear.setMax(LocalDate.now().getYear());
        enrollmentYear.setStepButtonsVisible(true);

        dateOfBirth.setMax(LocalDate.now());

        // Konfiguroidaan kurssivalinta
        courses.setItems(allCourses);
        courses.setItemLabelGenerator(Course::getCourseName);

        binder.bindInstanceFields(this);

        add(firstName, lastName, studentEmail, dateOfBirth, enrollmentYear, courses, createButtonsLayout());
    }

    public void setStudent(Student student) {
        binder.setBean(student);
    }

    private HorizontalLayout createButtonsLayout() {
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        close.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        save.addClickListener(event -> validateAndSave());
        delete.addClickListener(event -> fireEvent(new DeleteEvent(this, binder.getBean())));
        close.addClickListener(event -> fireEvent(new CloseEvent(this)));

        return new HorizontalLayout(save, delete, close);
    }

    private void validateAndSave() {
        if(binder.isValid()) {
            fireEvent(new SaveEvent(this, binder.getBean()));
        }
    }

    // --- Eventit (Vaadinin standarditapa käsitellä lomakkeen tapahtumia) ---
    public static abstract class StudentFormEvent extends ComponentEvent<StudentForm> {
        private Student student;
        protected StudentFormEvent(StudentForm source, Student student) {
            super(source, false);
            this.student = student;
        }
        public Student getStudent() { return student; }
    }

    public static class SaveEvent extends StudentFormEvent {
        SaveEvent(StudentForm source, Student student) { super(source, student); }
    }

    public static class DeleteEvent extends StudentFormEvent {
        DeleteEvent(StudentForm source, Student student) { super(source, student); }
    }

    public static class CloseEvent extends StudentFormEvent {
        CloseEvent(StudentForm source) { super(source, null); }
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
