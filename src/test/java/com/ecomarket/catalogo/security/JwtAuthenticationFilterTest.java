package com.ecomarket.catalogo.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.Enumeration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class JwtAuthenticationFilterTest {

    @Mock
    private JwtProvider jwtProvider;

    @InjectMocks
    private JwtAuthenticationFilter filter;

    @Mock
    private FilterChain filterChain;

    // ─── RUTAS DE DOCUMENTACIÓN Y GET PÚBLICOS (BRANCH COVERAGE) ───────────────────

    @Test
    void doFilterInternal_RutasSwaggerYDocs_pasaSinValidarToken() throws Exception {
        String[] paths = {"/api-docs/openapi.json", "/swagger-ui/index.html", "/doc/swagger-ui.html"};
        for (String path : paths) {
            MockHttpServletRequest request = new MockHttpServletRequest("GET", path);
            MockHttpServletResponse response = new MockHttpServletResponse();
            filter.doFilterInternal(request, response, filterChain);
            verify(filterChain, atLeastOnce()).doFilter(request, response);
        }
        verifyNoInteractions(jwtProvider);
    }

    @Test
    void doFilterInternal_GetProductosPublico_pasaSinValidarSiNoHayToken() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/productos");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtProvider);
    }

    @Test
    void doFilterInternal_GetProductosConTokenValido_envuelveHeaders() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/productos");
        request.addHeader("Authorization", "Bearer token-ok");
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(jwtProvider.validarToken("token-ok")).thenReturn(true);
        when(jwtProvider.obtenerRol("token-ok")).thenReturn("CLIENTE");
        when(jwtProvider.obtenerIdUsuario("token-ok")).thenReturn(10L);

        filter.doFilterInternal(request, response, filterChain);

        ArgumentCaptor<HttpServletRequest> captor = ArgumentCaptor.forClass(HttpServletRequest.class);
        verify(filterChain).doFilter(captor.capture(), eq(response));
        assertEquals("CLIENTE", captor.getValue().getHeader("X-Rol-Usuario"));
        assertEquals("10", captor.getValue().getHeader("X-Id-Usuario"));
    }

    @Test
    void doFilterInternal_GetProductosConTokenInvalido_pasaSinEnvolver() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/productos");
        request.addHeader("Authorization", "Bearer token-invalido-en-get");
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(jwtProvider.validarToken("token-invalido-en-get")).thenReturn(false);

        filter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
    }

    // ─── CASOS EXIGIDOS: 1. TOKEN AUSENTE -> 401 ───────────────────────────────────

    @Test
    void doFilterInternal_TokenAusenteEnMutacion_retorna401() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/productos");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilterInternal(request, response, filterChain);

        assertEquals(HttpStatus.UNAUTHORIZED.value(), response.getStatus());
        assertTrue(response.getContentAsString().contains("Debe autenticarse enviando un token JWT"));
        verifyNoInteractions(filterChain);
    }

    @Test
    void doFilterInternal_TokenEnBlancoEnMutacion_retorna401() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/productos");
        request.addHeader("X-Token-Usuario", "   ");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilterInternal(request, response, filterChain);

        assertEquals(HttpStatus.UNAUTHORIZED.value(), response.getStatus());
        verifyNoInteractions(filterChain);
    }

    // ─── CASOS EXIGIDOS: 2. TOKEN CON FIRMA INVÁLIDA / MALFORMADO -> 401 ───────────

    @Test
    void doFilterInternal_TokenInvalidoEnMutacion_retorna401() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/productos");
        request.addHeader("Authorization", "Bearer token-malformado-falso");
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(jwtProvider.validarToken("token-malformado-falso")).thenReturn(false);

        filter.doFilterInternal(request, response, filterChain);

        assertEquals(HttpStatus.UNAUTHORIZED.value(), response.getStatus());
        assertTrue(response.getContentAsString().contains("Token JWT inválido o expirado"));
        verifyNoInteractions(filterChain);
    }

    // ─── CASOS EXIGIDOS: 3. TOKEN EXPIRADO -> 401 ──────────────────────────────────

    @Test
    void doFilterInternal_TokenExpiradoEnMutacion_retorna401() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/productos");
        request.addHeader("Authorization", "Bearer token.expirado.ms-catalogo");
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(jwtProvider.validarToken("token.expirado.ms-catalogo")).thenReturn(false);

        filter.doFilterInternal(request, response, filterChain);

        assertEquals(HttpStatus.UNAUTHORIZED.value(), response.getStatus());
        assertTrue(response.getContentAsString().contains("Token JWT inválido o expirado"));
        verifyNoInteractions(filterChain);
    }

    // ─── CASOS EXIGIDOS: 4. TOKEN VÁLIDO PERO ROL INSUFICIENTE -> 403 ──────────────

    @Test
    void doFilterInternal_TokenValidoRolInsuficienteEnMutacion_retorna403() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/productos");
        request.addHeader("Authorization", "Bearer token-cliente");
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(jwtProvider.validarToken("token-cliente")).thenReturn(true);
        when(jwtProvider.obtenerRol("token-cliente")).thenReturn("CLIENTE");

        filter.doFilterInternal(request, response, filterChain);

        assertEquals(HttpStatus.FORBIDDEN.value(), response.getStatus());
        assertTrue(response.getContentAsString().contains("No tiene permisos para modificar productos o categorías"));
        verifyNoInteractions(filterChain);
    }

    // ─── CASOS EXIGIDOS: 5. TOKEN VÁLIDO, ROL CLIENTE, ACCEDIENDO A OTRO USUARIO (IDOR) -> 403 ───
    // En ms-catalogo, un CLIENTE no puede hacer mutaciones (POST/PUT/DELETE) sobre productos o categorías independientemente del ID, lo cual ya se valida al rechazar con 403 por rol insuficiente o por regla de reseña.

    @Test
    void doFilterInternal_ProteccionMutacionCatalogo_RolCliente_retorna403() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("PUT", "/api/categorias/5");
        request.addHeader("Authorization", "Bearer token-cliente-idor");
        MockHttpServletResponse response = new MockHttpServletResponse();

        when(jwtProvider.validarToken("token-cliente-idor")).thenReturn(true);
        when(jwtProvider.obtenerRol("token-cliente-idor")).thenReturn("CLIENTE");

        filter.doFilterInternal(request, response, filterChain);

        assertEquals(HttpStatus.FORBIDDEN.value(), response.getStatus());
        verifyNoInteractions(filterChain);
    }

    // ─── CASOS EXIGIDOS: 6. TOKEN VÁLIDO, ROL Y DUEÑO CORRECTOS -> PASA (200 / doFilter) ───

    @Test
    void doFilterInternal_TokenValidoRolPermitidoEnMutacion_Exito() throws Exception {
        String[] rolesPermitidos = {"EMPLEADO", "GERENTE", "ADMINISTRADOR", "SISTEMA"};
        for (String rol : rolesPermitidos) {
            MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/productos");
            request.addHeader("X-Token-Usuario", "Bearer token-" + rol);
            MockHttpServletResponse response = new MockHttpServletResponse();

            when(jwtProvider.validarToken("token-" + rol)).thenReturn(true);
            when(jwtProvider.obtenerRol("token-" + rol)).thenReturn(rol);
            when(jwtProvider.obtenerIdUsuario("token-" + rol)).thenReturn(2L);

            filter.doFilterInternal(request, response, filterChain);
            verify(filterChain, atLeastOnce()).doFilter(any(HttpServletRequest.class), eq(response));
        }
    }

    @Test
    void doFilterInternal_PruebasExtraerTokenYWrapRequest_Combinaciones() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("POST", "/api/resenas");
        req.addHeader("X-Token-Usuario", "token-puro-sin-bearer");
        req.addHeader("Otro-Header", "valor-extra");
        MockHttpServletResponse res = new MockHttpServletResponse();

        when(jwtProvider.validarToken("token-puro-sin-bearer")).thenReturn(true);
        when(jwtProvider.obtenerRol("token-puro-sin-bearer")).thenReturn("CLIENTE");
        when(jwtProvider.obtenerIdUsuario("token-puro-sin-bearer")).thenReturn(null);

        filter.doFilterInternal(req, res, filterChain);

        ArgumentCaptor<HttpServletRequest> captor = ArgumentCaptor.forClass(HttpServletRequest.class);
        verify(filterChain).doFilter(captor.capture(), eq(res));
        HttpServletRequest wrapped = captor.getValue();
        assertEquals("CLIENTE", wrapped.getHeader("X-Rol-Usuario"));
        assertNull(wrapped.getHeader("X-Id-Usuario"));
        assertEquals("valor-extra", wrapped.getHeader("Otro-Header"));
        Enumeration<String> headers = wrapped.getHeaders("X-Rol-Usuario");
        assertTrue(headers.hasMoreElements());
        assertEquals("CLIENTE", headers.nextElement());
        Enumeration<String> headersId = wrapped.getHeaders("X-Id-Usuario");
        assertFalse(headersId.hasMoreElements());
        assertNotNull(wrapped.getHeaderNames());
    }
}
