package com.chat.zero.controller;

import com.chat.zero.model.User;
import com.chat.zero.service.ChatService;
import com.chat.zero.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class WebController {

    private final UserService userService;

    private final ChatService chatService;

    public WebController(UserService userService, ChatService chatService) {
        this.userService = userService;
        this.chatService = chatService;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username, HttpSession session, Model model) {
        try {
            User user = userService.findByUsername(username)
                    .orElseGet(() -> {
                        try {
                            return userService.createUser(username);
                        } catch (Exception e) {
                            throw new RuntimeException(e);
                        }
                    });

            session.setAttribute("currentUser", user);
            userService.updateUserActivity(username);
            return "redirect:/chat";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "login";
        }
    }

    @GetMapping("/chat")
    public String chatPage(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("chatRooms", chatService.getAllChatRooms());
        model.addAttribute("onlineUsers", userService.getOnlineUsers());
        return "chat";
    }

    @GetMapping("/room/{roomName}")
    public String roomPage(@PathVariable String roomName, HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/login";
        }

        var room = chatService.getChatRoom(roomName);
        if (room.isEmpty()) {
            return "redirect:/chat";
        }

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("room", room.get());
        model.addAttribute("recentMessages", userService.getRecentMessages(roomName));
        return "room";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser != null) {
            userService.setUserOffline(currentUser.getUsername());
        }
        session.invalidate();
        return "redirect:/";
    }
}
