package it.bitrule.cronclux.entities.impl.line.provider;

import it.bitrule.cronclux.player.LocalPlayer;
import lombok.NonNull;

public interface TextProvider {

    /**
     * Modify the text by the provider
     * @param localPlayer who see the text
     * @param entityId the entity id
     * @return text modified
     */
    @NonNull String provide(@NonNull LocalPlayer localPlayer, long entityId);

    /**
     * Get the original name
     * @return original name
     */
    @NonNull String getOriginalName();

    /**
     * Get the main text
     * @return main text
     */
    @NonNull String getMainText();

    /**
     * Instance a static text provider
     * @param text the string colorized
     * @return provider
     */
    static @NonNull TextProvider staticText(@NonNull String text) {
        return new StaticTextProvider(text);
    }

    static @NonNull TextProvider of(@NonNull Class<? extends TextProvider> clazz, @NonNull String text) {
        try {
            return clazz.getDeclaredConstructor(String.class).newInstance(text);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}