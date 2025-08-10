package com.AnisimovStas.solhintonwrite;

import com.intellij.codeInsight.daemon.DaemonCodeAnalyzer;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.fileEditor.FileDocumentManagerListener;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.project.ProjectManager;
import com.intellij.openapi.util.TextRange;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiDocumentManager;
import com.intellij.psi.PsiFile;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SaveAndLintListener implements FileDocumentManagerListener {

    public SaveAndLintListener() {
    }

    @Override
    public void beforeDocumentSaving(@NotNull Document document) {
        VirtualFile file = FileDocumentManager.getInstance().getFile(document);
        if (file == null || !file.getName().endsWith(".sol")) return;

        Project project = null;
        for (Project openProject : ProjectManager.getInstance().getOpenProjects()) {
            FileEditorManager fem = FileEditorManager.getInstance(openProject);
            if (fem != null && fem.getAllEditors(file).length > 0) {
                project = openProject;
                break;
            }
        }


        if (project == null) return;

        PsiFile psiFile = PsiDocumentManager.getInstance(project).getPsiFile(document);
        if (psiFile == null) return;

        runSolhint(project, file);
    }

    private void runSolhint(Project project, VirtualFile file) {
        try {
            String solhintPath = SolhintSettings.getInstance().getSolhintPath();
            String nodePath = SolhintSettings.getInstance().getNodePath();

            if (solhintPath.isEmpty()) {
                System.out.println("Solhint path is not set");
                return;
            }

            ProcessBuilder processBuilder;

            if (!nodePath.isEmpty() && (solhintPath.endsWith(".js") || solhintPath.endsWith("solhint"))) {
                processBuilder = new ProcessBuilder(nodePath, solhintPath, file.getPath());
            } else {
                processBuilder = new ProcessBuilder(solhintPath, file.getPath());
            }

            Map<String, String> env = processBuilder.environment();
            env.put("NO_UPDATE_NOTIFIER", "true");
            env.put("NPM_CONFIG_REGISTRY", "https://registry.npmjs.org/");
            env.put("npm_config_registry", "https://registry.npmjs.org/");

            if (!nodePath.isEmpty()) {
                File nodeFile = new File(nodePath);
                String nodeDir = nodeFile.getParent();
                String oldPath = env.get("PATH");
                env.put("PATH", nodeDir + (oldPath == null ? "" : File.pathSeparator + oldPath));
                System.out.println("Added node directory to PATH: " + nodeDir);
            }

            if (project != null && project.getBasePath() != null) {
                processBuilder.directory(new File(project.getBasePath()));
            }

            Process process = processBuilder.redirectErrorStream(true).start();

            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            List<SolhintProblem> problems = new ArrayList<>();
            Pattern pattern = Pattern.compile("\\s*(\\d+):(\\d+)\\s+(warning|error)\\s+(.*)");
            Document document = FileDocumentManager.getInstance().getDocument(file);

            while ((line = reader.readLine()) != null) {
                System.out.println("[solhint] " + line);
                Matcher matcher = pattern.matcher(line);
                if (matcher.find() && document != null) {
                    int lineNum = Integer.parseInt(matcher.group(1)) - 1;
                    int colNum = Integer.parseInt(matcher.group(2)) - 1;
                    String severity = matcher.group(3);
                    String message = matcher.group(4);
                    int lineStartOffset = document.getLineStartOffset(lineNum);
                    int startOffset = Math.min(lineStartOffset + colNum, document.getTextLength());
                    int lineEndOffset = document.getLineEndOffset(lineNum);
                    int endOffset = Math.min(lineEndOffset, document.getTextLength());
                    TextRange range = new TextRange(startOffset, endOffset);
                    problems.add(new SolhintProblem(lineNum, colNum, severity, message, range));
                }
            }
            process.waitFor();

            SolhintProblemsStorage.reset();
            SolhintProblemsStorage.putProblems(file, problems);
            System.out.println("putted " + problems.size() + " problems in " + file);

            if (project != null) {
                PsiFile psiFile = PsiDocumentManager.getInstance(project).getPsiFile(document);
                if (psiFile != null) {
                    DaemonCodeAnalyzer.getInstance(project).restart(psiFile);
                }
            }

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }
}
