package org.mtools.mountools_for_axiom.client;

import com.moulberry.axiomclientapi.service.RegionProvider;
import com.moulberry.axiomclientapi.service.ToolRegistryService;
import com.moulberry.axiomclientapi.service.ToolService;
import org.mtools.mountools_for_axiom.client.mountain.ConicalMountainTool;
import org.mtools.mountools_for_axiom.client.mountain.MesaMountainTool;
import org.mtools.mountools_for_axiom.client.mountain.MetaballMountainTool;
import org.mtools.mountools_for_axiom.client.mountain.RockyPeakMountainTool;
import org.mtools.mountools_for_axiom.client.mountain.VolcanoMountainTool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.ServiceLoader;

/** Discovers Axiom's addon services and, if present, registers our mountain tools with it. */
public final class AxiomIntegration {

    private static final Logger LOGGER = LoggerFactory.getLogger("mountools_for_axiom");

    private static ToolService toolService;
    private static RegionProvider regionProvider;

    private AxiomIntegration() {
    }

    public static void registerMountainTools() {
        Optional<ToolRegistryService> registry = ServiceLoader.load(ToolRegistryService.class).findFirst();
        Optional<ToolService> tools = ServiceLoader.load(ToolService.class).findFirst();
        Optional<RegionProvider> regions = ServiceLoader.load(RegionProvider.class).findFirst();

        if (registry.isEmpty() || tools.isEmpty() || regions.isEmpty()) {
            LOGGER.warn("Axiom was not found; mountain tools were not registered. Install Axiom to use Mountools for Axiom.");
            return;
        }

        toolService = tools.get();
        regionProvider = regions.get();

        registry.get().register(new ConicalMountainTool());
        registry.get().register(new RockyPeakMountainTool());
        registry.get().register(new VolcanoMountainTool());
        registry.get().register(new MesaMountainTool());
        registry.get().register(new MetaballMountainTool());

        LOGGER.info("Registered 5 mountain tools with Axiom.");
    }

    public static ToolService toolService() {
        return toolService;
    }

    public static RegionProvider regionProvider() {
        return regionProvider;
    }
}