package folk.sisby.antique_atlas_minimap;

import com.mojang.blaze3d.systems.RenderSystem;

import folk.sisby.antique_atlas.AntiqueAtlas;
import folk.sisby.antique_atlas.WorldAtlasData;
import folk.sisby.antique_atlas.gui.AtlasOverlay;
import folk.sisby.antique_atlas.gui.AtlasRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.Rect2i;
import net.minecraft.util.math.MathHelper;

public class HudAtlasRenderer implements AtlasRenderer {
	private static final int MARGIN = 8;

	private int bookX;
	private int bookY;
	private int bookWidth;
	private int bookHeight;
	private int mapWidth;
	private int mapHeight;
	private double mapOffsetX;
	private double mapOffsetY;
	private int tilePixels = 16;
	private int tileChunks = 1;
	private int mapScale = 1;
	private double guiScale = 1.0;
	private net.minecraft.entity.player.PlayerEntity player;
	private WorldAtlasData worldAtlasData;

	public void render(DrawContext context, int targetMapWidth, int targetMapHeight) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.world == null) return;

		player = client.player;
		worldAtlasData = WorldAtlasData.getOrCreate(client.world);

		guiScale = 1.0;
		mapScale = 1;

		mapWidth = targetMapWidth;
		mapHeight = targetMapHeight;
		bookWidth = mapWidth + MAP_BORDER_WIDTH * 2;
		bookHeight = mapHeight + MAP_BORDER_HEIGHT * 2;

		int screenWidth = client.getWindow().getScaledWidth();
		bookX = Math.max(MARGIN, screenWidth - bookWidth - MARGIN);
		bookY = MARGIN;

		mapOffsetX = -player.getX();
		mapOffsetY = -player.getZ();

		MatrixStack matrices = context.getMatrices();
		VertexConsumerProvider.Immediate buffers = client.getBufferBuilders().getEntityVertexConsumers();

		// Simple translucent backdrop just behind the map area
		Rect2i mapArea = new Rect2i(bookX + MAP_BORDER_WIDTH, bookY + MAP_BORDER_HEIGHT, mapWidth, mapHeight);
		context.fill(mapArea.getX(), mapArea.getY(), mapArea.getX() + mapArea.getWidth(), mapArea.getY() + mapArea.getHeight(), 0x55FFFFFF);

		double scale = client.getWindow().getScaleFactor();
		int scissorX = (int) Math.round(mapArea.getX() * scale);
		int scissorY = (int) Math.round((client.getWindow().getScaledHeight() - (mapArea.getY() + mapArea.getHeight())) * scale);
		int scissorW = (int) Math.round(mapArea.getWidth() * scale);
		int scissorH = (int) Math.round(mapArea.getHeight() * scale);
		RenderSystem.enableScissor(scissorX, scissorY, scissorW, scissorH);

		matrices.push();
		RenderSystem.setShaderColor(1f, 1f, 1f, 1f);

		renderTiles(matrices, buffers, MAX_LIGHT);

		overlays.keySet().forEach(id -> overlays.get(id).onRender(new AtlasOverlay.AtlasRenderContext(this, matrices, buffers, null, null, MAX_LIGHT, 1.0F, AntiqueAtlas.getOrderedFriends())));

		worldAtlasData.getAllMarkers(tileChunks).forEach((landmark, texture) -> renderMarker(matrices, buffers, landmark, texture, -0.02F, MAX_LIGHT, (x, y) -> (float) MathHelper.clamp(innerDistanceToEdge(mapArea, x, y) / 32.0, 0, 1), false, false, 1));

		double centerX = mapArea.getX() + mapArea.getWidth() / 2.0;
        double centerY = mapArea.getY() + mapArea.getHeight() / 2.0;
        float iconScale = 1.2F;
        // Draw rotated player icon at the center
        matrices.push();
        matrices.translate(centerX, centerY, -0.05F);
        // 180 - yaw aligns Minecraft's yaw (0=south, 180=north) to a north-up map.
        matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Z.rotationDegrees(180.0F + player.getYaw()));
        matrices.scale(iconScale, iconScale, 1.0F);
        com.mojang.blaze3d.systems.RenderSystem.setShaderTexture(0, PLAYER);
        context.drawTexture(PLAYER, -PLAYER_ICON_WIDTH / 2, -PLAYER_ICON_HEIGHT / 2, 0, 0, PLAYER_ICON_WIDTH, PLAYER_ICON_HEIGHT, PLAYER_ICON_WIDTH, PLAYER_ICON_HEIGHT);
        matrices.pop();

		buffers.draw();
		matrices.pop();
		RenderSystem.disableScissor();
	}

	private double innerDistanceToEdge(Rect2i area, double x, double y) {
		double dx = Math.min(x - area.getX(), area.getX() + area.getWidth() - x);
		double dy = Math.min(y - area.getY(), area.getY() + area.getHeight() - y);
		return Math.min(dx, dy);
	}

	@Override public int bookX() { return bookX; }
	@Override public int bookY() { return bookY; }
	@Override public int bookWidth() { return bookWidth; }
	@Override public int bookHeight() { return bookHeight; }
	@Override public int mapWidth() { return mapWidth; }
	@Override public int mapHeight() { return mapHeight; }
	@Override public double mapOffsetX() { return mapOffsetX; }
	@Override public double mapOffsetY() { return mapOffsetY; }
	@Override public int tilePixels() { return tilePixels; }
	@Override public int tileChunks() { return tileChunks; }
	@Override public int mapScale() { return mapScale; }
	@Override public net.minecraft.entity.player.PlayerEntity player() { return player; }
	@Override public WorldAtlasData worldAtlasData() { return worldAtlasData; }
	@Override public double getPixelsPerBlock() { return 1; }
	@Override public double guiScale() { return guiScale; }
}
