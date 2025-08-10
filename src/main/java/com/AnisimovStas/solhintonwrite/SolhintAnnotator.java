package com.AnisimovStas.solhintonwrite;

import com.intellij.lang.annotation.AnnotationHolder;
import com.intellij.lang.annotation.Annotator;
import com.intellij.lang.annotation.HighlightSeverity;
import com.intellij.openapi.util.TextRange;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SolhintAnnotator implements Annotator {

    private final Set<SolhintProblem> annotatedProblems = new HashSet<>();

    @Override
    public void annotate(@NotNull PsiElement element, @NotNull AnnotationHolder holder) {
        PsiFile psiFile = element.getContainingFile();
        if (psiFile == null) return;

        VirtualFile file = psiFile.getVirtualFile();
        if (file == null) return;

        List<SolhintProblem> problems = SolhintProblemsStorage.getProblems(file);
        if (problems.isEmpty()) return;

        TextRange elementRange = element.getTextRange();

        for (SolhintProblem problem : problems) {
            if (annotatedProblems.contains(problem)) {
                // Уже создали аннотацию для этой проблемы
                continue;
            }

            TextRange problemRange = problem.textRange;

            if (elementRange.contains(problemRange)) {
                HighlightSeverity severity = problem.severity.equalsIgnoreCase("error") ?
                        HighlightSeverity.ERROR : HighlightSeverity.WARNING;

                holder.newAnnotation(severity, problem.message)
                        .range(problemRange)
                        .create();

                annotatedProblems.add(problem);
            }
        }
    }
}
