package com.example.diplom.service;

import com.example.diplom.model.AccountingHistory;
import com.example.diplom.model.Group;
import com.example.diplom.model.Reason;
import com.example.diplom.model.Specialty;
import com.example.diplom.model.Student;
import com.example.diplom.model.Teacher;
import com.example.diplom.model.Zone;
import com.example.diplom.repository.GenericRepository;
import com.example.diplom.repository.HibernateUtil;
import org.hibernate.Session;

import java.time.LocalDate;
import java.util.List;

public class AppService {
    private final GenericRepository<Specialty> specialties = new GenericRepository<>(Specialty.class);
    private final GenericRepository<Teacher> teachers = new GenericRepository<>(Teacher.class);
    private final GenericRepository<Zone> zones = new GenericRepository<>(Zone.class);
    private final GenericRepository<Reason> reasons = new GenericRepository<>(Reason.class);
    private final GenericRepository<Group> groups = new GenericRepository<>(Group.class);
    private final GenericRepository<Student> students = new GenericRepository<>(Student.class);
    private final GenericRepository<AccountingHistory> history = new GenericRepository<>(AccountingHistory.class);

    public List<Specialty> getSpecialties() { return specialties.findAll(); }
    public List<Teacher> getTeachers() { return teachers.findAll(); }
    public List<Zone> getZones() { return zones.findAll(); }
    public List<Reason> getReasons() { return reasons.findAll(); }
    public List<Group> getGroups() { return groups.findAll(); }
    public List<Student> getStudents() { return students.findAll(); }
    public List<AccountingHistory> getHistory() { return history.findAll(); }

    public Specialty saveSpecialty(Specialty value) {
        requireText(value.getName(), "Название специальности обязательно");
        return specialties.save(value);
    }

    public Teacher saveTeacher(Teacher value) {
        requireText(value.getFullName(), "ФИО классного руководителя обязательно");
        return teachers.save(value);
    }

    public Zone saveZone(Zone value) {
        requireText(value.getName(), "Название зоны обязательно");
        return zones.save(value);
    }

    public Reason saveReason(Reason value) {
        if (value.getZone() == null) throw new ValidationException("Для причины нужна зона");
        requireText(value.getDescription(), "Описание причины обязательно");
        return reasons.save(value);
    }

    public Group saveGroup(Group value) {
        requireText(value.getName(), "Название группы обязательно");
        if (value.getSpecialty() == null) throw new ValidationException("Для группы нужна специальность");
        return groups.save(value);
    }

    public Student saveStudent(Student value) {
        requireText(value.getFullName(), "ФИО студента обязательно");
        if (value.getGroup() == null) throw new ValidationException("Для студента нужна группа");
        return students.save(value);
    }

    public AccountingHistory saveHistory(AccountingHistory value) {
        if (value.getStudent() == null) throw new ValidationException("Нужно выбрать студента");
        if (value.getReason() == null) throw new ValidationException("Нужно выбрать причину");
        if (value.getDateStarted() == null) value.setDateStarted(LocalDate.now());
        if (value.getDateEnded() != null && value.getDateEnded().isBefore(value.getDateStarted())) {
            throw new ValidationException("Дата снятия не может быть раньше даты постановки");
        }
        return history.save(value);
    }

    public void deleteSpecialty(Integer id) { specialties.deleteById(id); }
    public void deleteTeacher(Integer id) { teachers.deleteById(id); }
    public void deleteZone(Integer id) { zones.deleteById(id); }
    public void deleteReason(Integer id) { reasons.deleteById(id); }
    public void deleteGroup(Integer id) { groups.deleteById(id); }
    public void deleteStudent(Integer id) { students.deleteById(id); }
    public void deleteHistory(Integer id) { history.deleteById(id); }

    public List<Reason> getReasonsByZone(Integer zoneId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Reason r where r.zone.id = :zoneId order by r.id", Reason.class)
                    .setParameter("zoneId", zoneId)
                    .list();
        }
    }

    public List<ReportRow> reportByGroup(Integer groupId) {
        String hql = """
                select new com.example.diplom.service.ReportRow(
                    s.fullName, g.name, sp.name, z.name, r.description, h.dateStarted, h.dateEnded
                )
                from Student s
                join s.group g
                join g.specialty sp
                left join AccountingHistory h on h.student.id = s.id
                left join h.reason r
                left join r.zone z
                where g.id = :groupId
                order by s.fullName, h.dateStarted desc
                """;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(hql, ReportRow.class)
                    .setParameter("groupId", groupId)
                    .list();
        }
    }

    public List<ReportRow> reportAllStudents() {
        String hql = """
                select new com.example.diplom.service.ReportRow(
                    s.fullName, g.name, sp.name, z.name, r.description, h.dateStarted, h.dateEnded
                )
                from Student s
                join s.group g
                join g.specialty sp
                left join AccountingHistory h on h.student.id = s.id
                left join h.reason r
                left join r.zone z
                order by g.name, s.fullName, h.dateStarted desc
                """;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(hql, ReportRow.class).list();
        }
    }

    public List<ReportRow> reportStudentHistory(Integer studentId) {
        String hql = """
                select new com.example.diplom.service.ReportRow(
                    s.fullName, g.name, sp.name, z.name, r.description, h.dateStarted, h.dateEnded
                )
                from AccountingHistory h
                join h.student s
                join s.group g
                join g.specialty sp
                join h.reason r
                join r.zone z
                where s.id = :studentId
                order by z.id, s.fullName, h.dateStarted desc
                """;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(hql, ReportRow.class)
                    .setParameter("studentId", studentId)
                    .list();
        }
    }

    private static void requireText(String text, String error) {
        if (text == null || text.isBlank()) {
            throw new ValidationException(error);
        }
    }
}
