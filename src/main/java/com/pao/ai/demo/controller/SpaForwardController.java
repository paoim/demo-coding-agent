package com.pao.ai.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaForwardController {

    /**
     * Forwards all non-API, extensionless routes to index.html so React Router
     * (or client-side URL paths like /tasks/{id}) handles browser refreshes cleanly.
     */
    @GetMapping(value = {
            "/{path:^(?!api$)[^\\.]*}",
            "/{path:^(?!api$)[^\\.]*}/**"
    })
    public String forwardSpaRoutes() {
        return "forward:/index.html";
    }
}

