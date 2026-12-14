package com.company;

import java.util.Map;

// Один "процесс" = один клиент со своим текущим этапом.
// Паттерн Prototype: новый процесс создаётся копированием базового (copy()).
public class ClientProcess {
    private final Rules rules;
    private Integer currentStep = 1;

    public ClientProcess(Rules rules) {
        this.rules = rules;
    }

    // Prototype: клон держит ту же схему и тот же этап
    public ClientProcess copy() {
        ClientProcess clone = new ClientProcess(this.rules);
        clone.currentStep = this.currentStep;
        return clone;
    }

    // Пробуем выполнить событие. false, если на этом этапе такого события нет
    public boolean work(String event) {
        Integer nextStep = rules.getActions(currentStep).get(event);
        if (nextStep == null) {
            return false;
        }
        currentStep = nextStep;
        return true;
    }

    public Map<String, Integer> getActions() {
        return rules.getActions(currentStep);
    }

    public Integer getCurrentStep() {
        return currentStep;
    }
}
