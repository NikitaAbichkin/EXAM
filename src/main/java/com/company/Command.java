package com.company;

// Паттерн Command: контроллер вызывает любую команду одинаково, не зная её устройства.
// Возвращает null, если всё хорошо, иначе текст ошибки.
public interface Command {
    String execute();
}
