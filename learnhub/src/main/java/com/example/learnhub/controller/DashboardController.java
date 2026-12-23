
package com.example.learnhub.controller;
import com.example.learnhub.service.NotificationService;
import com.example.learnhub.repository.UserRepository;
import com.example.learnhub.entity.User;
import com.example.learnhub.entity.User;
import com.example.learnhub.repository.UserRepository;
import com.example.learnhub.repository.CourseRepository;
import com.example.learnhub.repository.ContactRepository;
import com.example.learnhub.repository.LessonRepository;
import com.example.learnhub.repository.QuizRepository;
import com.example.learnhub.repository.EnrollmentRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.Authentication;

@Controller
public class DashboardController {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final ContactRepository contactRepository;
    private final LessonRepository lessonRepository;
    private final QuizRepository quizRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final NotificationService notificationService;

    public DashboardController(
            UserRepository userRepository,
            CourseRepository courseRepository,
            ContactRepository contactRepository,
            EnrollmentRepository enrollmentRepository,
            LessonRepository lessonRepository,
            QuizRepository quizRepository,
            NotificationService notificationService) {

        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.contactRepository = contactRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.lessonRepository = lessonRepository;
        this.quizRepository = quizRepository;
        this.notificationService = notificationService;
        
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        model.addAttribute("fullName", user.getFullName());
        model.addAttribute("role", user.getRole());

        if ("ADMIN".equalsIgnoreCase(user.getRole())) {

            model.addAttribute("totalStudents",
                    userRepository.countByRole("STUDENT"));

            model.addAttribute("totalInstructors",
                    userRepository.countByRole("INSTRUCTOR"));

            model.addAttribute("totalCourses",
                    courseRepository.count());

            model.addAttribute("totalMessages",
                    contactRepository.count());

            model.addAttribute("activeUsers",
                    userRepository.countByActiveTrue());

            model.addAttribute("inactiveUsers",
                    userRepository.countByActiveFalse());

            model.addAttribute("unreadCount",
                notificationService.getUnreadCount(user));

            return "admin-dashboard";
        }

        if ("INSTRUCTOR".equalsIgnoreCase(user.getRole())) {

            String instructorEmail = user.getEmail();

            model.addAttribute("totalCourses",
                    courseRepository.countByInstructor(instructorEmail));

            model.addAttribute("totalEnrollments",
                    enrollmentRepository.countByCourse_Instructor(instructorEmail));

            model.addAttribute("totalLessons",
                    lessonRepository.countByCourse_Instructor(instructorEmail));

            model.addAttribute("totalQuizzes",
                    quizRepository.countByCourse_Instructor(instructorEmail));
        }

        return "dashboard";
    }
}
