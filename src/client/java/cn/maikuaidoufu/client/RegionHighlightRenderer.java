package cn.maikuaidoufu.client;

import cn.maikuaidoufu.MasaToolMod;
import cn.maikuaidoufu.region.Box;
import cn.maikuaidoufu.region.RegionEntry;
import cn.maikuaidoufu.region.RegionGroup;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import fi.dy.masa.malilib.interfaces.IRenderer;
import fi.dy.masa.malilib.render.MaLiLibPipelines;
import fi.dy.masa.malilib.render.RenderContext;
import fi.dy.masa.malilib.render.RenderUtils;
import fi.dy.masa.malilib.util.data.Color4f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4fc;
import org.joml.Vector4f;

public final class RegionHighlightRenderer implements IRenderer
{
    private static final float LINE_WIDTH = 1.5f;
    private static boolean loggedError;

    @Override
    public void onRenderWorldLast(RenderTarget target, Matrix4fc matrix, CameraRenderState cameraState,
                                  Frustum frustum, RenderBuffers buffers, GpuBufferSlice bufferSlice,
                                  Vector4f fogColor, ProfilerFiller profiler)
    {
        Minecraft mc = Minecraft.getInstance();

        if (mc.level == null || !Configs.RENDER_HIGHLIGHTS.getBooleanValue())
        {
            return;
        }

        boolean xray = Configs.XRAY_HIGHLIGHTS.getBooleanValue();
        String dimension = mc.level.dimension().identifier().toString();
        RenderPipeline pipeline = xray
            ? MaLiLibPipelines.DEBUG_LINES_MASA_SIMPLE_NO_DEPTH_NO_CULL
            : occludedPipeline();

        try
        {
            if (pipeline == null)
            {
                // MaLiLib did not expose a usable line pipeline. Keep the old
                // helper as a fallback instead of hiding every outline.
                renderFallback(frustum, dimension);
                return;
            }

            // One context and one draw call for every visible outline of this
            // frame. Previously each box allocated its own context and draw.
            try (RenderContext ctx = new RenderContext(
                () -> "maikuaidoufu_masa_tool/region_outlines", pipeline))
            {
                BufferBuilder builder = ctx.getBuilder();
                boolean any = appendVisibleOutlines(builder, frustum, dimension, RenderUtils.camPos());

                if (!any)
                {
                    return;
                }

                MeshData mesh = builder.build();

                if (mesh != null)
                {
                    try
                    {
                        ctx.draw(mesh, false, true);
                    }
                    finally
                    {
                        mesh.close();
                    }
                }
            }
        }
        catch (Throwable e)
        {
            if (!loggedError)
            {
                loggedError = true;
                MasaToolMod.LOGGER.warn("Failed to render region highlights", e);
            }
        }
    }

    private static RenderPipeline occludedPipeline()
    {
        RenderPipeline pipeline = MaLiLibPipelines.DEBUG_LINES_MASA_SIMPLE_LEQUAL_DEPTH;

        if (pipeline == null)
        {
            pipeline = MaLiLibPipelines.DEBUG_LINES_MASA_SIMPLE_NO_CULL;
        }

        if (pipeline == null)
        {
            pipeline = MaLiLibPipelines.DEBUG_LINES_MASA_SIMPLE;
        }

        return pipeline;
    }

    /**
     * Appends all visible outlines to one buffer. Boxes outside the camera
     * frustum are rejected before any vertex is written.
     */
    private static boolean appendVisibleOutlines(BufferBuilder builder, Frustum frustum,
                                                 String dimension, Vec3 cam)
    {
        boolean any = false;

        for (RegionGroup group : ClientGroupStore.groups())
        {
            if (!ClientHighlightStore.isGroupHighlighted(group))
            {
                continue;
            }

            Color4f color = colorFor(group);

            for (RegionEntry entry : group.entries())
            {
                if (!entry.dimension().equals(dimension)
                    || !ClientHighlightStore.isEntryHighlighted(group, entry))
                {
                    continue;
                }

                Box box = entry.box();

                if (!isVisible(frustum, box))
                {
                    continue;
                }

                addBoxEdges(builder, box, cam, displayColor(group, entry, color));
                any = true;
            }
        }

        return any;
    }

