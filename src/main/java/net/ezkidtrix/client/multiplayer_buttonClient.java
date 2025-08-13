package net.ezkidtrix.client;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class multiplayer_buttonClient implements ClientModInitializer {
    public static final String MOD_ID = "multiplayer_button";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info(MOD_ID + " Initialized!");
    }
}
