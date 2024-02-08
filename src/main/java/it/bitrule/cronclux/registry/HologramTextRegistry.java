package it.bitrule.cronclux.registry;

import cn.nukkit.utils.ConfigSection;
import it.bitrule.cronclux.entities.impl.line.HologramTextLine;
import it.bitrule.cronclux.entities.impl.line.provider.StaticTextProvider;
import it.bitrule.cronclux.entities.impl.line.provider.TextProvider;
import it.bitrule.plorex.shared.utils.concurrency.LocalConcurrentObjectCache;
import it.bitrule.plorex.shared.utils.concurrency.ObjectCache;
import lombok.Getter;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

public final class HologramTextRegistry {

    @Getter private final static @NonNull HologramTextRegistry instance = new HologramTextRegistry();

    private final @Nullable ObjectCache<String, Class<? extends TextProvider>> textProviders = new LocalConcurrentObjectCache<>();

    public void start() {
        if (this.textProviders == null) {
            throw new NullPointerException("Text providers is null");
        }

        this.textProviders.add("normal", StaticTextProvider.class);
    }

    public void registerTextProvider(@NonNull String type, @NonNull Class<? extends TextProvider> textProvider) {
        if (this.textProviders == null) {
            throw new NullPointerException("Text providers is null");
        }

        this.textProviders.add(type, textProvider);
    }

    public @Nullable TextProvider getTextProvider(@NonNull String type, @NonNull String text) {
        if (this.textProviders == null) {
            throw new NullPointerException("Text providers is null");
        }

        return this.textProviders.findById(type)
                .map(clazz -> TextProvider.of(clazz, text))
                .orElse(null);
    }

    public @NonNull HologramTextLine parseTextLine(@Nullable ConfigSection configSection) {
        if (configSection == null) {
            throw new NullPointerException("Config Section is null");
        }

        String type = configSection.getString("type");
        if (type == null) {
            throw new NullPointerException("Type is null");
        }

        String provider = configSection.getString("provider");
        if (provider == null) {
            throw new NullPointerException("Provider is null");
        }

        if (this.textProviders == null) {
            throw new NullPointerException("Provider is not registered");
        }

        Class<? extends TextProvider> clazz = this.textProviders.findById(provider).orElse(null);
        if (clazz == null) {
            throw new NullPointerException("Provider is not registered");
        }

        return HologramTextLine.of(
                TextProvider.of(clazz, configSection.getString("text")),
                configSection.getInt("height"),
                configSection.getDouble("offset"),
                type
        );
    }
}