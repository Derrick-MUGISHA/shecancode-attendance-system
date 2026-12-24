package com.shecancode.attendence.changes;

import com.shecancode.attendence.Attendence.Model.Attendance;
import com.shecancode.attendence.Attendence.Model.AttendanceAlert;
import com.shecancode.attendence.Attendence.Model.AttendanceSession;
import com.shecancode.attendence.Attendence.Model.ParticipantProgress;
import com.shecancode.attendence.auth.model.AppUser;
import com.shecancode.attendence.registration.Model.Cohort;
import com.shecancode.attendence.registration.Model.CohortGroup;
import com.shecancode.attendence.registration.Model.CohortTrack;
import com.shecancode.attendence.registration.Model.Program;
import com.shecancode.attendence.registration.Model.Student;
import com.shecancode.attendence.registration.Model.StudentProfile;
import com.shecancode.attendence.registration.Model.TermsAcceptance;
import com.shecancode.attendence.registration.Model.TrainerCohortAssignment;

import java.util.Locale;
import java.util.Set;

/**
 * The kinds of data a screen can be out of date about, and the entities behind each. Outbox events and
 * sign-in tokens are left out on purpose: they change constantly and nobody sees them.
 */
public enum ChangeTopic {
    STUDENTS(Student.class, StudentProfile.class, TermsAcceptance.class),
    COHORTS(Cohort.class, CohortGroup.class, CohortTrack.class, TrainerCohortAssignment.class),
    PROGRAMS(Program.class),
    USERS(AppUser.class),
    ATTENDANCE(Attendance.class, AttendanceSession.class, AttendanceAlert.class, ParticipantProgress.class);

    private final Set<Class<?>> entities;

    ChangeTopic(Class<?>... entities) {
        this.entities = Set.of(entities);
    }

    /** The topic an entity belongs to, or null for bookkeeping no screen shows. */
    static ChangeTopic of(Class<?> entity) {
        for (ChangeTopic topic : values()) {
            if (topic.entities.contains(entity)) {
                return topic;
            }
        }
        return null;
    }

    String wireName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
