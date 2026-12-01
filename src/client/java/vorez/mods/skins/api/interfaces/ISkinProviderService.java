package vorez.mods.skins.api.interfaces;

public interface ISkinProviderService extends ISkinProvider {

    /**
     * Clears all registered providers.
     */
    void clearProviders();

    /**
     * Registers a skin provider.
     *
     * @param provider the provider to registerButton
     * @return true if the provider was successfully registered
     */
    boolean registerProvider(ISkinProvider provider);

    /**
     * Returns the first ready skin from unofficial providers.
     *
     * @param profile the player profile to query
     * @return the first ready unofficial skin, or DUMMY if unavailable
     */
    ISkin getUnofficialSkin(IPlayerProfile profile);

    /**
     * Returns the first ready skin from cached providers.
     *
     * @param profile the player profile to query
     * @return the first ready cached skin, or DUMMY if unavailable
     */
    ISkin getCachedSkin(IPlayerProfile profile);

    /**
     * Invalidates and reloads provider results for the specified profile.
     *
     * @param profile the player profile to recache
     */
    void recache(IPlayerProfile profile);
}
