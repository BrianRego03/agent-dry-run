package com.example.agentdryrun.controller;

import com.example.agentdryrun.config.JwtConfig;
import com.example.agentdryrun.config.SecurityConfig;
import com.example.agentdryrun.entity.Role;
import com.example.agentdryrun.entity.User;
import com.example.agentdryrun.mappers.UserMapperImpl;
import com.example.agentdryrun.repository.UserRepository;
import com.example.agentdryrun.service.JwtService;
import com.example.agentdryrun.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, UserMapperImpl.class})
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private JwtConfig jwtConfig;

    @MockitoBean
    private UserDetailsService userDetailsService;

    private Authentication userAuth(int userId, Role role) {
        return new UsernamePasswordAuthenticationToken(
                userId,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + role.name()))
        );
    }

    @Test
    void fetchMe_whenAuthenticated_returnsUserDtoWithRole() throws Exception {
        User user = new User("Alice", "alice@example.com", "encoded");
        ReflectionTestUtils.setField(user, "id", 42);
        user.setRole(Role.ADMIN);

        when(userService.getById(42)).thenReturn(user);

        mockMvc.perform(get("/auth/me")
                        .with(authentication(userAuth(42, Role.ADMIN))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user_id").value(42))
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.email").value("alice@example.com"))
                .andExpect(jsonPath("$.role").value("ADMIN"));

        verify(userService).getById(42);
    }

    @Test
    void fetchMe_whenUserNotFound_returnsNotFound() throws Exception {
        when(userService.getById(99)).thenReturn(null);

        mockMvc.perform(get("/auth/me")
                        .with(authentication(userAuth(99, Role.USER))))
                .andExpect(status().isNotFound());

        verify(userService).getById(99);
    }

    @Test
    void fetchMe_whenUnauthenticated_returnsUnauthorized() throws Exception {
        mockMvc.perform(get("/auth/me"))
                .andExpect(status().isUnauthorized());
    }
}
