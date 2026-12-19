package com.clinicbooking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import com.clinicbooking.appointment.Appointment;
import com.clinicbooking.appointment.AppointmentRepository;
import com.clinicbooking.appointment.AppointmentStatus;
import com.clinicbooking.doctor.Doctor;
import com.clinicbooking.doctor.DoctorRepository;
import com.clinicbooking.doctor.Slot;
import com.clinicbooking.doctor.SlotRepository;
import com.clinicbooking.user.Role;
import com.clinicbooking.user.User;
import com.clinicbooking.user.UserRepository;

/** Runs the real Flyway migration on PostgreSQL and checks the rules it puts in the database. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class SchemaTests {

    @Autowired UserRepository users;
    @Autowired DoctorRepository doctors;
    @Autowired SlotRepository slots;
    @Autowired AppointmentRepository appointments;

    @Test
    void aSlotCannotHoldTwoLiveAppointmentsButCanBeRebookedAfterCancel() {
        User asha = users.save(new User("Asha", "asha@example.com", "hash", Role.PATIENT));
        User ravi = users.save(new User("Ravi", "ravi@example.com", "hash", Role.PATIENT));
        Doctor doctor = doctors.save(new Doctor("Dr Mehta", "General practice"));
        Instant start = Instant.now().plus(1, ChronoUnit.DAYS).truncatedTo(ChronoUnit.HOURS);
        Slot slot = slots.save(new Slot(doctor, start, start.plus(30, ChronoUnit.MINUTES)));

        appointments.saveAndFlush(new Appointment(slot, asha, null));

        assertThatThrownBy(() -> appointments.saveAndFlush(new Appointment(slot, ravi, null)))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void aCancelledSlotCanBeBookedAgain() {
        User asha = users.save(new User("Asha", "asha2@example.com", "hash", Role.PATIENT));
        User ravi = users.save(new User("Ravi", "ravi2@example.com", "hash", Role.PATIENT));
        Doctor doctor = doctors.save(new Doctor("Dr Rao", "Dermatology"));
        Instant start = Instant.now().plus(2, ChronoUnit.DAYS).truncatedTo(ChronoUnit.HOURS);
        Slot slot = slots.save(new Slot(doctor, start, start.plus(30, ChronoUnit.MINUTES)));

        Appointment first = appointments.saveAndFlush(new Appointment(slot, asha, null));
        first.changeStatus(AppointmentStatus.CANCELLED);
        appointments.saveAndFlush(first);

        Appointment second = appointments.saveAndFlush(new Appointment(slot, ravi, null));
        assertThat(second.getId()).isNotNull();
    }

    @Test
    void aSlotMustEndAfterItStarts() {
        Doctor doctor = doctors.save(new Doctor("Dr Iyer", "Paediatrics"));
        Instant start = Instant.now().truncatedTo(ChronoUnit.HOURS);

        assertThatThrownBy(() -> slots.saveAndFlush(new Slot(doctor, start, start.minus(5, ChronoUnit.MINUTES))))
            .isInstanceOf(DataIntegrityViolationException.class);
    }
}
