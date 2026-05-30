import io.github.coolcrabs.brachyura.fabric.FabricLoader;
import io.github.coolcrabs.brachyura.fabric.FabricMaven;
import io.github.coolcrabs.brachyura.fabric.SimpleFabricProject;
import io.github.coolcrabs.brachyura.fabric.Yarn;
import io.github.coolcrabs.brachyura.fabric.FabricContext.ModDependencyCollector;
import io.github.coolcrabs.brachyura.fabric.FabricContext.ModDependencyFlag;
import io.github.coolcrabs.brachyura.maven.Maven;
import io.github.coolcrabs.brachyura.maven.MavenId;
import io.github.coolcrabs.brachyura.minecraft.Minecraft;
import io.github.coolcrabs.brachyura.minecraft.VersionMeta;
import net.fabricmc.mappingio.tree.MappingTree;

public class Buildscript extends SimpleFabricProject {

    @Override
    public VersionMeta createMcVersion() {
        return Minecraft.getVersion("1.21.4");
    }

    @Override
    public int getJavaVersion() {
        return 21;
    }

    @Override
    public MappingTree createMappings() {
        return Yarn.ofMaven(FabricMaven.URL, FabricMaven.yarn("1.21.4+build.8")).tree;
    }

    @Override
    public FabricLoader getLoader() {
        return new FabricLoader(FabricMaven.URL, FabricMaven.loader("0.16.14"));
    }


    @Override
    public void getModDependencies(ModDependencyCollector d) {
        // Libraries
        String[][] fapiModules = new String[][] {
            {"fabric-api-base", "0.4.54+b47eab6b04"},
            {"fabric-api-lookup-api-v1", "1.6.86+b1caf1e904"},
            {"fabric-block-api-v1", "1.0.31+7feeb73304"},
            {"fabric-block-view-api-v2", "1.0.20+9c49cc8c04"},
            {"fabric-blockrenderlayer-v1", "2.0.8+7feeb73304"},
            {"fabric-content-registries-v0", "9.1.19+25d1a67604"},
            {"fabric-entity-events-v1", "2.0.15+62245bef04"},
            {"fabric-events-interaction-v0", "4.0.4+a4eebcf004"},
            {"fabric-item-api-v1", "11.4.0+189dd6fe04"},
            {"fabric-item-group-api-v1", "4.2.2+fcb9601404"},
            {"fabric-lifecycle-events-v1", "2.5.4+bf2a60eb04"},
            {"fabric-model-loading-api-v1", "4.3.0+ae23723504"},
            {"fabric-networking-api-v1", "4.4.0+db5e668204"},
            {"fabric-object-builder-api-v1", "18.0.14+38b0d59804"},
            {"fabric-registry-sync-v0", "6.1.11+4a9c1ece04"},
            {"fabric-renderer-api-v1", "5.0.3+50f0feb204"},
            {"fabric-renderer-indigo", "2.0.3+50f0feb204"},
            {"fabric-rendering-v1", "10.2.1+0d31b09f04"},
            {"fabric-resource-loader-v0", "3.1.1+360374ac04"}
        };
        for (String[] module : fapiModules) {
            d.addMaven(FabricMaven.URL, new MavenId(FabricMaven.GROUP_ID + ".fabric-api", module[0], module[1]), ModDependencyFlag.RUNTIME, ModDependencyFlag.COMPILE);
        }
        jij(d.addMaven(Maven.MAVEN_LOCAL, new MavenId("net.devtech:stacc:1.5.2+boneless2ahhhh"), ModDependencyFlag.RUNTIME, ModDependencyFlag.COMPILE));
    }
}
