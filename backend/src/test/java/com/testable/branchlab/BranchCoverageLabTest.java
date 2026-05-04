package com.testable.branchlab;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Covers many but not all {@link BranchCoverageLab} paths so JaCoCo reports missed branches &gt; 0.
 * Deliberately untested or lightly tested:
 * priorityTier null/P4/default edge,
 * moisturePct saturated + invalid negative,
 * httpVerbBucket nil + PATCH/other,
 * latencyBucket invalid + timeout-risk,
 * hexValue upper hex + invalid,
 * triFlag several combos,
 * backoffMs default branch,
 * popGrowth flat + shrinking,
 * shiftCode default arm,
 * ipv4RoughClass E-ish + bad,
 * zoneHit overlap + blue + outside.
 */
class BranchCoverageLabTest {

    @Test
    void priorityTier_known() {
        assertEquals("critical", BranchCoverageLab.priorityTier("P1"));
        assertEquals("high", BranchCoverageLab.priorityTier("P2"));
        assertEquals("medium", BranchCoverageLab.priorityTier("P3"));
    }

    @Test
    void moisturePct_midBands() {
        assertEquals("arid", BranchCoverageLab.moisturePct(5));
        assertEquals("dry", BranchCoverageLab.moisturePct(25));
        assertEquals("humid", BranchCoverageLab.moisturePct(55));
    }

    @Test
    void httpVerb_readCreateRemove() {
        assertEquals("safe-read", BranchCoverageLab.httpVerbBucket("get"));
        assertEquals("create", BranchCoverageLab.httpVerbBucket("POST"));
        assertEquals("remove", BranchCoverageLab.httpVerbBucket("delete"));
    }

    @Test
    void latency_okBands() {
        assertEquals("instant", BranchCoverageLab.latencyBucket(5));
        assertEquals("fast", BranchCoverageLab.latencyBucket(40));
        assertEquals("slow", BranchCoverageLab.latencyBucket(900));
    }

    @Test
    void hex_lowercaseDigit() {
        assertEquals(9, BranchCoverageLab.hexValue('9'));
        assertEquals(10, BranchCoverageLab.hexValue('a'));
        assertEquals(15, BranchCoverageLab.hexValue('f'));
    }

    @Test
    void triFlag_partialCorners() {
        assertEquals("ABC", BranchCoverageLab.triFlag(true, true, true));
        assertEquals("nnn", BranchCoverageLab.triFlag(false, false, false));
        assertEquals("AnC", BranchCoverageLab.triFlag(true, false, true));
    }

    @Test
    void backoff_lowAttempts() {
        assertEquals("0", BranchCoverageLab.backoffMs(0));
        assertEquals("50", BranchCoverageLab.backoffMs(1));
        assertEquals("400", BranchCoverageLab.backoffMs(3));
    }

    @Test
    void popGrowth_positive() {
        assertEquals("growing", BranchCoverageLab.popGrowth(0.02));
    }

    @Test
    void indexOfDigit_foundAndEmpty() {
        assertEquals(2, BranchCoverageLab.indexOfDigit("ab3"));
        assertEquals(-1, BranchCoverageLab.indexOfDigit(""));
    }

    @Test
    void shiftCode_rotation() {
        assertEquals("weekend", BranchCoverageLab.shiftCode(0));
        assertEquals("early-week", BranchCoverageLab.shiftCode(2));
        assertEquals("pre-weekend", BranchCoverageLab.shiftCode(5));
    }

    @Test
    void ipv4_classes_mid() {
        assertEquals("A-ish", BranchCoverageLab.ipv4RoughClass(10));
        assertEquals("C-ish", BranchCoverageLab.ipv4RoughClass(200));
    }

    @Test
    void zone_greenOnly() {
        assertEquals("green", BranchCoverageLab.zoneHit(15, 10));
    }

    @Test
    void miscAssertions_anchor() {
        assertTrue(BranchCoverageLab.moisturePct(65).length() > 2);
    }
}
