package com.example.application.views.teachers;

import com.example.application.data.entity.Teacher;
import com.example.application.services.TeacherService;
import com.example.application.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;
import com.vaadin.flow.component.Component;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

@Route(value = "teachers", layout = MainLayout.class)
@PageTitle("Opettajat")
@Menu(order = 1, icon = LineAwesomeIconUrl.FILE)
@RolesAllowed("ADMIN")
public class TeacherView extends VerticalLayout {

private final TeacherService service;
private Grid<Teacher> grid = new Grid<>(Teacher.class, false);
private TeacherForm form; // Lisätään lomake muuttujaksi

// Hakukentät
private TextField searchField = new TextField("Hae nimellä");
private DatePicker startDate = new DatePicker("Palkattu alkaen");
private DatePicker endDate = new DatePicker("Palkattu ennen");
private TextField officeField = new TextField("Rakennus");

public TeacherView(TeacherService service) {
    this.service = service;
    addClassName("teacher-view");
    setSizeFull();

    configureGrid();
    configureForm(); // Alustetaan lomake

    // Käytetään HorizontalLayoutia, jotta Grid ja Form ovat vierekkäin
    HorizontalLayout content = new HorizontalLayout(grid, form);
    content.setFlexGrow(2, grid); // Grid vie enemmän tilaa
    content.setFlexGrow(1, form);
    content.setSizeFull();

    add(getToolbar(), content);
    updateList();
    closeEditor(); // Suljetaan lomake alussa
}

private void configureGrid() {
    grid.setSizeFull();
    grid.addColumn(Teacher::getFirstName).setHeader("Etunimi").setSortable(true);
    grid.addColumn(Teacher::getLastName).setHeader("Sukunimi").setSortable(true);
    grid.addColumn(t -> t.getOffice() != null ? t.getOffice().getBuildingName() : "-").setHeader("Toimisto");

    // Kun riviä klikataan, avataan se muokattavaksi
    grid.asSingleSelect().addValueChangeListener(event -> editTeacher(event.getValue()));
}

private void configureForm() {
    form = new TeacherForm();
    form.setWidth("25em");

    // Tässä kytketään lomakkeen napit Servicen metodeihin
    form.addSaveListener(this::saveTeacher);
    form.addDeleteListener(this::deleteTeacher);
    form.addCloseListener(e -> closeEditor());
}

private void saveTeacher(TeacherForm.SaveEvent event) {
    service.saveTeacher(event.getTeacher());
    updateList();
    closeEditor();
    Notification.show("Opettaja tallennettu!", 3000, Notification.Position.TOP_CENTER);
}

private void deleteTeacher(TeacherForm.DeleteEvent event) {
    service.deleteTeacher(event.getTeacher());
    updateList();
    closeEditor();
    Notification.show("Opettaja poistettu.", 3000, Notification.Position.TOP_CENTER);
}

public void editTeacher(Teacher teacher) {
    if (teacher == null) {
        closeEditor();
    } else {
        form.setTeacher(teacher);
        form.setVisible(true);
        addClassName("editing");
    }
}

private void closeEditor() {
    form.setTeacher(null);
    form.setVisible(false);
    removeClassName("editing");
}

private Component getToolbar() {
    Button searchButton = new Button("Hae", e -> updateList());
    Button addTeacherButton = new Button("Lisää opettaja");
    addTeacherButton.addClickListener(click -> addTeacher());

    HorizontalLayout toolbar = new HorizontalLayout(searchField, startDate, endDate, officeField, searchButton, addTeacherButton);
    toolbar.setVerticalComponentAlignment(FlexComponent.Alignment.END, searchButton);
    return toolbar;
}

private void addTeacher() {
    grid.asSingleSelect().clear();
    editTeacher(new Teacher());
}

private void updateList() {
    grid.setItems(service.findTeachersByComplexCriteria(
            searchField.getValue(),
            startDate.getValue(),
            endDate.getValue(),
            officeField.getValue()
    ));
}
}
