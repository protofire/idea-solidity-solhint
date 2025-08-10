package com.AnisimovStas.solhintonwrite;

import com.intellij.openapi.options.Configurable;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;

public class SolhintConfigurable implements Configurable {

    private JTextField solhintPathField;
    private JTextField nodePathField;
    private JPanel mainPanel;

    @Nls(capitalization = Nls.Capitalization.Title)
    @Override
    public String getDisplayName() {
        return "Solhint Plugin Settings";
    }

    @Nullable
    @Override
    public JComponent createComponent() {
        mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

        solhintPathField = new JTextField();
        nodePathField = new JTextField();

        mainPanel.add(new JLabel("Path to solhint executable:"));
        mainPanel.add(solhintPathField);

        mainPanel.add(new JLabel("Path to node executable:"));
        mainPanel.add(nodePathField);

        reset();
        return mainPanel;
    }

    @Override
    public boolean isModified() {
        SolhintSettings settings = SolhintSettings.getInstance();
        return !solhintPathField.getText().equals(settings.getSolhintPath()) ||
                !nodePathField.getText().equals(settings.getNodePath());
    }

    @Override
    public void apply() {
        SolhintSettings settings = SolhintSettings.getInstance();
        settings.setSolhintPath(solhintPathField.getText().trim());
        settings.setNodePath(nodePathField.getText().trim());
    }

    @Override
    public void reset() {
        SolhintSettings settings = SolhintSettings.getInstance();
        solhintPathField.setText(settings.getSolhintPath());
        nodePathField.setText(settings.getNodePath());
    }

    @Override
    public void disposeUIResources() {
        solhintPathField = null;
        nodePathField = null;
        mainPanel = null;
    }
}
