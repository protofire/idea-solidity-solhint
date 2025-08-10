package com.AnisimovStas.solhintonwrite;

import com.intellij.openapi.util.TextRange;

import java.util.Objects;

public class SolhintProblem {
    public final int lineNum;
    public final int colNum;
    public final String severity;
    public final String message;
    public final TextRange textRange;

    public SolhintProblem(int lineNum, int colNum, String severity, String message, TextRange textRange) {
        this.lineNum = lineNum;
        this.colNum = colNum;
        this.severity = severity;
        this.message = message;
        this.textRange = textRange;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SolhintProblem)) return false;
        SolhintProblem that = (SolhintProblem) o;
        return lineNum == that.lineNum &&
                colNum == that.colNum &&
                severity.equals(that.severity) &&
                message.equals(that.message) &&
                textRange.equals(that.textRange);
    }

    @Override
    public int hashCode() {
        return Objects.hash(lineNum, colNum, severity, message, textRange);
    }
}
