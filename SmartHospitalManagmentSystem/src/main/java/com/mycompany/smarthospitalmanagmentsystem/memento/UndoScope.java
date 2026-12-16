package com.mycompany.smarthospitalmanagmentsystem.memento;
import com.mycompany.smarthospitalmanagmentsystem.memento.originator.*;

import java.util.ArrayList;
import java.util.List;

public class UndoScope {

    private final List<Runnable> undoActions = new ArrayList<>();

    public <M> void capture(Originator<M> originator) {
        M savedState = originator.saveState();

        undoActions.add(() -> originator.restoreState(savedState));
    }

    public void undo() {
        for (int i = undoActions.size() - 1; i >= 0; i--) {
            undoActions.get(i).run();
        }

        undoActions.clear();
    }

    public void commit() {
        undoActions.clear();
    }
}
