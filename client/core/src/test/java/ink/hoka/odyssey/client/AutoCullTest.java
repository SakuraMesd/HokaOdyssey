package ink.hoka.odyssey.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** 0.90 Выбор обхода секций: проба граф → дерево, решение по числу секций и времени. */
class AutoCullTest {

    @Test
    void decide() {
        assertTrue(AutoCull.decide(800, 3_000_000, 900, 300_000), "космос: дерево рисует почти столько же и в 10 раз быстрее");
        assertFalse(AutoCull.decide(300, 1_000_000, 2_000, 400_000), "стены скрывают очень много (2000 против 300) — граф");
        assertTrue(AutoCull.decide(212, 3_733_000, 381, 97_000), "база: дерево рисует 381 вместо 212 — всё равно дерево (граф 3,7 мс каждый кадр)");
        assertFalse(AutoCull.decide(800, 500_000, 820, 480_000), "дерево не быстрее — граф");
    }

    @Test
    void probeSequence() {
        AutoCull.reset();
        long s = 1_000_000_000L;
        assertFalse(AutoCull.wantTree(0, 0, 0, 2 * s), "проба: сначала граф");
        AutoCull.result(false, 800, 3_000_000);
        assertTrue(AutoCull.wantTree(0, 0, 0, 2 * s + 1), "проба: потом дерево");
        AutoCull.result(true, 850, 300_000);
        assertTrue(AutoCull.usingTree());
        assertTrue(AutoCull.wantTree(0, 0, 0, 2 * s + 2), "до следующей пробы — дерево");
        AutoCull.result(true, 850, 300_000);
        assertFalse(AutoCull.wantTree(5, 0, 0, 2 * s + 3), "сдвиг камеры на 5 секций — новая проба графом");
        AutoCull.result(false, 300, 1_000_000);
        assertTrue(AutoCull.wantTree(5, 0, 0, 2 * s + 4));
        AutoCull.result(true, 2000, 400_000);
        assertFalse(AutoCull.usingTree(), "стены скрывают очень много — граф");
        assertFalse(AutoCull.wantTree(5, 0, 0, 2 * s + 5));
    }
}
