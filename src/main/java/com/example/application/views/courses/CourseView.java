package com.example.application.views.courses;

import com.example.application.data.entity.Course;
import com.example.application.data.entity.Teacher;
import com.example.application.data.repository.CourseRepository;
import com.example.application.data.repository.TeacherRepository;
import com.example.application.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.binder.BeanValidationBinder;
import com.vaadin.flow.router.Menu;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;
import jakarta.annotation.security.PermitAll;
import org.vaadin.lineawesome.LineAwesomeIconUrl;

@PageTitle("Kurssit")
@Route(value = "courses", layout = MainLayout.class)
@Menu(order = 2, icon = LineAwesomeIconUrl.BOOK_SOLID)
@PermitAll
public class CourseView extends VerticalLayout {

    private final CourseRepository courseRepository;
    private final TeacherRepository teacherRepository;

    private Grid<Course> grid = new Grid<>(Course.class, false);
    private VerticalLayout editorLayout; // Tallennetaan viite, jotta piilottaminen on helppoa

    // Lomakkeen kentät
    private TextField courseName = new TextField("Kurssin nimi");
    private TextField courseCode = new TextField("Kurssikoodi");
    private IntegerField credits = new IntegerField("Opintopisteet");
    private DatePicker startDate = new DatePicker("Alkamispäivä");
    private ComboBox<Teacher> teacher = new ComboBox<>("Opettaja");
    private TextArea description = new TextArea("Kuvaus");

    private Button save = new Button("Tallenna");
    private Button delete = new Button("Poista");
    private Button cancel = new Button("Peruuta");

    private BeanValidationBinder<Course> binder = new BeanValidationBinder<>(Course.class);
    private Course selectedCourse;

    public CourseView(CourseRepository courseRepository, TeacherRepository teacherRepository) {
        this.courseRepository = courseRepository;
        this.teacherRepository = teacherRepository;
        setSizeFull();

        configureGrid();

        // Määritetään opettajavalinnan asetukset
        teacher.setItems(teacherRepository.findAll());
        teacher.setItemLabelGenerator(t -> t.getFirstName() + " " + t.getLastName());

        binder.bindInstanceFields(this);

        // Toolbar
        Button addCourseButton = new Button("Lisää uusi kurssi", e -> addCourse());
        addCourseButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        HorizontalLayout toolbar = new HorizontalLayout(addCourseButton);
        toolbar.addClassNames(LumoUtility.Padding.MEDIUM, LumoUtility.Background.CONTRAST_5);
        toolbar.setWidthFull();

        // Luodaan editorLayout ennen content-asettelua
        editorLayout = createEditorLayout();

        HorizontalLayout content = new HorizontalLayout(grid, editorLayout);
        content.setFlexGrow(2, grid);
        content.setFlexGrow(1, editorLayout);
        content.setSizeFull();

        add(toolbar, content);

        updateList();
        closeEditor();

        grid.asSingleSelect().addValueChangeListener(event -> editCourse(event.getValue()));
    }

    private void configureGrid() {
        grid.setSizeFull();
        grid.addColumn(Course::getCourseName).setHeader("Nimi").setSortable(true);
        grid.addColumn(Course::getCourseCode).setHeader("Koodi");
        grid.addColumn(Course::getCredits).setHeader("Op");
        grid.addColumn(Course::getStartDate).setHeader("Alkaa");
        grid.addColumn(c -> c.getTeacher() != null ? c.getTeacher().getLastName() : "-").setHeader("Opettaja");
    }

    private VerticalLayout createEditorLayout() {
        VerticalLayout layout = new VerticalLayout();
        layout.setWidth("400px");
        layout.addClassName(LumoUtility.Background.CONTRAST_5); // Hieman erilainen tausta editorille

        FormLayout formLayout = new FormLayout(courseName, courseCode, credits, startDate, teacher, description);
        layout.add(new H2("Kurssin tiedot"), formLayout);

        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        delete.addThemeVariants(ButtonVariant.LUMO_ERROR);
        cancel.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        save.addClickListener(e -> validateAndSave());
        delete.addClickListener(e -> validateAndDelete());
        cancel.addClickListener(e -> closeEditor());

        HorizontalLayout actions = new HorizontalLayout(save, delete, cancel);
        layout.add(actions);
        layout.setVisible(false);
        return layout;
    }

    private void validateAndSave() {
        if (selectedCourse != null && binder.writeBeanIfValid(selectedCourse)) {
            courseRepository.save(selectedCourse);
            updateList();
            closeEditor();
            Notification.show("Kurssi tallennettu!");
        }
    }

    private void validateAndDelete() {
        if (selectedCourse != null && selectedCourse.getId() != null) {
            courseRepository.delete(selectedCourse);
            updateList();
            closeEditor();
            Notification.show("Kurssi poistettu.");
        } else {
            closeEditor();
        }
    }

    private void editCourse(Course course) {
        if (course == null) {
            closeEditor();
        } else {
            selectedCourse = course;
            binder.readBean(selectedCourse);
            editorLayout.setVisible(true);
        }
    }

    private void addCourse() {
        grid.asSingleSelect().clear();
        selectedCourse = new Course();
        binder.readBean(selectedCourse);
        editorLayout.setVisible(true);
    }

    private void closeEditor() {
        selectedCourse = null;
        editorLayout.setVisible(false);
        grid.asSingleSelect().clear();
    }

    private void updateList() {
        grid.setItems(courseRepository.findAll());
    }
}