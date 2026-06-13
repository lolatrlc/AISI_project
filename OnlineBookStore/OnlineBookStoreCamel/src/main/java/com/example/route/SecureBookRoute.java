package com.example.route;

import com.example.config.AppConfig;
import com.example.config.CamelSecurityPolicies;
import org.apache.camel.CamelAuthorizationException;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.component.spring.security.SpringSecurityAuthorizationPolicy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class SecureBookRoute extends RouteBuilder {

    //injection of admin politics ==> only ROLE_ADMIN can pass .policy(adminPolicy) verification
    private final SpringSecurityAuthorizationPolicy adminPolicy;

    public SecureBookRoute(
            @Qualifier(CamelSecurityPolicies.ADMIN_POLICY)
            SpringSecurityAuthorizationPolicy adminPolicy) {
        this.adminPolicy = adminPolicy;
    }

    @Override
    public void configure() {

        //handling of autorisation errors
        onException(CamelAuthorizationException.class)
                .handled(true)
                .log("Authorization denied for ${header.CamelHttpUrl} " +
                        "— user does not have ROLE_ADMIN")
                .setHeader(Exchange.HTTP_RESPONSE_CODE, constant(403))
                .setHeader(Exchange.CONTENT_TYPE, constant("application/json"))
                .setBody(constant(
                        "{\"error\":\"forbidden\"," +
                                "\"reason\":\"ROLE_ADMIN required to access this endpoint\"}"));

        //secured route :  GET /camel/books/admin/all-titles ==> returns books' titles for the admins
        from("platform-http:/camel/books/admin/all-titles?httpMethodRestrict=GET")
                .routeId("secure-admin-books")
                .log("Admin request received for GET /camel/books/admin/all-titles")

                // .policy() ==> applies security policy of camel
                .policy(adminPolicy)

                .log("ADMIN access granted — fetching all books from backend")
                .setHeader(Exchange.HTTP_METHOD, constant("GET"))
                .setHeader("Authorization", constant(AppConfig.JWT_TOKEN))
                .to(AppConfig.BASE_URL + "?bridgeEndpoint=true")
                .log("Secure route completed with status: " +
                        "${header.CamelHttpResponseCode}");
    }
}