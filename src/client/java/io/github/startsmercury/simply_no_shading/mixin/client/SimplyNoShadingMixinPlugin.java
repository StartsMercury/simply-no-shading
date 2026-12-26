package io.github.startsmercury.simply_no_shading.mixin.client;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;

public class SimplyNoShadingMixinPlugin implements IMixinConfigPlugin {
    private static final int MIXIN_CLASS_NAME_START =
        SimplyNoShadingMixinPlugin.class.getPackageName().length() + 1;

    private final Set<CharSequence> notLoadedMods;

    public SimplyNoShadingMixinPlugin() {
        record Entry(String key, String modid) {
            public Entry(final String modid) {
                this(modid, modid);
            }
        }

        final var loader = FabricLoader.getInstance();

        this.notLoadedMods = Stream.of(new Entry[] {
            new Entry("bedrockify"),
            new Entry("iris"),
            new Entry("sodium"),
            // NOTE: add more entries here
        })
            .filter(entry -> !loader.isModLoaded(entry.modid))
            .map(Entry::key)
            .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public boolean shouldApplyMixin(final String targetClassName, final String mixinClassName) {
        final var target = mixinClassName.subSequence(
            MIXIN_CLASS_NAME_START,
            mixinClassName.indexOf('.', MIXIN_CLASS_NAME_START)
        );

        return !this.notLoadedMods.contains(target);
    }
}
