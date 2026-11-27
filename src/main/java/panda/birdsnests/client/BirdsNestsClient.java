package panda.birdsnests.client;

import net.ornithemc.osl.entrypoints.api.client.ClientModInitializer;

/** Client entrypoint for client-only rendering hooks. */
public final class BirdsNestsClient implements ClientModInitializer {
    @Override
    public void initClient() {
        // Item model locations are bound by the client-only model-shaper mixin.
    }
}
