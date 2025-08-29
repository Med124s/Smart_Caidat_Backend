package net.benyghil.smartcaidatbackend.shared.authentication.infrastructure.primary;

import net.benyghil.smartcaidatbackend.shared.authentication.application.AuthenticatedUser;
import org.springframework.core.convert.converter.Converter;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import java.util.Collection;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/*
* Converter<Jwt, AbstractAuthenticationToken> : une interface fonctionnelle qui transforme
*  un Jwt en AbstractAuthenticationToken (ex: JwtAuthenticationToken).*/
/*
*   Converter<Jwt, AbstractAuthenticationToken>: Permet à Spring de savoir comment transformer un token JWT en Authentication
* */
public class KeycloakJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {
    /*
    * Cette méthode est appelée automatiquement quand Spring reçoit un JWT.
        source est le token JWT signé et déjà validé.*/

    /*JwtAuthenticationToken: Crée l'objet d’authentification Spring*/
    /*JwtGrantedAuthoritiesConverter: Convertit les scopes standards*/
    /*extractResourceRoles: Extrait les rôles Keycloak (resource_access)*/
    @Override
    public AbstractAuthenticationToken convert(@NonNull Jwt source) {
        return new JwtAuthenticationToken(source,
                Stream.concat(new JwtGrantedAuthoritiesConverter().convert(source).stream(),
                        extractResourceRoles(source).stream()).collect(Collectors.toSet()));
    }

    private Collection<? extends GrantedAuthority> extractResourceRoles(Jwt jwt) {
        return AuthenticatedUser.extractRolesFromToken(jwt).stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toSet());
    }
}

