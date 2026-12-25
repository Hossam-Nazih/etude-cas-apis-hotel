package com.example.hotel.soap;

import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.ws.config.annotation.EnableWs;
import org.springframework.ws.transport.http.MessageDispatcherServlet;
import org.springframework.ws.wsdl.wsdl11.DefaultWsdl11Definition;
import org.springframework.xml.xsd.SimpleXsdSchema;
import org.springframework.ws.server.endpoint.adapter.GenericMarshallingMethodEndpointAdapter;

@Configuration
@EnableWs
@Profile("soap")
public class SoapConfig {
    @Bean
    public ServletRegistrationBean<MessageDispatcherServlet> messageDispatcherServlet(ApplicationContext ctx) {
        MessageDispatcherServlet servlet = new MessageDispatcherServlet();
        servlet.setApplicationContext(ctx);
        servlet.setTransformWsdlLocations(true);
        return new ServletRegistrationBean<>(servlet, "/ws/*");
    }
    @Bean(name = "reservations")
    public DefaultWsdl11Definition wsdl(SimpleXsdSchema schema) {
        DefaultWsdl11Definition d = new DefaultWsdl11Definition();
        d.setPortTypeName("ReservationsPort"); d.setLocationUri("/ws"); d.setTargetNamespace(Messages.NS); d.setSchema(schema);
        return d;
    }
    @Bean public SimpleXsdSchema reservationsSchema() { return new SimpleXsdSchema(new ClassPathResource("xsd/reservations.xsd")); }
    @Bean public Jaxb2Marshaller marshaller() { Jaxb2Marshaller m = new Jaxb2Marshaller(); m.setClassesToBeBound(Messages.CreateReq.class, Messages.CreateResp.class, Messages.GetReq.class, Messages.GetResp.class, Messages.UpdateReq.class, Messages.UpdateResp.class, Messages.DeleteReq.class, Messages.DeleteResp.class); return m; }
    @Bean public GenericMarshallingMethodEndpointAdapter endpointAdapter(Jaxb2Marshaller m) { GenericMarshallingMethodEndpointAdapter a = new GenericMarshallingMethodEndpointAdapter(); a.setMarshaller(m); a.setUnmarshaller(m); return a; }
}
