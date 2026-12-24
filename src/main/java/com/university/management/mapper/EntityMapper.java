package com.university.management.mapper;

import com.university.management.dto.response.Responses.*;
import com.university.management.entity.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EntityMapper {

    @Mapping(target = "role", source = "role.name")
    UserResponse toUserResponse(User user);

    @Mapping(target = "headFacultyId", source = "head.id")
    @Mapping(target = "headFacultyName", source = "head.user.fullName")
    DepartmentResponse toDepartmentResponse(Department department);

    AcademicSessionResponse toSessionResponse(AcademicSession session);

    @Mapping(target = "academicSessionId", source = "academicSession.id")
    @Mapping(target = "academicSessionName", source = "academicSession.name")
    SemesterResponse toSemesterResponse(Semester semester);

    @Mapping(target = "departmentId", source = "department.id")
    @Mapping(target = "departmentName", source = "department.name")
    @Mapping(target = "semesterId", source = "semester.id")
    @Mapping(target = "semesterName", source = "semester.name")
    @Mapping(target = "enrolledCount", ignore = true)
    CourseResponse toCourseResponse(Course course);

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "fullName", source = "user.fullName")
    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "phone", source = "user.phone")
    @Mapping(target = "status", source = "user.status")
    @Mapping(target = "departmentId", source = "department.id")
    @Mapping(target = "departmentName", source = "department.name")
    StudentResponse toStudentResponse(Student student);

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "fullName", source = "user.fullName")
    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "phone", source = "user.phone")
    @Mapping(target = "status", source = "user.status")
    @Mapping(target = "departmentId", source = "department.id")
    @Mapping(target = "departmentName", source = "department.name")
    FacultyResponse toFacultyResponse(Faculty faculty);

    @Mapping(target = "facultyId", source = "faculty.id")
    @Mapping(target = "facultyName", source = "faculty.user.fullName")
    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "courseCode", source = "course.code")
    @Mapping(target = "courseTitle", source = "course.title")
    @Mapping(target = "departmentName", source = "course.department.name")
    FacultyCourseResponse toFacultyCourseResponse(FacultyCourse fc);

    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "studentName", source = "student.user.fullName")
    @Mapping(target = "enrollmentNumber", source = "student.enrollmentNumber")
    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "courseCode", source = "course.code")
    @Mapping(target = "courseTitle", source = "course.title")
    @Mapping(target = "credits", source = "course.credits")
    @Mapping(target = "semesterId", source = "semester.id")
    @Mapping(target = "semesterName", source = "semester.name")
    EnrollmentResponse toEnrollmentResponse(Enrollment enrollment);

    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "studentName", source = "student.user.fullName")
    @Mapping(target = "enrollmentNumber", source = "student.enrollmentNumber")
    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "courseCode", source = "course.code")
    @Mapping(target = "courseTitle", source = "course.title")
    @Mapping(target = "markedByFacultyName", source = "markedByFaculty.user.fullName")
    AttendanceResponse toAttendanceResponse(Attendance attendance);

    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "studentName", source = "student.user.fullName")
    @Mapping(target = "enrollmentNumber", source = "student.enrollmentNumber")
    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "courseCode", source = "course.code")
    @Mapping(target = "courseTitle", source = "course.title")
    @Mapping(target = "credits", source = "course.credits")
    @Mapping(target = "semesterId", source = "semester.id")
    @Mapping(target = "semesterName", source = "semester.name")
    @Mapping(target = "updatedByFacultyName", source = "updatedByFaculty.user.fullName")
    MarksResponse toMarksResponse(Marks marks);

    @Mapping(target = "marksId", source = "marks.id")
    MarksHistoryResponse toMarksHistoryResponse(MarksHistory history);

    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "courseCode", source = "course.code")
    @Mapping(target = "courseTitle", source = "course.title")
    @Mapping(target = "facultyId", source = "faculty.id")
    @Mapping(target = "facultyName", source = "faculty.user.fullName")
    AssignmentResponse toAssignmentResponse(Assignment assignment);

    @Mapping(target = "assignmentId", source = "assignment.id")
    @Mapping(target = "assignmentTitle", source = "assignment.title")
    @Mapping(target = "studentId", source = "student.id")
    @Mapping(target = "studentName", source = "student.user.fullName")
    @Mapping(target = "enrollmentNumber", source = "student.enrollmentNumber")
    SubmissionResponse toSubmissionResponse(Submission submission);

    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "courseCode", source = "course.code")
    @Mapping(target = "courseTitle", source = "course.title")
    @Mapping(target = "facultyId", source = "faculty.id")
    @Mapping(target = "facultyName", source = "faculty.user.fullName")
    TimetableResponse toTimetableResponse(Timetable timetable);

    @Mapping(target = "authorName", source = "author.fullName")
    @Mapping(target = "courseId", source = "course.id")
    @Mapping(target = "courseCode", source = "course.code")
    AnnouncementResponse toAnnouncementResponse(Announcement announcement);

    AuditLogResponse toAuditLogResponse(AuditLog log);

    UniversitySettingResponse toSettingResponse(UniversitySetting setting);
}
