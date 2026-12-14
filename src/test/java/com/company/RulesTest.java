package com.company;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RulesTest {

    @Test
    void parsesLinesAndSkipsBom() {
        Rules r = Rules.parse(List.of("﻿1:login:2", "2:show:2", "2:logout:1", ""));
        assertEquals(Map.of("login", 2), r.getActions(1));
        assertEquals(Map.of("show", 2, "logout", 1), r.getActions(2));
    }

    @Test
    void unknownStateHasNoActions() {
        assertEquals(Map.of(), Rules.parse(List.of("1:login:2")).getActions(5));
    }

    @Test
    void badLineThrows() {
        assertThrows(IllegalArgumentException.class, () -> Rules.parse(List.of("1:login")));
    }

    @Test
    void readsFile() throws IOException {
        assertEquals(Map.of("login", 3), Rules.FarbicSchemaMethod("rules2.txt").getActions(1));
    }

    @Test
    void oldProcessKeepsOldSchemaAfterReload() {
        Executor ex = Executor.getInstance();
        ex.reload(List.of("1:login:2"));
        ClientProcess old = ex.newProcess();
        ex.reload(List.of("1:enter:5"));
        ClientProcess fresh = ex.newProcess();

        assertEquals(true, ex.work(old, "login"));      // старый живёт по старой схеме
        assertEquals(false, ex.work(fresh, "login"));   // новый - по новой
        assertEquals(true, ex.work(fresh, "enter"));
    }
}
