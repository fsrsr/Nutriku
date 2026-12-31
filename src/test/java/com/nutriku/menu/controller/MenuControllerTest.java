package com.nutriku.menu.controller;

import com.nutriku.anak.service.AnakAktifResolver;
import com.nutriku.auth.entity.OrangTua;
import com.nutriku.auth.entity.User;
import com.nutriku.auth.repository.UserRepository;
import com.nutriku.menu.service.RekomendasiMenuService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.test.context.support.WithMockUser;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MenuControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AnakAktifResolver anakAktifResolver;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private RekomendasiMenuService rekomendasiMenuService;

    @MockBean
    private Clock clock;

    @Test
    @WithMockUser(username = "orangtua@example.com", roles = "ORANG_TUA")
    void halamanRekomendasiTampilSaatBelumAdaDataAnak() throws Exception {

        when(clock.instant()).thenReturn(Instant.parse("2026-12-30T00:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneId.of("Asia/Jakarta"));

        when(anakAktifResolver.cari(eq("orangtua@example.com"), any()))
                .thenReturn(null);

        OrangTua orangTua = mock(OrangTua.class);

        when(userRepository.findByEmail("orangtua@example.com"))
                .thenReturn(Optional.of((User) orangTua));

        mockMvc.perform(get("/app/menu").accept(MediaType.TEXT_HTML))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(view().name("app/menu"))
                .andExpect(model().attribute("activePage", "menu"))
                .andExpect(model().attribute("judulHalaman", "Rekomendasi Menu"))
                .andExpect(model().attribute("tampilkanMenuIbu", false))
                .andExpect(model().attributeExists("rekomendasi"))
                .andExpect(model().attributeExists("rekomendasiIbu"))
                .andExpect(model().attributeExists("waktuMakanList"))
                .andExpect(model().attributeDoesNotExist("anakAktif"));
    }
}