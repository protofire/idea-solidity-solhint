package com.AnisimovStas.solhintonwrite;

import com.intellij.openapi.components.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;


@Service(Service.Level.APP)
@State(name = "SolhintSettings", storages = @Storage("solhint_settings.xml"))
public final class SolhintSettings implements PersistentStateComponent<SolhintSettings.State> {

    static class State {
        public String solhintPath = "";
        public String nodePath = "";
    }

    private State myState = new State();

    public static SolhintSettings getInstance() {
        return ServiceManager.getService(SolhintSettings.class);
    }

    @Nullable
    @Override
    public State getState() {
        return myState;
    }

    @Override
    public void loadState(@NotNull State state) {
        myState = state;
    }

    public String getSolhintPath() {
        return myState.solhintPath;
    }

    public void setSolhintPath(String path) {
        myState.solhintPath = path;
    }

    public String getNodePath() {
        return myState.nodePath;
    }

    public void setNodePath(String path) {
        myState.nodePath = path;
    }
}
