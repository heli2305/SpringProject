package com.example.demo.config;

import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TomcatJSPConfiguration {

    @Bean
    public WebServerFactoryCustomizer<WebServerFactory> staticResourceCustomizer() {
        return factory -> {
            if (factory instanceof TomcatServletWebServerFactory tomcatFactory) {
                tomcatFactory.addContextCustomizers(context -> {
                    context.addLifecycleListener(new JSPStaticResourceConfigurer(context));
                    // Required on Tomcat 11+ so SiteMesh response wrapper can write decorated JSP output after MVC forward
                    context.setSuspendWrappedResponseAfterForward(false);
                });
            }
        };
    }
}
