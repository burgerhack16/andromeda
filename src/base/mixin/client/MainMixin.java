package base.mixin.client;

import net.minecraft.client.main.Main;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({Main.class})
public abstract class MainMixin {
    public MainMixin() {
    }
}
