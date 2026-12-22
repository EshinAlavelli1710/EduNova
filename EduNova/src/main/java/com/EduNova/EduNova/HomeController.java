
package com.EduNova.EduNova;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping(value = "/", produces = "text/html")
    public String home() {
        return "<h1>Welcome to EduNova!</h1>";
    }

    @GetMapping("/register")
    public String registerPage() {
        return """
            <html>
            <body>
                <h2>EduNova Student Registration</h2>
                <a href="/register.html">Open Registration</a>
            </body>
            </html>
            """;
    }
}