    /** Rare fallback when MaLiLib has no usable line pipeline registered. */
    private static void renderFallback(Frustum frustum, String dimension)
    {
        for (RegionGroup group : ClientGroupStore.groups())
        {
            if (!ClientHighlightStore.isGroupHighlighted(group))
            {
                continue;
            }

            Color4f color = colorFor(group);

            for (RegionEntry entry : group.entries())
            {
                if (!entry.dimension().equals(dimension)
                    || !ClientHighlightStore.isEntryHighlighted(group, entry)
                    || !isVisible(frustum, entry.box()))
                {
                    continue;
                }

                Color4f entryColor = displayColor(group, entry, color);
                Box box = entry.box();
                BlockPos pos1 = new BlockPos(box.minX(), box.minY(), box.minZ());
                BlockPos pos2 = new BlockPos(box.maxX(), box.maxY(), box.maxZ());
                RenderUtils.renderAreaOutline(pos1, pos2, LINE_WIDTH, entryColor, entryColor, entryColor);
            }
        }
    }

    private static boolean isVisible(Frustum frustum, Box box)
    {
        if (frustum == null)
        {
            return true;
        }

        return frustum.isVisible(new AABB(
            box.minX(), box.minY(), box.minZ(),
            box.maxX() + 1.0, box.maxY() + 1.0, box.maxZ() + 1.0));
    }

    private static Color4f displayColor(RegionGroup group, RegionEntry entry, Color4f color)
    {
        return group.enabled() && entry.enabled()
            ? color
            : new Color4f(0.55f, 0.55f, 0.55f, 1.0f);
    }

    /** Adds the 12 edges of a block-aligned box in camera-relative space. */
    private static void addBoxEdges(BufferBuilder builder, Box box, Vec3 cam, Color4f color)
    {
        float minX = (float) (box.minX() - cam.x);
        float minY = (float) (box.minY() - cam.y);
        float minZ = (float) (box.minZ() - cam.z);
        float maxX = (float) (box.maxX() - cam.x + 1.0);
        float maxY = (float) (box.maxY() - cam.y + 1.0);
        float maxZ = (float) (box.maxZ() - cam.z + 1.0);

        // Edges along X
        line(builder, minX, minY, minZ, maxX, minY, minZ, color);
        line(builder, minX, maxY, minZ, maxX, maxY, minZ, color);
        line(builder, minX, minY, maxZ, maxX, minY, maxZ, color);
        line(builder, minX, maxY, maxZ, maxX, maxY, maxZ, color);

        // Edges along Y
        line(builder, minX, minY, minZ, minX, maxY, minZ, color);
        line(builder, maxX, minY, minZ, maxX, maxY, minZ, color);
        line(builder, minX, minY, maxZ, minX, maxY, maxZ, color);
        line(builder, maxX, minY, maxZ, maxX, maxY, maxZ, color);

        // Edges along Z
        line(builder, minX, minY, minZ, minX, minY, maxZ, color);
        line(builder, maxX, minY, minZ, maxX, minY, maxZ, color);
        line(builder, minX, maxY, minZ, minX, maxY, maxZ, color);
        line(builder, maxX, maxY, minZ, maxX, maxY, maxZ, color);
    }

    private static void line(BufferBuilder builder, float x1, float y1, float z1,
                              float x2, float y2, float z2, Color4f color)
    {
        vertex(builder, x1, y1, z1, color);
        vertex(builder, x2, y2, z2, color);
    }

    private static void vertex(BufferBuilder builder, float x, float y, float z, Color4f color)
    {
        builder.addVertex(x, y, z)
            .setColor(color.r, color.g, color.b, color.a)
            .setLineWidth(LINE_WIDTH);
    }

    private static Color4f colorFor(RegionGroup group)
    {
        int hash = group.id().hashCode();
        float hue = Math.floorMod(hash, 360) / 360.0f;
        int rgb = java.awt.Color.HSBtoRGB(hue, 0.55f, 1.0f);
        float r = ((rgb >> 16) & 0xFF) / 255.0f;
        float g = ((rgb >> 8) & 0xFF) / 255.0f;
        float b = (rgb & 0xFF) / 255.0f;
        return new Color4f(r, g, b, 1.0f);
    }
}
