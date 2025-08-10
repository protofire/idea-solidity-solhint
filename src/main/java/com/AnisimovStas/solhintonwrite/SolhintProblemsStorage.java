package com.AnisimovStas.solhintonwrite;

import com.intellij.openapi.vfs.VirtualFile;

import java.util.*;

public class SolhintProblemsStorage {
    private static final Map<VirtualFile, Set<SolhintProblem>> problemsByFile = new HashMap<>();

    public static void putProblems(VirtualFile file, List<SolhintProblem> problems) {
        problemsByFile.put(file, new HashSet<>(problems));
    }

    public static List<SolhintProblem> getProblems(VirtualFile file) {
        Set<SolhintProblem> set = problemsByFile.getOrDefault(file, Collections.emptySet());
        return new ArrayList<>(set);
    }

    public static void reset() {
        problemsByFile.clear();
    }
}
