package folk.sisby.antique_atlas_minimap;

import org.lwjgl.glfw.GLFW;

import folk.sisby.antique_atlas.AntiqueAtlas;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;

public class AntiqueAtlasMinimap implements ClientModInitializer {
	private static final int DEFAULT_MAP_WIDTH = 140;
	private static final int DEFAULT_MAP_HEIGHT = 140;

	private static boolean minimapEnabled = true;
	private static KeyBinding toggleKey;
	private static HudAtlasRenderer hudRenderer;

	@Override
	public void onInitializeClient() {
		toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.antique_atlas_minimap.toggle",
			GLFW.GLFW_KEY_N,
			"key.categories.misc"
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (toggleKey.wasPressed()) minimapEnabled = !minimapEnabled;
		});

		HudRenderCallback.EVENT.register((context, tickDelta) -> {
			MinecraftClient client = MinecraftClient.getInstance();
			if (!minimapEnabled || client.player == null || client.world == null) return;
			if (!AntiqueAtlas.hasHandheldAtlas(client.player)) return; // only show when the atlas book is in inventory

			if (hudRenderer == null) hudRenderer = new HudAtlasRenderer();
			hudRenderer.render(context, DEFAULT_MAP_WIDTH, DEFAULT_MAP_HEIGHT);
		});
	}
}
