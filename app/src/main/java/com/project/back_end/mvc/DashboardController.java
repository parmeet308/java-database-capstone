package com.project.back_end.mvc;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.project.back_end.services.Service;

/**
 * MVC controller for the Thymeleaf dashboards.
 * It returns view names (HTML pages), not JSON.
 * A dashboard is shown only if the token in the URL is valid for that role;
 * otherwise the user is sent back to the role selection page ("/").
 */
@Controller
public class DashboardController {

    @Autowired
    private Service service; // shared service that validates tokens

    /** GET /adminDashboard/{token} → templates/admin/adminDashboard.html */
    @GetMapping("/adminDashboard/{token}")
    public String adminDashboard(@PathVariable String token) {
        Map<String, String> errors = service.validateToken(token, "admin").getBody();
        if (errors == null || errors.isEmpty()) {
            return "admin/adminDashboard";
        }
        return "redirect:/";
    }

    /** GET /doctorDashboard/{token} → templates/doctor/doctorDashboard.html */
    @GetMapping("/doctorDashboard/{token}")
    public String doctorDashboard(@PathVariable String token) {
        Map<String, String> errors = service.validateToken(token, "doctor").getBody();
        if (errors == null || errors.isEmpty()) {
            return "doctor/doctorDashboard";
        }
        return "redirect:/";
    }
}
