package com.yusbarix.hatchery.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * When the frontend is bundled into this jar (see the frontend-maven-plugin
 * setup in pom.xml), Spring Boot serves it as static content from
 * classpath:/static. That covers the root path and real static files
 * automatically, but a browser refresh/deep-link on a client-side route
 * like /records would otherwise 404 since no such server-side resource
 * exists. This forwards any such top-level route back to index.html so
 * React Router can take over.
 *
 * Excludes "/api/**" (handled by the REST controllers) and "/assets/**"
 * (the built JS/CSS bundles) implicitly, since this only matches a single
 * path segment containing no dot (i.e. not a filename with an extension).
 */
@Controller
public class SpaForwardController {

    @GetMapping("/{path:^(?!api$|assets$)[^.]*$}")
    public String forwardToIndex() {
        return "forward:/index.html";
    }
}
