package it.bitrule.cronclux.entities.impl.line;

import it.bitrule.cronclux.entities.impl.line.provider.TextProvider;
import lombok.NonNull;

public final class StaticTextLineImpl extends HologramTextLine {

    public StaticTextLineImpl(long entityId, int height, double lineSpacing, @NonNull TextProvider textProvider) {
        super(entityId, height, lineSpacing, "static", textProvider);
    }
}