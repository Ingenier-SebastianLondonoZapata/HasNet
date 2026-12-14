package com.hasnet.agendaya.adaptadores.entrada.rest;

import com.hasnet.agendaya.adaptadores.entrada.rest.empresa.ResolutorAcceso;
import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class ConfiguracionWeb implements WebMvcConfigurer {

    private final ResolutorAcceso resolutorAcceso;

    public ConfiguracionWeb(ResolutorAcceso resolutorAcceso) {
        this.resolutorAcceso = resolutorAcceso;
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolutores) {
        resolutores.add(resolutorAcceso);
    }
}
