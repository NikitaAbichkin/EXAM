package com.company;

import java.util.Map;

public class ClientProcess {
    Rules rules;
    Integer  current;
    public ClientProcess(Rules rules){
        current  = 1 ;
        this.rules = rules;
    }

    // Паттерн Prototype: копия процесса с той же схемой и тем же состоянием
    public ClientProcess copy() {
        ClientProcess clone = new ClientProcess(this.rules);
        clone.current = this.current;
        return clone;
    }

    public Integer getCurrent() {
        return current;
    }

    public boolean work(String  event){

        Map<String, Integer> doings = rules.getRulesFromFile().get(current);//{login:1,exit:2}

        if( doings ==  null)
            return   false;

        Integer nextStep = doings.get(event);
        if(  nextStep == null)
            return false;
        current  =  nextStep;
        return  true;
    }
    public Map<String, Integer> getActions() {
        // getOrDefault: если для этапа нет строк, вернётся пустая map вместо null
        return rules.getRulesFromFile().getOrDefault(current, Map.of());
    }
}
