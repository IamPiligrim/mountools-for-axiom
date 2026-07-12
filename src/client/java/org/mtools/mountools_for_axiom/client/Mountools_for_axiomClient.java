package org.mtools.mountools_for_axiom.client;

import net.fabricmc.api.ClientModInitializer;

public class Mountools_for_axiomClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        AxiomIntegration.registerMountainTools();
    }
}
