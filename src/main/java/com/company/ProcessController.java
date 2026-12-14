package com.company;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

// REST-API для фронта. Один браузер = один процесс (по id сессии).
@RestController
@RequestMapping("/api")
public class ProcessController {

    // Много потоков -> потокобезопасная карта
    private final Map<String, ClientProcess> sessions = new ConcurrentHashMap<>();

    // То, что видит фронт
    public record StateView(String sessionId, int step, Map<String, Integer> actions, String error) {
    }

    // 1. Новый клиент: запускаем процесс по актуальной схеме
    @PostMapping("/start")
    public StateView start() {
        String id = UUID.randomUUID().toString();
        ClientProcess process = Executor.getInstance().newProcess();
        sessions.put(id, process);
        return view(id, process, null);
    }

    // 2. Текущее состояние (чтобы страница обновилась после F5)
    @GetMapping("/{id}")
    public StateView state(@PathVariable String id) {
        return view(id, find(id), null);
    }

    // 3. Отправить событие
    @PostMapping("/{id}/event")
    public StateView event(@PathVariable String id, @RequestBody Map<String, String> body) {
        ClientProcess process = find(id);
        Command command = new WorkCommand(process, body.getOrDefault("event", "").trim());
        return view(id, process, command.execute());
    }

    // 4. Загрузить новую схему (текст). Старые сессии не трогаем.
    @PutMapping(value = "/schema", consumes = "text/plain")
    public Map<String, String> reload(@RequestBody String text) {
        Command command = new ReloadCommand(text.lines().toList());
        String error = command.execute();
        return Map.of("error", error == null ? "" : error);
    }

    private ClientProcess find(String id) {
        ClientProcess process = sessions.get(id);
        if (process == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Сессия не найдена");
        }
        return process;
    }

    private StateView view(String id, ClientProcess process, String error) {
        synchronized (process) {
            return new StateView(id, process.getCurrentStep(), new TreeMap<>(process.getActions()), error);
        }
    }
}
