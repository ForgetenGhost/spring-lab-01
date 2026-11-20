package kz.iitu.springlab.web.admin;

import kz.iitu.springlab.security.AppUser;
import kz.iitu.springlab.security.AppUserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AppUserRepository users;

    public AdminController(AppUserRepository users) {
        this.users = users;
    }

    @GetMapping
    public String listUsers(Model model) {
        model.addAttribute("users", users.findAll());
        return "admin/users";
    }

    @PostMapping("/unlock/{id}")
    public String unlockUser(@PathVariable Long id) {
        users.findById(id).ifPresent(u -> {
            u.setAccountNonLocked(true);
            u.setFailedAttempts(0);
            users.save(u);
        });
        return "redirect:/admin";
    }
}
