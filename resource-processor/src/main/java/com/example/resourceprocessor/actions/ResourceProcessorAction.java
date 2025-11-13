package com.example.resourceprocessor.actions;

import com.example.avro.ActionType;
import com.example.avro.Event;

/**
 * @author jabkevich
 */
public interface ResourceProcessorAction {

    void execute(Event event);
    ActionType key();
}
