package com.nutriku.laporan;

import com.nutriku.laporan.entity.StatusGizi;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatusGiziTest {

    @Test
    void batasMinusSatuTepatMasihNormal() {
        assertEquals(StatusGizi.NORMAL, StatusGizi.dariZScore(-1.0));
        assertEquals(StatusGizi.NORMAL, StatusGizi.dariZScore(0.0));
        assertEquals(StatusGizi.NORMAL, StatusGizi.dariZScore(2.5));
    }

    @Test
    void diBawahMinusSatuSampaiMinusDuaWaspada() {
        assertEquals(StatusGizi.WASPADA, StatusGizi.dariZScore(-1.01));
        assertEquals(StatusGizi.WASPADA, StatusGizi.dariZScore(-1.5));
        assertEquals(StatusGizi.WASPADA, StatusGizi.dariZScore(-2.0));
    }

    @Test
    void diBawahMinusDuaBerisiko() {
        assertEquals(StatusGizi.BERISIKO, StatusGizi.dariZScore(-2.01));
        assertEquals(StatusGizi.BERISIKO, StatusGizi.dariZScore(-3.4));
    }

    @Test
    void labelDanCssClassSesuaiDesain() {
        assertEquals("Waspada", StatusGizi.WASPADA.label());
        assertEquals("badge-berisiko", StatusGizi.BERISIKO.cssClass());
        assertEquals("badge-normal", StatusGizi.NORMAL.cssClass());
    }
}
