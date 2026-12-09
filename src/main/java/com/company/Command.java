package com.company;

import java.io.PrintWriter;

// Паттерн Command: сервер вызывает любую команду одинаково, не зная её устройства
public interface Command {
    void execute(PrintWriter out);
}
