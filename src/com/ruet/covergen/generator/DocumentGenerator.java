package com.ruet.covergen.generator;

import com.ruet.covergen.model.CoverPageData;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Strategy interface for generating a cover page document in a target file format.
 */
public interface DocumentGenerator {
    void generate(CoverPageData data, Path outputPath) throws IOException;
}
